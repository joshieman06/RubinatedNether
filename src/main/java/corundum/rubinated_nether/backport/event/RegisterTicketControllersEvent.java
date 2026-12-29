package corundum.rubinated_nether.backport.event;

import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fml.event.IModBusEvent;

import java.util.HashSet;
import java.util.Set;

public class RegisterTicketControllersEvent extends Event implements IModBusEvent {
    private final Set<TicketController> controllers = new HashSet<>();

    public RegisterTicketControllersEvent() {}

    public void register(TicketController controller) {
        if (!this.controllers.add(controller)) throw new IllegalArgumentException("Ticket controller already registered: " + controller.id());
    }
}
