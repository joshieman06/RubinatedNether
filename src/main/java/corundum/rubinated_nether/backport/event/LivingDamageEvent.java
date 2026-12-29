package corundum.rubinated_nether.backport.event;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;

public abstract class LivingDamageEvent extends LivingEvent {
    private final DamageSource source;
    private final float originalDamage;

    private LivingDamageEvent(LivingEntity entity, DamageSource source, float originalDamage) {
        super(entity);
        this.source = source;
        this.originalDamage = originalDamage;
    }

    public DamageSource getSource() {
        return this.source;
    }

    public float getOriginalDamage() {
        return this.originalDamage;
    }

    public static class Pre extends LivingDamageEvent {
        private float newDamage;

        public Pre() {
            this(null, null, 0.0F, 0.0F);
        }

        public Pre(LivingEntity entity, DamageSource source, float originalDamage, float newDamage) {
            super(entity, source, originalDamage);
            this.newDamage = newDamage;
        }

        public float getNewDamage() {
            return this.newDamage;
        }

        public void setNewDamage(float newDamage) {
            this.newDamage = newDamage;
        }
    }

    public static class Post extends LivingDamageEvent {
        private final float newDamage;

        public Post() {
            this(null, null, 0.0F, 0.0F);
        }

        public Post(LivingEntity entity, DamageSource source, float originalDamage, float newDamage) {
            super(entity, source, originalDamage);
            this.newDamage = newDamage;
        }

        public float getNewDamage() {
            return this.newDamage;
        }
    }
}
