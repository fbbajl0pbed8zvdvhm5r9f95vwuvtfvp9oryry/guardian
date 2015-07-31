package net.minecraft.entity.projectile;

import java.util.List;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class DragonFireballEntity extends ProjectileEntity {
    public static float f_40112285 = 4.0F;

    public DragonFireballEntity(World world) {
        super(world);
        this.setSize(0.3125F, 0.3125F);
    }

    public DragonFireballEntity(World world, double d, double e, double f, double g, double h, double i) {
        super(world, d, e, f, g, h, i);
        this.setSize(0.3125F, 0.3125F);
    }

    public DragonFireballEntity(World world, LivingEntity livingEntity, double d, double e, double f) {
        super(world, livingEntity, d, e, f);
        this.setSize(0.3125F, 0.3125F);
    }

    @Override
    protected void onHit(HitResult hitResult) {
        if (!this.world.isClient) {
            List<LivingEntity> list = this.world.getEntitiesOfType(LivingEntity.class, this.getShape().grown(f_40112285, f_40112285 / 2.0F, f_40112285));
            if (!list.isEmpty()) {
                for (LivingEntity livingEntity : list) {
                    double d = this.squaredDistanceTo(livingEntity);
                    if (d < f_40112285 * f_40112285) {
                        float f = 1.0F - MathHelper.sqrt(d) / f_40112285;
                        if (livingEntity == hitResult.entity) {
                            f = 1.0F;
                        }

                        livingEntity.takeDamage(DamageSource.DRAGON_BREATH, f * 8.0F);
                    }
                }
            }

            this.world.doEvent(2006, new BlockPos(this.x, this.y, this.z), 0);
            this.remove();
        }
    }

    @Override
    public boolean hasCollision() {
        return false;
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        return false;
    }

    @Override
    protected ParticleType getParticleType() {
        return ParticleType.DRAGON_BREATH;
    }

    @Override
    protected boolean isBurning() {
        return false;
    }
}

