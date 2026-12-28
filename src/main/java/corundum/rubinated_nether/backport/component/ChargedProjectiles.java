package corundum.rubinated_nether.backport.component;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class ChargedProjectiles {
	public static final ChargedProjectiles EMPTY = new ChargedProjectiles(List.of());

	private final List<ItemStack> items;

	private ChargedProjectiles(List<ItemStack> items) {
		this.items = items;
	}

	public static ChargedProjectiles of(ItemStack stack) {
		return new ChargedProjectiles(List.of(stack.copy()));
	}

	public static ChargedProjectiles of(List<ItemStack> stacks) {
		return stacks.isEmpty() ? EMPTY : new ChargedProjectiles(stacks.stream().map(ItemStack::copy).toList());
	}

	public boolean contains(Item item) {
		return this.items.stream().anyMatch(stack -> stack.is(item));
	}

	public List<ItemStack> getItems() {
		return this.items.stream().map(ItemStack::copy).toList();
	}

	public boolean isEmpty() {
		return this.items.isEmpty();
	}

	@Override
	public boolean equals(Object other) {
		return this == other || other instanceof ChargedProjectiles charged && StackLists.matches(this.items, charged.items);
	}

	@Override
	public int hashCode() {
		return StackLists.hash(this.items);
	}
}
