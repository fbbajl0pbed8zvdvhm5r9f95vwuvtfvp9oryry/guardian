package net.minecraft.entity.projectile;

import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.BlazeEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class SnowballEntity extends ThrownEntity {
    public SnowballEntity(World var1) {
        super(var1);
    }

    public SnowballEntity(World var1, LivingEntity var2) {
        super(var1, var2);
    }

    public SnowballEntity(World var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }

    @Override
    protected void onCollision(HitResult var1) {
        if (var1.entity != null) {
            byte var2 = 0;
            if (var1.entity instanceof BlazeEntity) {
                var2 = 3;
            }

            var1.entity.takeDamage(DamageSource.thrown(this, this.getThrower()), var2);
        }

        for (int var3 = 0; var3 < 8; var3++) {
            this.world.addParticle(ParticleType.SNOWBALL, this.x, this.y, this.z, 0.0, 0.0, 0.0);
        }

        if (!this.world.isClient) {
            this.remove();
        }
    }
}

