package corundum.rubinated_nether.backport.event.client;

import net.minecraftforge.eventbus.api.Event;

public abstract class ClientTickEvent extends Event {
    public static class Pre extends ClientTickEvent {
        public Pre() {}
    }

    public static class Post extends ClientTickEvent {
        public Post() {}
    }
}
