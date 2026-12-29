package corundum.rubinated_nether.backport.event;

import corundum.rubinated_nether.mixin.accessors.BackportPotionBrewingInvoker;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fml.event.IModBusEvent;

import java.util.function.Supplier;

public class RegisterBrewingRecipesEvent extends Event implements IModBusEvent {
    private final Builder builder = new Builder();

    public RegisterBrewingRecipesEvent() {}

    public Builder getBuilder() {
        return this.builder;
    }

    public static class Builder {
        public void addMix(Potion input, Item reagent, Potion result) {
            BackportPotionBrewingInvoker.rn$addMix(input, reagent, result);
        }

        public void addMix(Potion input, Item reagent, Supplier<? extends Potion> result) {
            addMix(input, reagent, result.get());
        }
    }
}
