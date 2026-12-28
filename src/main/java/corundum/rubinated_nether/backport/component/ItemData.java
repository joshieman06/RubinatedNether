package corundum.rubinated_nether.backport.component;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public final class ItemData {
	private ItemData() {}

	@Nullable
	public static <T> T get(ItemStack stack, DataComponentType<T> type) {
		if (stack.isEmpty()) return null;
		T value = getOwn(stack, type);
		if (value != null) return value;
		T byDefault = type.defaultValue(stack.getItem());
		return byDefault == null || type.isHidden(stack) ? null : byDefault;
	}

	@Nullable
	public static <T> T get(ItemStack stack, Supplier<? extends DataComponentType<T>> type) {
		return get(stack, type.get());
	}

	public static <T> T getOrDefault(ItemStack stack, DataComponentType<T> type, T defaultValue) {
		T value = get(stack, type);
		return value == null ? defaultValue : value;
	}

	public static <T> T getOrDefault(ItemStack stack, Supplier<? extends DataComponentType<T>> type, T defaultValue) {
		return getOrDefault(stack, type.get(), defaultValue);
	}

	public static boolean has(ItemStack stack, DataComponentType<?> type) {
		return get(stack, type) != null;
	}

	public static boolean has(ItemStack stack, Supplier<? extends DataComponentType<?>> type) {
		return has(stack, type.get());
	}

	@Nullable
	public static <T> T set(ItemStack stack, DataComponentType<T> type, @Nullable T value) {
		if (value == null) return remove(stack, type);
		if (stack.isEmpty()) return null;
		T old = get(stack, type);
		type.setHidden(stack, false);
		if (value.equals(type.defaultValue(stack.getItem()))) type.clear(stack);
		else type.write(stack, value);
		return old;
	}

	@Nullable
	public static <T> T set(ItemStack stack, Supplier<? extends DataComponentType<T>> type, @Nullable T value) {
		return set(stack, type.get(), value);
	}

	@Nullable
	public static <T> T remove(ItemStack stack, DataComponentType<T> type) {
		if (stack.isEmpty()) return null;
		T old = get(stack, type);
		type.clear(stack);
		if (type.defaultValue(stack.getItem()) != null) type.setHidden(stack, true);
		return old;
	}

	@Nullable
	public static <T> T remove(ItemStack stack, Supplier<? extends DataComponentType<T>> type) {
		return remove(stack, type.get());
	}

	@Nullable
	public static <T> T update(ItemStack stack, DataComponentType<T> type, T defaultValue, UnaryOperator<T> updater) {
		return set(stack, type, updater.apply(getOrDefault(stack, type, defaultValue)));
	}

	@Nullable
	public static <T> T update(ItemStack stack, Supplier<? extends DataComponentType<T>> type, T defaultValue, UnaryOperator<T> updater) {
		return update(stack, type.get(), defaultValue, updater);
	}

	@Nullable
	public static <T, U> T update(ItemStack stack, DataComponentType<T> type, T defaultValue, U updateContext, BiFunction<T, U, T> updater) {
		return set(stack, type, updater.apply(getOrDefault(stack, type, defaultValue), updateContext));
	}

	@Nullable
	public static <T, U> T update(ItemStack stack, Supplier<? extends DataComponentType<T>> type, T defaultValue, U updateContext, BiFunction<T, U, T> updater) {
		return update(stack, type.get(), defaultValue, updateContext, updater);
	}

	@Nullable
	public static <T> T getOwn(ItemStack stack, DataComponentType<T> type) {
		return stack.getTag() == null ? null : type.read(stack);
	}

	@Nullable
	public static <T> T getDefault(Item item, DataComponentType<T> type) {
		return type.defaultValue(item);
	}

	@Nullable
	public static <T> T getDefault(Item item, Supplier<? extends DataComponentType<T>> type) {
		return getDefault(item, type.get());
	}

	public static <T> T getDefaultOr(Item item, DataComponentType<T> type, T fallback) {
		T value = type.defaultValue(item);
		return value == null ? fallback : value;
	}

	public static <T> void copy(ItemStack from, ItemStack to, DataComponentType<T> type) {
		set(to, type, get(from, type));
	}
}
