package corundum.rubinated_nether.backport.component;

import net.minecraft.world.item.Rarity;

import javax.annotation.Nullable;
import java.util.Map;

public interface ItemDefaults {
	@Nullable
	Map<DataComponentType<?>, Object> rn$defaultComponents();

	Rarity rn$baseRarity();
}
