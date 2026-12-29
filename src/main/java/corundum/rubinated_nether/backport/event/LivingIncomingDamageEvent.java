package corundum.rubinated_nether.backport.event;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.Cancelable;

@Cancelable
public class LivingIncomingDamageEvent extends LivingEvent {
    private final DamageSource source;
    private final float originalAmount;
    private float amount;

    public LivingIncomingDamageEvent() {
        this(null, null, 0.0F);
    }

    public LivingIncomingDamageEvent(LivingEntity entity, DamageSource source, float amount) {
        super(entity);
        this.source = source;
        this.originalAmount = amount;
        this.amount = amount;
    }

    public DamageSource getSource() {
        return this.source;
    }

    public float getAmount() {
        return this.amount;
    }

    public float getOriginalAmount() {
        return this.originalAmount;
    }

    public void setAmount(float newDamage) {
        this.amount = newDamage;
    }
}
