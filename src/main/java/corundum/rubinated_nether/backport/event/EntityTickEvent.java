package corundum.rubinated_nether.backport.event;

import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.eventbus.api.Cancelable;

public abstract class EntityTickEvent extends EntityEvent {
    protected EntityTickEvent(Entity entity) {
        super(entity);
    }

    @Cancelable
    public static class Pre extends EntityTickEvent {
        public Pre() {
            this(null);
        }

        public Pre(Entity entity) {
            super(entity);
        }
    }

    public static class Post extends EntityTickEvent {
        public Post() {
            this(null);
        }

        public Post(Entity entity) {
            super(entity);
        }
    }
}
