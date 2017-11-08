package net.minecraft.entity.projectile;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.BlazeEntity;
import net.minecraft.entity.particle.ParticleTypes;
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

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 3) {
            for (int i = 0; i < 8; i++) {
                this.world.addParticle(ParticleTypes.ITEM_SNOWBALL, this.x, this.y, this.z, 0.0, 0.0, 0.0);
            }
        }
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

        if (!this.world.isClient) {
            this.world.doEntityEvent(this, (byte)3);
            this.remove();
        }
    }
}

