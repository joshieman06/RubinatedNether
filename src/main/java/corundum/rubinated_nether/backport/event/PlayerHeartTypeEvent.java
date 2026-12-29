package corundum.rubinated_nether.backport.event;

import corundum.rubinated_nether.backport.event.client.HeartType;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerEvent;

import javax.annotation.Nullable;

public class PlayerHeartTypeEvent extends PlayerEvent {
    @Nullable
    private HeartType type;

    public PlayerHeartTypeEvent() {
        this(null);
    }

    public PlayerHeartTypeEvent(Player player) {
        super(player);
    }

    @Nullable
    public HeartType getType() {
        return this.type;
    }

    public void setType(@Nullable HeartType type) {
        this.type = type;
    }
}
