package net.minecraft.entity.projectile;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.AreaEffectCloudEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class DragonFireballEntity extends ProjectileEntity {
    public DragonFireballEntity(World world) {
        super(EntityType.DRAGON_FIREBALL, world, 1.0F, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    public DragonFireballEntity(World world, double d, double e, double f, double g, double h, double i) {
        super(EntityType.DRAGON_FIREBALL, d, e, f, g, h, i, world, 1.0F, 1.0F);
    }

    public DragonFireballEntity(World world, LivingEntity livingEntity, double d, double e, double f) {
        super(EntityType.DRAGON_FIREBALL, livingEntity, d, e, f, world, 1.0F, 1.0F);
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        ProjectileEntity.registerSchema(dataFixerUpper, "DragonFireball");
    }

    @Override
    protected void onHit(HitResult hitResult) {
        if (hitResult.entity == null || !hitResult.entity.is(this.shooter)) {
            if (!this.world.isClient) {
                List<LivingEntity> list = this.world.getEntitiesOfType(LivingEntity.class, this.getShape().grown(4.0, 2.0, 4.0));
                AreaEffectCloudEntity areaEffectCloudEntity = new AreaEffectCloudEntity(this.world, this.x, this.y, this.z);
                areaEffectCloudEntity.setOwner(this.shooter);
                areaEffectCloudEntity.setParticleType(ParticleTypes.DRAGON_BREATH);
                areaEffectCloudEntity.setRadius(3.0F);
                areaEffectCloudEntity.setDuration(600);
                areaEffectCloudEntity.setRadiusPerTick((7.0F - areaEffectCloudEntity.getRadius()) / areaEffectCloudEntity.getDuration());
                areaEffectCloudEntity.addEffect(new StatusEffectInstance(StatusEffects.INSTANT_DAMAGE, 1, 1));
                if (!list.isEmpty()) {
                    for (LivingEntity livingEntity : list) {
                        double d = this.squaredDistanceTo(livingEntity);
                        if (d < 16.0) {
                            areaEffectCloudEntity.setPosition(livingEntity.x, livingEntity.y, livingEntity.z);
                            break;
                        }
                    }
                }

                this.world.doEvent(2006, new BlockPos(this.x, this.y, this.z), 0);
                this.world.addEntity(areaEffectCloudEntity);
                this.remove();
            }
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
    protected ParticleOptions getParticleType() {
        return ParticleTypes.DRAGON_BREATH;
    }

    @Override
    protected boolean isBurning() {
        return false;
    }
}

