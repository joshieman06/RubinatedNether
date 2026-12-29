package corundum.rubinated_nether.backport.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Function;

public class RegistryFriendlyByteBuf extends FriendlyByteBuf {
    private final RegistryAccess registryAccess;

    public RegistryFriendlyByteBuf(ByteBuf source, RegistryAccess registryAccess) {
        super(source);
        this.registryAccess = registryAccess;
    }

    public RegistryAccess registryAccess() {
        return this.registryAccess;
    }

    public static RegistryFriendlyByteBuf wrap(FriendlyByteBuf buffer) {
        return buffer instanceof RegistryFriendlyByteBuf registryBuffer ? registryBuffer : new RegistryFriendlyByteBuf(buffer, BuiltIn.ACCESS);
    }

    public static Function<ByteBuf, RegistryFriendlyByteBuf> decorator(RegistryAccess registryAccess) {
        return buffer -> new RegistryFriendlyByteBuf(buffer, registryAccess);
    }

    private static final class BuiltIn {
        static final RegistryAccess ACCESS = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
    }
}
