package corundum.rubinated_nether.backport.event;

import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.Event;

import java.util.function.BooleanSupplier;

public abstract class LevelTickEvent extends Event {
    private final BooleanSupplier hasTime;
    private final Level level;

    protected LevelTickEvent(BooleanSupplier hasTime, Level level) {
        this.hasTime = hasTime;
        this.level = level;
    }

    public boolean hasTime() {
        return this.hasTime.getAsBoolean();
    }

    public Level getLevel() {
        return this.level;
    }

    public static class Pre extends LevelTickEvent {
        public Pre() {
            this(() -> false, null);
        }

        public Pre(BooleanSupplier hasTime, Level level) {
            super(hasTime, level);
        }
    }

    public static class Post extends LevelTickEvent {
        public Post() {
            this(() -> false, null);
        }

        public Post(BooleanSupplier hasTime, Level level) {
            super(hasTime, level);
        }
    }
}
