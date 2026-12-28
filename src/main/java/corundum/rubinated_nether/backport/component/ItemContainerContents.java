package corundum.rubinated_nether.backport.component;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.stream.Stream;

public final class ItemContainerContents {
	public static final ItemContainerContents EMPTY = new ItemContainerContents(NonNullList.create());

	private final NonNullList<ItemStack> items;

	private ItemContainerContents(NonNullList<ItemStack> items) {
		this.items = items;
	}

	public static ItemContainerContents fromItems(List<ItemStack> items) {
		int last = items.size() - 1;
		while (last >= 0 && items.get(last).isEmpty()) last--;
		if (last < 0) return EMPTY;
		NonNullList<ItemStack> copy = NonNullList.withSize(last + 1, ItemStack.EMPTY);
		for (int i = 0; i <= last; i++) copy.set(i, items.get(i).copy());
		return new ItemContainerContents(copy);
	}

	public void copyInto(NonNullList<ItemStack> list) {
		for (int i = 0; i < list.size(); i++) {
			list.set(i, i < this.items.size() ? this.items.get(i).copy() : ItemStack.EMPTY);
		}
	}

	public ItemStack copyOne() {
		return this.items.isEmpty() ? ItemStack.EMPTY : this.items.get(0).copy();
	}

	public Stream<ItemStack> stream() {
		return this.items.stream().map(ItemStack::copy);
	}

	public Stream<ItemStack> nonEmptyStream() {
		return this.items.stream().filter(stack -> !stack.isEmpty()).map(ItemStack::copy);
	}

	public Iterable<ItemStack> nonEmptyItems() {
		return () -> this.nonEmptyStream().iterator();
	}

	public Iterable<ItemStack> nonEmptyItemsCopy() {
		return this.nonEmptyItems();
	}

	public int getSlots() {
		return this.items.size();
	}

	public ItemStack getStackInSlot(int slot) {
		return this.items.get(slot).copy();
	}

	List<ItemStack> itemsUnsafe() {
		return this.items;
	}

	@Override
	public boolean equals(Object other) {
		return this == other || other instanceof ItemContainerContents contents && StackLists.matches(this.items, contents.items);
	}

	@Override
	public int hashCode() {
		return StackLists.hash(this.items);
	}
}
