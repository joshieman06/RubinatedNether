package corundum.rubinated_nether.backport.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.RegistryObject;

public class DeferredBlock<T extends Block> extends DeferredHolder<Block, T> implements ItemLike {
	protected DeferredBlock(ResourceKey<Block> key, RegistryObject<T> object) {
		super(key, object);
	}

	public static <T extends Block> DeferredBlock<T> createBlock(ResourceLocation key) {
		return new DeferredBlock<>(ResourceKey.create(Registries.BLOCK, key), RegistryObject.create(key, Registries.BLOCK, key.getNamespace()));
	}

	public ItemStack toStack() {
		return this.toStack(1);
	}

	public ItemStack toStack(int count) {
		ItemStack stack = this.asItem().getDefaultInstance();
		if (stack.isEmpty()) throw new IllegalStateException("Block does not have a corresponding item: " + this.key);
		stack.setCount(count);
		return stack;
	}

	@Override
	public Item asItem() {
		return this.get().asItem();
	}
}
