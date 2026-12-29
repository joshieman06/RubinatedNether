package corundum.rubinated_nether.backport.entity;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

@FunctionalInterface
public interface ProjectileDeflection {
	ProjectileDeflection AIM_DEFLECT = (projectile, entity, random) -> {
		if (entity != null) {
			Vec3 vec3 = entity.getLookAngle();
			projectile.setDeltaMovement(vec3);
			projectile.hasImpulse = true;
		}
	};

	void deflect(Projectile projectile, @Nullable Entity entity, RandomSource random);
}
