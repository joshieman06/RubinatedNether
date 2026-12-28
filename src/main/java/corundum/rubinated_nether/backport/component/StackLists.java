package corundum.rubinated_nether.backport.component;

import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Objects;

public final class StackLists {
	private StackLists() {}

	public static boolean matches(List<ItemStack> list, List<ItemStack> other) {
		if (list.size() != other.size()) return false;
		for (int i = 0; i < list.size(); i++) {
			if (!ItemStack.matches(list.get(i), other.get(i))) return false;
		}
		return true;
	}

	public static int hash(List<ItemStack> list) {
		int hash = 0;
		for (ItemStack stack : list) hash = hash * 31 + Objects.hash(stack.getItem(), stack.getTag());
		return hash;
	}
}
