package corundum.rubinated_nether.backport.event;

import net.minecraftforge.eventbus.api.Event;

public enum TriState {
    TRUE(Event.Result.ALLOW),
    DEFAULT(Event.Result.DEFAULT),
    FALSE(Event.Result.DENY);

    private final Event.Result result;

    TriState(Event.Result result) {
        this.result = result;
    }

    public boolean isTrue() {
        return this == TRUE;
    }

    public boolean isDefault() {
        return this == DEFAULT;
    }

    public boolean isFalse() {
        return this == FALSE;
    }

    public Event.Result toResult() {
        return this.result;
    }
}
