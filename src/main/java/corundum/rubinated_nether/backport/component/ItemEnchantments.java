package corundum.rubinated_nether.backport.component;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;

public final class ItemEnchantments {
	public static final ItemEnchantments EMPTY = new ItemEnchantments(Map.of());

	private final Map<Enchantment, Integer> enchantments;

	ItemEnchantments(Map<Enchantment, Integer> enchantments) {
		this.enchantments = Collections.unmodifiableMap(enchantments);
	}

	public int getLevel(Enchantment enchantment) {
		return this.enchantments.getOrDefault(enchantment, 0);
	}

	public Set<Enchantment> keySet() {
		return this.enchantments.keySet();
	}

	public Set<Map.Entry<Enchantment, Integer>> entrySet() {
		return this.enchantments.entrySet();
	}

	public int size() {
		return this.enchantments.size();
	}

	public boolean isEmpty() {
		return this.enchantments.isEmpty();
	}

	public static ItemEnchantments forCrafting(ItemStack stack) {
		return ItemData.getOrDefault(stack, componentFor(stack), EMPTY);
	}

	public static void set(ItemStack stack, ItemEnchantments enchantments) {
		ItemData.set(stack, componentFor(stack), enchantments);
	}

	public static ItemEnchantments update(ItemStack stack, Consumer<Mutable> updater) {
		Mutable mutable = new Mutable(forCrafting(stack));
		updater.accept(mutable);
		ItemEnchantments result = mutable.toImmutable();
		set(stack, result);
		return result;
	}

	private static DataComponentType<ItemEnchantments> componentFor(ItemStack stack) {
		return stack.is(Items.ENCHANTED_BOOK) ? DataComponents.STORED_ENCHANTMENTS : DataComponents.ENCHANTMENTS;
	}

	@Override
	public boolean equals(Object other) {
		return this == other || other instanceof ItemEnchantments that && this.enchantments.equals(that.enchantments);
	}

	@Override
	public int hashCode() {
		return this.enchantments.hashCode();
	}

	@Override
	public String toString() {
		return "ItemEnchantments{" + this.enchantments + "}";
	}

	public static class Mutable {
		private final Map<Enchantment, Integer> enchantments;

		public Mutable(ItemEnchantments enchantments) {
			this.enchantments = new LinkedHashMap<>(enchantments.enchantments);
		}

		public void set(Enchantment enchantment, int level) {
			if (level <= 0) this.enchantments.remove(enchantment);
			else this.enchantments.put(enchantment, Math.min(level, 255));
		}

		public void upgrade(Enchantment enchantment, int level) {
			if (level > 0) this.enchantments.merge(enchantment, Math.min(level, 255), Integer::max);
		}

		public void removeIf(Predicate<Enchantment> predicate) {
			this.enchantments.keySet().removeIf(predicate);
		}

		public int getLevel(Enchantment enchantment) {
			return this.enchantments.getOrDefault(enchantment, 0);
		}

		public Set<Enchantment> keySet() {
			return this.enchantments.keySet();
		}

		public ItemEnchantments toImmutable() {
			return this.enchantments.isEmpty() ? EMPTY : new ItemEnchantments(new LinkedHashMap<>(this.enchantments));
		}
	}
}
