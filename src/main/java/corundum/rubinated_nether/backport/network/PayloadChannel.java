package corundum.rubinated_nether.backport.network;

import com.mojang.logging.LogUtils;
import corundum.rubinated_nether.RubinatedNether;
import corundum.rubinated_nether.backport.network.codec.StreamCodec;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.slf4j.Logger;

import javax.annotation.Nullable;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

public final class PayloadChannel {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<ResourceLocation, Registration<?>> REGISTRATIONS = new TreeMap<>();
    private static final int MAX_PART_SIZE = 1_000_000;
    private static final ByteArrayOutputStream PARTS = new ByteArrayOutputStream();
    private static SimpleChannel channel;

    private PayloadChannel() {}

    record Registration<T extends CustomPacketPayload>(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> handler,
                                                       @Nullable PacketFlow flow, String version, boolean optional, HandlerThread thread) {
    }

    private record Message(@Nullable byte[] encoded, @Nullable CustomPacketPayload payload) {
    }

    private record Part(byte[] data, boolean last) {
    }

    static void register(Registration<?> registration) {
        if (channel != null) throw new IllegalStateException("Payload " + registration.type().id() + " registered after the channel was built");
        if (REGISTRATIONS.putIfAbsent(registration.type().id(), registration) != null) {
            throw new IllegalStateException("Payload " + registration.type().id() + " is already registered");
        }
    }

