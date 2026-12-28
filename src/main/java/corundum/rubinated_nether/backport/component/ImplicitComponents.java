package corundum.rubinated_nether.backport.component;

import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;

import javax.annotation.Nullable;

public interface ImplicitComponents {
	void applyImplicitComponents(DataComponentMap componentInput);

	void collectImplicitComponents(DataComponentMap.Builder components);

	default void removeComponentsFromTag(CompoundTag tag) {}

	default DataComponentMap collectComponents() {
		DataComponentMap.Builder builder = DataComponentMap.builder();
		this.collectImplicitComponents(builder);
		return builder.build();
	}

	default ItemStack saveComponentsTo(ItemStack stack) {
		this.collectComponents().applyTo(stack);
		return stack;
	}

	static void applyContainer(BaseContainerBlockEntity container, DataComponentMap componentInput, NonNullList<ItemStack> items) {
		container.setCustomName(componentInput.get(DataComponents.CUSTOM_NAME));
		componentInput.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(items);
	}

	static void collectContainer(BaseContainerBlockEntity container, DataComponentMap.Builder components, NonNullList<ItemStack> items, @Nullable ResourceLocation lootTable) {
		components.set(DataComponents.CUSTOM_NAME, container.getCustomName());
		components.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
		components.set(DataComponents.CONTAINER_LOOT, lootTable);
	}

	static void removeContainerFromTag(CompoundTag tag) {
		tag.remove("CustomName");
		tag.remove("Lock");
		tag.remove("Items");
		tag.remove("LootTable");
		tag.remove("LootTableSeed");
	}
}
