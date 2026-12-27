package corundum.rubinated_nether.backport.registry;

import com.mojang.datafixers.util.Either;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nullable;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;

public class DeferredHolder<R, T extends R> implements Holder<T> {
	protected final ResourceKey<R> key;
	@Nullable
	private final RegistryObject<T> object;
	@Nullable
	private final Supplier<? extends T> factory;
	@Nullable
	private T localValue;

	protected DeferredHolder(ResourceKey<R> key, RegistryObject<T> object) {
		this.key = Objects.requireNonNull(key);
		this.object = object;
		this.factory = null;
	}

	DeferredHolder(ResourceKey<R> key, Supplier<? extends T> factory) {
		this.key = Objects.requireNonNull(key);
		this.object = null;
		this.factory = factory;
	}

	public static <R, T extends R> DeferredHolder<R, T> create(ResourceKey<? extends Registry<R>> registryKey, ResourceLocation valueName) {
		return new DeferredHolder<>(ResourceKey.create(registryKey, valueName), RegistryObject.create(valueName, registryKey, valueName.getNamespace()));
	}

	public static <R, T extends R> DeferredHolder<R, T> create(ResourceKey<R> key) {
		return create(ResourceKey.createRegistryKey(key.registry()), key.location());
	}

	@Override
	public T value() {
		if (this.object != null) return this.object.get();
		T value = this.localValue;
		if (value == null) {
			synchronized (this) {
				value = this.localValue;
				if (value == null) {
					value = Objects.requireNonNull(this.factory.get());
					if (value instanceof BackportRegistries.Named named) named.setRegistryId(this.getId());
					this.localValue = value;
				}
			}
		}
		return value;
	}

	@Override
	public T get() {
		return this.value();
	}

	public Optional<T> asOptional() {
		return this.isBound() ? Optional.of(this.value()) : Optional.empty();
	}

	public ResourceLocation getId() {
		return this.key.location();
	}

	public ResourceKey<R> getKey() {
		return this.key;
	}

	public String getRegisteredName() {
		return this.getId().toString();
	}

	@SuppressWarnings("unchecked")
	public Holder<R> getDelegate() {
		return (Holder<R>) this.registryHolder();
	}

	private Holder<T> registryHolder() {
		if (this.object == null) return Holder.direct(this.value());
		return this.object.getHolder().orElseThrow(() -> new NullPointerException("Trying to access unbound value: " + this.key));
	}

	@Override
	public boolean isBound() {
		return this.object == null || this.object.isPresent();
	}

	@Override
	public boolean is(ResourceLocation id) {
		return id.equals(this.key.location());
	}

	@Override
	public boolean is(ResourceKey<T> key) {
		return (ResourceKey<?>) key == this.key;
	}

	@Override
	@SuppressWarnings("unchecked")
	public boolean is(Predicate<ResourceKey<T>> filter) {
		return filter.test((ResourceKey<T>) this.key);
	}

	@Override
	public boolean is(TagKey<T> tag) {
		return this.isBound() && this.registryHolder().is(tag);
	}

	@Override
	public Stream<TagKey<T>> tags() {
		return this.isBound() ? this.registryHolder().tags() : Stream.empty();
	}

	@Override
	@SuppressWarnings("unchecked")
	public Either<ResourceKey<T>, T> unwrap() {
		return Either.left((ResourceKey<T>) this.key);
	}

	@Override
	@SuppressWarnings("unchecked")
	public Optional<ResourceKey<T>> unwrapKey() {
		return Optional.of((ResourceKey<T>) this.key);
	}

	@Override
	public Kind kind() {
		return Kind.REFERENCE;
	}

	@Override
	public boolean canSerializeIn(HolderOwner<T> owner) {
		return this.isBound() && this.registryHolder().canSerializeIn(owner);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) return true;
		return obj instanceof Holder<?> holder && holder.kind() == Kind.REFERENCE && holder.isBound() && holder.unwrapKey().orElse(null) == (ResourceKey<?>) this.key;
	}

	@Override
	public int hashCode() {
		return this.key.hashCode();
	}

	@Override
	public String toString() {
		return "DeferredHolder{" + this.key + "}";
	}
}
