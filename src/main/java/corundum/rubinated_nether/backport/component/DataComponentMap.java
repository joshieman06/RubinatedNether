package corundum.rubinated_nether.backport.component;

import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

public abstract class DataComponentMap {
	public static final DataComponentMap EMPTY = new Simple(Map.of());

	@Nullable
	public abstract <T> T get(DataComponentType<T> type);

	@Nullable
	public <T> T get(Supplier<? extends DataComponentType<T>> type) {
		return this.get(type.get());
	}

	public <T> T getOrDefault(DataComponentType<T> type, T defaultValue) {
		T value = this.get(type);
		return value == null ? defaultValue : value;
	}

	public <T> T getOrDefault(Supplier<? extends DataComponentType<T>> type, T defaultValue) {
		return this.getOrDefault(type.get(), defaultValue);
	}

	public boolean has(DataComponentType<?> type) {
		return this.get(type) != null;
	}

	public static DataComponentMap of(ItemStack stack) {
		return new DataComponentMap() {
			@Nullable
			@Override
			public <T> T get(DataComponentType<T> type) {
				return ItemData.get(stack, type);
			}

			@Override
			public void applyTo(ItemStack target) {
				if (target != stack) target.setTag(stack.getTag() == null ? null : stack.getTag().copy());
			}
		};
	}

	public abstract void applyTo(ItemStack stack);

	public static Builder builder() {
		return new Builder();
	}

	private static final class Simple extends DataComponentMap {
		private final Map<DataComponentType<?>, Object> values;

		private Simple(Map<DataComponentType<?>, Object> values) {
			this.values = values;
		}

		@Nullable
		@Override
		@SuppressWarnings("unchecked")
		public <T> T get(DataComponentType<T> type) {
			return (T) this.values.get(type);
		}

		@Override
		@SuppressWarnings("unchecked")
		public void applyTo(ItemStack stack) {
			this.values.forEach((type, value) -> ItemData.set(stack, (DataComponentType<Object>) type, value));
		}

		@Override
		public String toString() {
			return this.values.toString();
		}
	}

	public static class Builder {
		private final Map<DataComponentType<?>, Object> values = new LinkedHashMap<>();

		public <T> Builder set(DataComponentType<T> type, @Nullable T value) {
			if (value == null) this.values.remove(type);
			else this.values.put(type, value);
			return this;
		}

		public <T> Builder set(Supplier<? extends DataComponentType<T>> type, @Nullable T value) {
			return this.set(type.get(), value);
		}

		public Set<DataComponentType<?>> keySet() {
			return this.values.keySet();
		}

		public DataComponentMap build() {
			return new Simple(new LinkedHashMap<>(this.values));
		}
	}
}
