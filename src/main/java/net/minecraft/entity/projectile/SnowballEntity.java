package net.minecraft.entity.projectile;

import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.BlazeEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class SnowballEntity extends ThrownEntity {
    public SnowballEntity(World world) {
        super(world);
    }

    public SnowballEntity(World world, LivingEntity livingEntity) {
        super(world, livingEntity);
    }

    public SnowballEntity(World world, double d, double e, double f) {
        super(world, d, e, f);
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        ThrownEntity.registerSchema(dataFixerUpper, "Snowball");
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        if (hitResult.entity != null) {
            int i = 0;
            if (hitResult.entity instanceof BlazeEntity) {
                i = 3;
            }

            hitResult.entity.takeDamage(DamageSource.thrown(this, this.getThrower()), i);
        }

        for (int j = 0; j < 8; j++) {
            this.world.addParticle(ParticleType.SNOWBALL, this.x, this.y, this.z, 0.0, 0.0, 0.0);
        }

        if (!this.world.isClient) {
            this.remove();
        }
    }
}

