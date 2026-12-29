package corundum.rubinated_nether.backport.network;

import corundum.rubinated_nether.backport.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;

import javax.annotation.Nullable;

public class PayloadRegistrar {
    private final String version;
    private final boolean optional;
    private final HandlerThread thread;

    public PayloadRegistrar(String version) {
        this(version, false, HandlerThread.MAIN);
    }

    private PayloadRegistrar(String version, boolean optional, HandlerThread thread) {
        this.version = version;
        this.optional = optional;
        this.thread = thread;
    }

    public <T extends CustomPacketPayload> PayloadRegistrar playToClient(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> handler) {
        return register(type, codec, handler, PacketFlow.CLIENTBOUND);
    }

    public <T extends CustomPacketPayload> PayloadRegistrar playToServer(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> handler) {
        return register(type, codec, handler, PacketFlow.SERVERBOUND);
    }

    public <T extends CustomPacketPayload> PayloadRegistrar playBidirectional(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> handler) {
        return register(type, codec, handler, null);
    }

    public PayloadRegistrar executesOn(HandlerThread thread) {
        return new PayloadRegistrar(this.version, this.optional, thread);
    }

    public PayloadRegistrar versioned(String version) {
        return new PayloadRegistrar(version, this.optional, this.thread);
    }

    public PayloadRegistrar optional() {
        return new PayloadRegistrar(this.version, true, this.thread);
    }

    private <T extends CustomPacketPayload> PayloadRegistrar register(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> handler, @Nullable PacketFlow flow) {
        PayloadChannel.register(new PayloadChannel.Registration<>(type, codec, handler, flow, this.version, this.optional, this.thread));
        return this;
    }
}
