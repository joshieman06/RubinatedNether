package corundum.rubinated_nether.backport.network.codec;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ChunkPos;

import java.util.UUID;

public final class VanillaStreamCodecs {
    public static final StreamCodec<ByteBuf, ResourceLocation> RESOURCE_LOCATION = ByteBufCodecs.friendly(FriendlyByteBuf::writeResourceLocation, FriendlyByteBuf::readResourceLocation);
    public static final StreamCodec<ByteBuf, BlockPos> BLOCK_POS = ByteBufCodecs.friendly(FriendlyByteBuf::writeBlockPos, FriendlyByteBuf::readBlockPos);
    public static final StreamCodec<ByteBuf, ChunkPos> CHUNK_POS = ByteBufCodecs.friendly(FriendlyByteBuf::writeChunkPos, FriendlyByteBuf::readChunkPos);
    public static final StreamCodec<ByteBuf, GlobalPos> GLOBAL_POS = ByteBufCodecs.friendly(FriendlyByteBuf::writeGlobalPos, FriendlyByteBuf::readGlobalPos);
    public static final StreamCodec<ByteBuf, UUID> UUID = ByteBufCodecs.friendly(FriendlyByteBuf::writeUUID, FriendlyByteBuf::readUUID);
    public static final StreamCodec<ByteBuf, Component> COMPONENT = ByteBufCodecs.friendly(FriendlyByteBuf::writeComponent, FriendlyByteBuf::readComponent);
    public static final StreamCodec<ByteBuf, ItemStack> ITEM_STACK = ByteBufCodecs.friendly((buffer, stack) -> buffer.writeItemStack(stack, false), FriendlyByteBuf::readItem);
    public static final StreamCodec<ByteBuf, Ingredient> INGREDIENT = ByteBufCodecs.friendly((buffer, ingredient) -> ingredient.toNetwork(buffer), Ingredient::fromNetwork);
    public static final StreamCodec<ByteBuf, CompoundTag> COMPOUND_TAG = ByteBufCodecs.COMPOUND_TAG;

    private VanillaStreamCodecs() {}

    public static <T> StreamCodec<ByteBuf, ResourceKey<T>> resourceKey(ResourceKey<? extends Registry<T>> registry) {
        return RESOURCE_LOCATION.map(id -> ResourceKey.create(registry, id), ResourceKey::location);
    }

    public static <T> StreamCodec<ByteBuf, TagKey<T>> tagKey(ResourceKey<? extends Registry<T>> registry) {
        return RESOURCE_LOCATION.map(id -> TagKey.create(registry, id), TagKey::location);
    }
}
