package corundum.rubinated_nether.backport.event;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.eventbus.api.Event;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.Optional;

public class GetEnchantmentLevelEvent extends Event {
    private final ItemStack stack;
    private final Levels enchantments;
    @Nullable
    private final Enchantment targetEnchant;

    public GetEnchantmentLevelEvent() {
        this(ItemStack.EMPTY, Map.of(), null);
    }

    public GetEnchantmentLevelEvent(ItemStack stack, Map<Enchantment, Integer> enchantments, @Nullable Enchantment targetEnchant) {
        this.stack = stack;
        this.enchantments = new Levels(enchantments);
        this.targetEnchant = targetEnchant;
    }

    public ItemStack getStack() {
        return this.stack;
    }

    public Levels getEnchantments() {
        return this.enchantments;
    }

    @Nullable
    public Enchantment getTargetEnchant() {
        return this.targetEnchant;
    }

    public boolean isTargetting(Enchantment enchantment) {
        return this.targetEnchant == null || this.targetEnchant == enchantment;
    }

    public Optional<Enchantment> getHolder(Enchantment enchantment) {
        return Optional.of(enchantment);
    }

    public record Levels(Map<Enchantment, Integer> map) {
        public int getLevel(Enchantment enchantment) {
            return this.map.getOrDefault(enchantment, 0);
        }

        public void set(Enchantment enchantment, int level) {
            if (level <= 0) this.map.remove(enchantment);
            else this.map.put(enchantment, level);
        }

        public void upgrade(Enchantment enchantment, int level) {
            if (level > getLevel(enchantment)) set(enchantment, level);
        }
    }
}
