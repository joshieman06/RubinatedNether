package corundum.rubinated_nether.backport.component;

import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.BundleTooltip;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public final class BundleContents {
	public static final int MAX_WEIGHT = 64;
	public static final BundleContents EMPTY = new BundleContents(List.of());

	private final List<ItemStack> items;
	private final int weight;

	public BundleContents(List<ItemStack> items) {
		this.items = items;
		this.weight = weightOf(items);
	}

	private static int weightOf(List<ItemStack> items) {
		int weight = 0;
		for (ItemStack stack : items) weight += getWeight(stack) * stack.getCount();
		return weight;
	}

	static int getWeight(ItemStack stack) {
		if (stack.is(Items.BUNDLE)) {
			return 4 + ItemData.getOrDefault(stack, DataComponents.BUNDLE_CONTENTS, EMPTY).weight();
		}
		if ((stack.is(Items.BEEHIVE) || stack.is(Items.BEE_NEST)) && stack.hasTag()) {
			CompoundTag tag = BlockItem.getBlockEntityData(stack);
			if (tag != null && !tag.getList("Bees", 10).isEmpty()) return MAX_WEIGHT;
		}
		return MAX_WEIGHT / Math.max(1, stack.getMaxStackSize());
	}

	public ItemStack getItemUnsafe(int index) {
		return this.items.get(index);
	}

	public Stream<ItemStack> itemCopyStream() {
		return this.items.stream().map(ItemStack::copy);
	}

	public Iterable<ItemStack> items() {
		return this.items;
	}

	public Iterable<ItemStack> itemsCopy() {
		return this.items.stream().map(ItemStack::copy).toList();
	}

	public int size() {
		return this.items.size();
	}

	public int weight() {
		return this.weight;
	}

	public boolean isEmpty() {
		return this.items.isEmpty();
	}

	public BundleTooltip toTooltip() {
		NonNullList<ItemStack> list = NonNullList.create();
		this.itemCopyStream().forEach(list::add);
		return new BundleTooltip(list, this.weight);
	}

	@Override
	public boolean equals(Object other) {
		return this == other || other instanceof BundleContents contents && this.weight == contents.weight && StackLists.matches(this.items, contents.items);
	}

	@Override
	public int hashCode() {
		return StackLists.hash(this.items);
	}

	@Override
	public String toString() {
		return "BundleContents" + this.items;
	}

	public static class Mutable {
		private final List<ItemStack> items;
		private int weight;

		public Mutable(BundleContents contents) {
			this.items = new ArrayList<>(contents.items);
			this.weight = contents.weight;
		}

		public Mutable clearItems() {
			this.items.clear();
			this.weight = 0;
			return this;
		}

		private int findStackIndex(ItemStack stack) {
			if (!stack.isStackable()) return -1;
			for (int i = 0; i < this.items.size(); i++) {
				if (ItemStack.isSameItemSameTags(this.items.get(i), stack)) return i;
			}
			return -1;
		}

		private int getMaxAmountToAdd(ItemStack stack) {
			return Math.max((MAX_WEIGHT - this.weight) / Math.max(1, getWeight(stack)), 0);
		}

		public int tryInsert(ItemStack stack) {
			if (stack.isEmpty() || !stack.getItem().canFitInsideContainerItems()) return 0;
			int amount = Math.min(stack.getCount(), this.getMaxAmountToAdd(stack));
			if (amount == 0) return 0;
			this.weight += getWeight(stack) * amount;
			int index = this.findStackIndex(stack);
			if (index != -1) {
				ItemStack existing = this.items.remove(index);
				ItemStack merged = existing.copyWithCount(existing.getCount() + amount);
				stack.shrink(amount);
				this.items.add(0, merged);
			} else {
				this.items.add(0, stack.split(amount));
			}
			return amount;
		}

		public int tryTransfer(Slot slot, Player player) {
			ItemStack stack = slot.getItem();
			int amount = this.getMaxAmountToAdd(stack);
			return this.tryInsert(slot.safeTake(stack.getCount(), amount, player));
		}

		@Nullable
		public ItemStack removeOne() {
			if (this.items.isEmpty()) return null;
			ItemStack stack = this.items.remove(0).copy();
			this.weight -= getWeight(stack) * stack.getCount();
			return stack;
		}

		public int weight() {
			return this.weight;
		}

		public BundleContents toImmutable() {
			return this.items.isEmpty() ? EMPTY : new BundleContents(List.copyOf(this.items));
		}
	}
}
