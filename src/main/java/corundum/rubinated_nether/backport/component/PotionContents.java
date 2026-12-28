package corundum.rubinated_nether.backport.component;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;

import java.util.List;
import java.util.Optional;

public record PotionContents(Optional<Potion> potion, Optional<Integer> customColor, List<MobEffectInstance> customEffects) {
	public static final PotionContents EMPTY = new PotionContents(Optional.empty(), Optional.empty(), List.of());
	private static final int EMPTY_COLOR = 16253176;

	public PotionContents(Potion potion) {
		this(Optional.of(potion), Optional.empty(), List.of());
	}

	public static ItemStack createItemStack(Item item, Potion potion) {
		return PotionUtils.setPotion(new ItemStack(item), potion);
	}

	public boolean is(Potion potion) {
		return this.potion.isPresent() && this.potion.get() == potion && this.customEffects.isEmpty();
	}

	public Iterable<MobEffectInstance> getAllEffects() {
		return PotionUtils.getAllEffects(this.potion.orElse(Potions.EMPTY), this.customEffects);
	}

	public boolean hasEffects() {
		return !this.customEffects.isEmpty() || this.potion.isPresent() && !this.potion.get().getEffects().isEmpty();
	}

	public int getColor() {
		if (this.customColor.isPresent()) return this.customColor.get();
		if (this.potion.isEmpty()) return EMPTY_COLOR;
		return PotionUtils.getColor(PotionUtils.getAllEffects(this.potion.get(), this.customEffects));
	}
}
