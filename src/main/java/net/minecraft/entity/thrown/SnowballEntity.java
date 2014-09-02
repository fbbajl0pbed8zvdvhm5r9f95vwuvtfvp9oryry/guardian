package net.minecraft.entity.thrown;

import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.BlazeEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.World;

public class SnowballEntity extends ThrowableEntity {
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
    protected void onCollision(BlockHitResult var1) {
        if (var1.entity != null) {
            byte var2 = 0;
            if (var1.entity instanceof BlazeEntity) {
                var2 = 3;
            }

            var1.entity.damage(DamageSource.thrownProjectile(this, this.getOwner()), var2);
        }

        for (int var3 = 0; var3 < 8; var3++) {
            this.world.addParticle(ParticleType.SNOWBALL, this.x, this.y, this.z, 0.0, 0.0, 0.0);
        }

        if (!this.world.isClient) {
            this.remove();
        }
    }
}