    public static synchronized void setup(IEventBus modBus) {
        if (channel != null) return;
        modBus.post(new RegisterPayloadHandlersEvent());
        String version = protocolVersion();
        boolean optional = REGISTRATIONS.values().stream().allMatch(Registration::optional);
        channel = NetworkRegistry.newSimpleChannel(RubinatedNether.id("main"), () -> version,
                optional ? NetworkRegistry.acceptMissingOr(version) : version::equals,
                optional ? NetworkRegistry.acceptMissingOr(version) : version::equals);
        channel.messageBuilder(Message.class, 0)
                .encoder((message, buffer) -> buffer.writeBytes(message.encoded()))
                .decoder(PayloadChannel::decode)
                .consumerNetworkThread((Message message, Supplier<NetworkEvent.Context> context) -> {
                    context.get().setPacketHandled(true);
                    handle(message.payload(), context.get());
                })
                .add();
        channel.messageBuilder(Part.class, 1, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((part, buffer) -> buffer.writeBoolean(part.last()).writeBytes(part.data()))
                .decoder(buffer -> {
                    boolean last = buffer.readBoolean();
                    byte[] data = new byte[buffer.readableBytes()];
                    buffer.readBytes(data);
                    return new Part(data, last);
                })
                .consumerNetworkThread((Part part, Supplier<NetworkEvent.Context> context) -> {
                    context.get().setPacketHandled(true);
                    receivePart(part, context.get());
                })
                .add();
    }

    private static void receivePart(Part part, NetworkEvent.Context context) {
        context.enqueueWork(() -> {
            PARTS.writeBytes(part.data());
            if (!part.last()) return;
            byte[] data = PARTS.toByteArray();
            PARTS.reset();
            handle(decode(new FriendlyByteBuf(Unpooled.wrappedBuffer(data))).payload(), context);
        });
    }

    private static String protocolVersion() {
        StringBuilder all = new StringBuilder();
        for (Registration<?> r : REGISTRATIONS.values()) {
            all.append(r.type().id()).append('=').append(r.version()).append(':').append(r.flow()).append(';');
        }
        return "1-" + Integer.toHexString(all.toString().hashCode());
    }

    static Packet<?> toServer(CustomPacketPayload payload) {
        return channel().toVanillaPacket(new Message(encode(check(payload, PacketFlow.SERVERBOUND)), null), NetworkDirection.PLAY_TO_SERVER);
    }

    static Packet<?> toClient(CustomPacketPayload payload, CustomPacketPayload... payloads) {
        List<Packet<ClientGamePacketListener>> packets = new ArrayList<>();
        addToClient(packets, payload);
        for (CustomPacketPayload other : payloads) addToClient(packets, other);
        return packets.size() == 1 ? packets.get(0) : new ClientboundBundlePacket(packets);
    }

    @SuppressWarnings("unchecked")
    private static void addToClient(List<Packet<ClientGamePacketListener>> packets, CustomPacketPayload payload) {
        byte[] encoded = encode(check(payload, PacketFlow.CLIENTBOUND));
        if (encoded.length <= MAX_PART_SIZE) {
            packets.add((Packet<ClientGamePacketListener>) channel().toVanillaPacket(new Message(encoded, null), NetworkDirection.PLAY_TO_CLIENT));
            return;
        }
        for (int from = 0; from < encoded.length; from += MAX_PART_SIZE) {
            int to = Math.min(from + MAX_PART_SIZE, encoded.length);
            Part part = new Part(Arrays.copyOfRange(encoded, from, to), to == encoded.length);
            packets.add((Packet<ClientGamePacketListener>) channel().toVanillaPacket(part, NetworkDirection.PLAY_TO_CLIENT));
        }
    }

    private static SimpleChannel channel() {
        if (channel == null) throw new IllegalStateException("Payloads can't be sent before the channel is set up");
        return channel;
    }

    private static CustomPacketPayload check(CustomPacketPayload payload, PacketFlow flow) {
        Registration<?> registration = REGISTRATIONS.get(payload.type().id());
        if (registration == null) throw new UnsupportedOperationException("Payload " + payload.type().id() + " is not registered");
        if (registration.flow() != null && registration.flow() != flow) {
            throw new UnsupportedOperationException("Payload " + payload.type().id() + " can't be sent " + flow);
        }
        return payload;
    }

    @SuppressWarnings("unchecked")
    private static byte[] encode(CustomPacketPayload payload) {
        Registration<CustomPacketPayload> registration = (Registration<CustomPacketPayload>) REGISTRATIONS.get(payload.type().id());
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        buffer.writeResourceLocation(payload.type().id());
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        registration.codec().encode(server == null ? RegistryFriendlyByteBuf.wrap(buffer) : new RegistryFriendlyByteBuf(buffer, server.registryAccess()), payload);
        byte[] encoded = new byte[buffer.readableBytes()];
        buffer.readBytes(encoded);
        return encoded;
    }

    private static Message decode(FriendlyByteBuf buffer) {
        ResourceLocation id = buffer.readResourceLocation();
        Registration<?> registration = REGISTRATIONS.get(id);
        if (registration == null) return new Message(null, new Broken(id, new DecoderException("Unknown payload")));
        try {
            CustomPacketPayload payload = registration.codec().decode(decodeBuffer(buffer));
            if (buffer.isReadable()) throw new DecoderException(buffer.readableBytes() + " bytes left after reading");
            return new Message(null, payload);
        } catch (RuntimeException e) {
            return new Message(null, new Broken(id, e));
        }
    }

    private static RegistryFriendlyByteBuf decodeBuffer(FriendlyByteBuf buffer) {
        RegistryAccess access;
        if (net.minecraftforge.fml.util.thread.EffectiveSide.get().isClient()) {
            access = ClientPayloadAccess.registryAccess();
        } else {
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            access = server == null ? null : server.registryAccess();
        }
        return access == null ? RegistryFriendlyByteBuf.wrap(buffer) : new RegistryFriendlyByteBuf(buffer, access);
    }

    @SuppressWarnings("unchecked")
    private static void handle(CustomPacketPayload payload, NetworkEvent.Context forgeContext) {
        PacketFlow flow = forgeContext.getDirection() == NetworkDirection.PLAY_TO_CLIENT ? PacketFlow.CLIENTBOUND : PacketFlow.SERVERBOUND;
        Context context = new Context(forgeContext, flow, payload instanceof Broken broken ? broken.id() : payload.type().id());
        if (payload instanceof Broken broken) {
            LOGGER.error("Failed to decode payload {}; disconnecting.", broken.id(), broken.reason());
            context.disconnect(Component.translatable("disconnect.genericReason", "Invalid payload " + broken.id()));
            return;
        }
        Registration<CustomPacketPayload> registration = (Registration<CustomPacketPayload>) REGISTRATIONS.get(payload.type().id());
        if (registration.flow() != null && registration.flow() != flow) {
            LOGGER.warn("Received payload {} on the wrong side; disconnecting.", payload.type().id());
            context.disconnect(Component.translatable("disconnect.genericReason", "Invalid payload " + payload.type().id()));
            return;
        }
        if (registration.thread() == HandlerThread.MAIN) context.enqueueWork(() -> registration.handler().handle(payload, context));
        else registration.handler().handle(payload, context);
    }

    private record Broken(ResourceLocation id, RuntimeException reason) implements CustomPacketPayload {
        @Override
        public Type<? extends CustomPacketPayload> type() {
            return new Type<>(this.id);
        }
    }

    private record Context(NetworkEvent.Context context, PacketFlow flow, ResourceLocation payloadId) implements IPayloadContext {
        @Override
        public Connection connection() {
            return this.context.getNetworkManager();
        }

        @Override
        public Player player() {
            Player player = this.flow == PacketFlow.CLIENTBOUND ? ClientPayloadAccess.player() : this.context.getSender();
            if (player == null) throw new UnsupportedOperationException("There is no player to handle payload " + this.payloadId);
            return player;
        }

        @Override
        public void reply(CustomPacketPayload payload) {
            connection().send(this.flow == PacketFlow.CLIENTBOUND ? toServer(payload) : toClient(payload));
        }

        @Override
        public void disconnect(Component reason) {
            if (this.flow == PacketFlow.SERVERBOUND && this.context.getSender() != null) this.context.getSender().connection.disconnect(reason);
            else connection().disconnect(reason);
        }

        @Override
        public CompletableFuture<Void> enqueueWork(Runnable task) {
            return guard(this.context.enqueueWork(task));
        }

        @Override
        public <T> CompletableFuture<T> enqueueWork(Supplier<T> task) {
            CompletableFuture<T> result = new CompletableFuture<>();
            this.context.enqueueWork(() -> {
                try {
                    result.complete(task.get());
                } catch (Throwable t) {
                    result.completeExceptionally(t);
                }
            });
            return guard(result);
        }

        private <T> CompletableFuture<T> guard(CompletableFuture<T> future) {
            return future.exceptionally(e -> {
                LOGGER.error("Failed to process a synchronized task of the payload: {}", this.payloadId, e);
                return null;
            });
        }
    }
}
