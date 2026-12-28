package corundum.rubinated_nether.backport.component;

import net.minecraft.world.flag.FeatureFlag;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

public class ItemProps extends Item.Properties {
	private final Map<DataComponentType<?>, Object> components = new LinkedHashMap<>();

	public <T> ItemProps component(DataComponentType<T> type, T value) {
		this.components.put(type, value);
		return this;
	}

	public <T> ItemProps component(Supplier<? extends DataComponentType<T>> type, T value) {
		return this.component(type.get(), value);
	}

	public Map<DataComponentType<?>, Object> components() {
		return Map.copyOf(this.components);
	}

	@Override
	public ItemProps food(FoodProperties food) {
		super.food(food);
		return this;
	}

	@Override
	public ItemProps stacksTo(int maxStackSize) {
		super.stacksTo(maxStackSize);
		return this;
	}

	@Override
	public ItemProps defaultDurability(int maxDamage) {
		super.defaultDurability(maxDamage);
		return this;
	}

	@Override
	public ItemProps durability(int maxDamage) {
		super.durability(maxDamage);
		return this;
	}

	@Override
	public ItemProps craftRemainder(Item craftingRemainingItem) {
		super.craftRemainder(craftingRemainingItem);
		return this;
	}

	@Override
	public ItemProps rarity(Rarity rarity) {
		super.rarity(rarity);
		return this;
	}

	@Override
	public ItemProps fireResistant() {
		super.fireResistant();
		return this;
	}

	@Override
	public ItemProps setNoRepair() {
		super.setNoRepair();
		return this;
	}

	@Override
	public ItemProps requiredFeatures(FeatureFlag... requiredFeatures) {
		super.requiredFeatures(requiredFeatures);
		return this;
	}
}
