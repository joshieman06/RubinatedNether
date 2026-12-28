package corundum.rubinated_nether.backport.component;

import com.mojang.serialization.Codec;
import corundum.rubinated_nether.RubinatedNether;
import corundum.rubinated_nether.backport.network.RegistryFriendlyByteBuf;
import corundum.rubinated_nether.backport.network.codec.StreamCodec;
import corundum.rubinated_nether.backport.registry.BackportRegistries;
import corundum.rubinated_nether.backport.registry.DeferredHolder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.Objects;

public class DataComponentType<T> implements BackportRegistries.Named {
	public static final String ROOT = RubinatedNether.MODID;
	private static final String REMOVED = "!";

	@Nullable
	private final Codec<T> codec;
	@Nullable
	private final StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec;
	private final DecodeCache<T> cache = new DecodeCache<>();
	private ResourceLocation id;
	private String key;

	protected DataComponentType(@Nullable Codec<T> codec, @Nullable StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
		this.codec = codec;
		this.streamCodec = streamCodec;
	}

	public static <T> Builder<T> builder() {
		return new Builder<>();
	}

	@Nullable
	public static DataComponentType<?> byId(ResourceLocation id) {
		DataComponentType<?> vanilla = DataComponents.byId(id);
		if (vanilla != null) return vanilla;
		DeferredHolder<DataComponentType<?>, ? extends DataComponentType<?>> holder = BackportRegistries.entries(BackportRegistries.DATA_COMPONENT_TYPE).get(id);
		return holder == null ? null : holder.get();
	}

	@Override
	public void setRegistryId(ResourceLocation id) {
		this.id = id;
		this.key = id.getNamespace().equals(RubinatedNether.MODID) || id.getNamespace().equals("minecraft") ? id.getPath() : id.toString();
	}

	public ResourceLocation id() {
		return Objects.requireNonNull(this.id, "Component type is not registered");
	}

	@Nullable
	public Codec<T> codec() {
		return this.codec;
	}

	@Nullable
	public StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec() {
		return this.streamCodec;
	}

	@Nullable
	protected T read(ItemStack stack) {
		CompoundTag root = stack.getTagElement(ROOT);
		if (root == null) return null;
		Tag tag = root.get(this.key);
		return tag == null ? null : this.cache.get(tag, this::decode);
	}

	@Nullable
	private T decode(Tag tag) {
		return this.codec.parse(NbtOps.INSTANCE, tag)
				.resultOrPartial(error -> RubinatedNether.LOGGER.warn("Could not read component {}: {}", this.id, error))
				.orElse(null);
	}

	protected void write(ItemStack stack, T value) {
		this.codec.encodeStart(NbtOps.INSTANCE, value)
				.resultOrPartial(error -> RubinatedNether.LOGGER.error("Could not write component {}: {}", this.id, error))
				.ifPresent(tag -> stack.getOrCreateTagElement(ROOT).put(this.key, tag));
	}

	protected void clear(ItemStack stack) {
		removeNested(stack, ROOT, this.key);
	}

	@Nullable
	@SuppressWarnings("unchecked")
	protected T defaultValue(Item item) {
		var defaults = ((ItemDefaults) item).rn$defaultComponents();
		return defaults == null ? null : (T) defaults.get(this);
	}

	protected boolean canHideDefault() {
		return true;
	}

	final boolean isHidden(ItemStack stack) {
		if (!this.canHideDefault()) return false;
		CompoundTag root = stack.getTagElement(ROOT);
		return root != null && root.contains(REMOVED + this.key);
	}

	final void setHidden(ItemStack stack, boolean hidden) {
		if (!this.canHideDefault()) return;
		if (hidden) stack.getOrCreateTagElement(ROOT).putBoolean(REMOVED + this.key, true);
		else removeNested(stack, ROOT, REMOVED + this.key);
	}

	static void removeNested(ItemStack stack, String compound, String key) {
		CompoundTag tag = stack.getTagElement(compound);
		if (tag == null) return;
		tag.remove(key);
		if (tag.isEmpty()) stack.removeTagKey(compound);
	}

	@Override
	public String toString() {
		return String.valueOf(this.id);
	}

	public static class Builder<T> {
		@Nullable
		private Codec<T> codec;
		@Nullable
		private StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec;

		public Builder<T> persistent(Codec<T> codec) {
			this.codec = codec;
			return this;
		}

		public Builder<T> networkSynchronized(StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
			this.streamCodec = streamCodec;
			return this;
		}

		public Builder<T> cacheEncoding() {
			return this;
		}

		public DataComponentType<T> build() {
			return new DataComponentType<>(Objects.requireNonNull(this.codec, "A component needs a persistent codec on 1.20.1"), this.streamCodec);
		}
	}
}
