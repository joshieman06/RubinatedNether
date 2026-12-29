package corundum.rubinated_nether.backport.network;

import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fml.event.IModBusEvent;

public class RegisterPayloadHandlersEvent extends Event implements IModBusEvent {
    public RegisterPayloadHandlersEvent() {}

    public PayloadRegistrar registrar(String version) {
        return new PayloadRegistrar(version);
    }
}
