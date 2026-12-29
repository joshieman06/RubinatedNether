package corundum.rubinated_nether.backport.network;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import java.util.Objects;

final class ClientPayloadAccess {
    private ClientPayloadAccess() {}

    static void send(Packet<?> packet) {
        ClientPacketListener listener = Objects.requireNonNull(Minecraft.getInstance().getConnection());
        listener.send(packet);
    }

    @Nullable
    static Player player() {
        return Minecraft.getInstance().player;
    }

    @Nullable
    static RegistryAccess registryAccess() {
        ClientPacketListener listener = Minecraft.getInstance().getConnection();
        return listener == null ? null : listener.registryAccess();
    }
}
