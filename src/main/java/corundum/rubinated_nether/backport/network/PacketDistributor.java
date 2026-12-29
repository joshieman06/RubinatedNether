package corundum.rubinated_nether.backport.network;

import net.minecraft.network.protocol.Packet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.server.ServerLifecycleHooks;

import javax.annotation.Nullable;
import java.util.Objects;

public final class PacketDistributor {
    private PacketDistributor() {}

    public static void sendToServer(CustomPacketPayload payload, CustomPacketPayload... payloads) {
        if (!FMLEnvironment.dist.isClient()) throw new IllegalStateException("Cannot send serverbound payloads on the server");
        ClientPayloadAccess.send(PayloadChannel.toServer(payload));
        for (CustomPacketPayload other : payloads) {
            ClientPayloadAccess.send(PayloadChannel.toServer(other));
        }
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload, CustomPacketPayload... payloads) {
        player.connection.send(PayloadChannel.toClient(payload, payloads));
    }

    public static void sendToPlayersInDimension(ServerLevel level, CustomPacketPayload payload, CustomPacketPayload... payloads) {
        level.getServer().getPlayerList().broadcastAll(PayloadChannel.toClient(payload, payloads), level.dimension());
    }

    public static void sendToPlayersNear(ServerLevel level, @Nullable ServerPlayer excluded, double x, double y, double z, double radius, CustomPacketPayload payload, CustomPacketPayload... payloads) {
        level.getServer().getPlayerList().broadcast(excluded, x, y, z, radius, level.dimension(), PayloadChannel.toClient(payload, payloads));
    }

    public static void sendToAllPlayers(CustomPacketPayload payload, CustomPacketPayload... payloads) {
        MinecraftServer server = Objects.requireNonNull(ServerLifecycleHooks.getCurrentServer(), "Cannot send clientbound payloads on the client");
        server.getPlayerList().broadcastAll(PayloadChannel.toClient(payload, payloads));
    }

    public static void sendToPlayersTrackingEntity(Entity entity, CustomPacketPayload payload, CustomPacketPayload... payloads) {
        if (entity.level().isClientSide()) throw new IllegalStateException("Cannot send clientbound payloads on the client");
        if (entity.level().getChunkSource() instanceof ServerChunkCache chunks) {
            chunks.broadcast(entity, PayloadChannel.toClient(payload, payloads));
        }
    }

    public static void sendToPlayersTrackingEntityAndSelf(Entity entity, CustomPacketPayload payload, CustomPacketPayload... payloads) {
        if (entity.level().isClientSide()) throw new IllegalStateException("Cannot send clientbound payloads on the client");
        if (entity.level().getChunkSource() instanceof ServerChunkCache chunks) {
            chunks.broadcastAndSend(entity, PayloadChannel.toClient(payload, payloads));
        }
    }

    public static void sendToPlayersTrackingChunk(ServerLevel level, ChunkPos chunkPos, CustomPacketPayload payload, CustomPacketPayload... payloads) {
        Packet<?> packet = PayloadChannel.toClient(payload, payloads);
        for (ServerPlayer player : level.getChunkSource().chunkMap.getPlayers(chunkPos, false)) {
            player.connection.send(packet);
        }
    }
}
