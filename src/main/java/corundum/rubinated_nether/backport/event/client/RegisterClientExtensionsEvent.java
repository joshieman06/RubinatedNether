package corundum.rubinated_nether.backport.event.client;

import corundum.rubinated_nether.mixin.accessors.BackportItemAccessor;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fml.event.IModBusEvent;

import java.util.HashSet;
import java.util.Set;

public class RegisterClientExtensionsEvent extends Event implements IModBusEvent {
    private final Set<Item> registered = new HashSet<>();

    public RegisterClientExtensionsEvent() {}

    public void registerItem(IClientItemExtensions extensions, Item... items) {
        for (Item item : items) {
            if (!this.registered.add(item)) throw new IllegalStateException("Client extensions are already registered for " + item);
            ((BackportItemAccessor) item).rn$setRenderProperties(extensions);
        }
    }
}
