package corundum.rubinated_nether.backport.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.registries.RegistryObject;

public class DeferredItem<T extends Item> extends DeferredHolder<Item, T> implements ItemLike {
	protected DeferredItem(ResourceKey<Item> key, RegistryObject<T> object) {
		super(key, object);
	}

	public static <T extends Item> DeferredItem<T> createItem(ResourceLocation key) {
		return new DeferredItem<>(ResourceKey.create(Registries.ITEM, key), RegistryObject.create(key, Registries.ITEM, key.getNamespace()));
	}

	public ItemStack toStack() {
		return this.toStack(1);
	}

	public ItemStack toStack(int count) {
		ItemStack stack = this.asItem().getDefaultInstance();
		if (stack.isEmpty()) throw new IllegalStateException("Obtained empty item stack; incorrect getDefaultInstance() call?");
		stack.setCount(count);
		return stack;
	}

	@Override
	public Item asItem() {
		return this.get();
	}
}
