package corundum.rubinated_nether.backport.attachment;

import com.mojang.serialization.Codec;
import corundum.rubinated_nether.backport.registry.BackportRegistries;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;
import java.util.Objects;
import java.util.function.Supplier;

public final class AttachmentType<T> implements BackportRegistries.Named {
	final Supplier<T> defaultValueSupplier;
	@Nullable
	final Codec<T> codec;
	final boolean copyOnDeath;
	private ResourceLocation id;

	private AttachmentType(Builder<T> builder) {
		this.defaultValueSupplier = builder.defaultValueSupplier;
		this.codec = builder.codec;
		this.copyOnDeath = builder.copyOnDeath;
	}

	public static <T> Builder<T> builder(Supplier<T> defaultValueSupplier) {
		return new Builder<>(defaultValueSupplier);
	}

	@Override
	public void setRegistryId(ResourceLocation id) {
		this.id = id;
	}

	public ResourceLocation id() {
		return Objects.requireNonNull(this.id, "Attachment type is not registered");
	}

	@Override
	public String toString() {
		return String.valueOf(this.id);
	}

	public static class Builder<T> {
		private final Supplier<T> defaultValueSupplier;
		@Nullable
		private Codec<T> codec;
		private boolean copyOnDeath;

		private Builder(Supplier<T> defaultValueSupplier) {
			this.defaultValueSupplier = Objects.requireNonNull(defaultValueSupplier);
		}

		public Builder<T> serialize(Codec<T> codec) {
			this.codec = Objects.requireNonNull(codec);
			return this;
		}

		public Builder<T> copyOnDeath() {
			if (this.codec == null) throw new IllegalStateException("copyOnDeath requires a serializer");
			this.copyOnDeath = true;
			return this;
		}

		public AttachmentType<T> build() {
			return new AttachmentType<>(this);
		}
	}
}
