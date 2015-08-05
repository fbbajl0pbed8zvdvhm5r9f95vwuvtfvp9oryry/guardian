package net.minecraft.entity.living.mob.monster.boss.dragon;

import java.util.List;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class SittingFlamingPhase extends AbstractEnderDragonPhaseInstance {
    private int flamingTime;
    private int flameCount;

    public SittingFlamingPhase(EnderDragonEntity enderDragonEntity) {
        super(enderDragonEntity);
    }

    @Override
    public boolean isSitting() {
        return true;
    }

    @Override
    public void clientTick() {
        Vec3d vec3d = this.dragon.getRotationVectorFromPhase(1.0F).normalize();
        vec3d.rotateY((float) (-Math.PI / 4));

        for (int i = 0; i < 8; i++) {
            double d = MathHelper.nextDouble(this.dragon.getRandom(), this.dragon.m_40604603().minX, this.dragon.m_40604603().maxX);
            double e = MathHelper.nextDouble(this.dragon.getRandom(), this.dragon.m_40604603().minY, this.dragon.m_40604603().maxY);
            double f = MathHelper.nextDouble(this.dragon.getRandom(), this.dragon.m_40604603().minZ, this.dragon.m_40604603().maxZ);
            this.dragon
                .world
                .addParticle(
                    ParticleType.DRAGON_BREATH,
                    d,
                    e,
                    f,
                    -vec3d.x * 0.08F + this.dragon.velocityX,
                    -vec3d.y * 0.3F + this.dragon.velocityY,
                    -vec3d.z * 0.08F + this.dragon.velocityZ
                );
        }

        if (this.dragon.ticks % 2 == 0) {
            vec3d = this.dragon.getRotationVectorFromPhase(1.0F).normalize();
            vec3d.rotateY((float) (-Math.PI / 4));
            double g = this.dragon.head.x;
            double h = this.dragon.head.y + this.dragon.head.height / 2.0F;
            double j = this.dragon.head.z;

            for (int k = 0; k < 8; k++) {
                double l = g + this.dragon.getRandom().nextGaussian() / 2.0;
                double m = h + this.dragon.getRandom().nextGaussian() / 2.0;
                double n = j + this.dragon.getRandom().nextGaussian() / 2.0;

                for (int o = 0; o < 6; o++) {
                    this.dragon.world.addParticle(ParticleType.DRAGON_BREATH, l, m, n, -vec3d.x * 0.08F * o, -vec3d.y * 0.6F, -vec3d.z * 0.08F * o);
                }

                vec3d.rotateY((float) (Math.PI / 16));
            }
        }
    }

    @Override
    public void serverTick() {
        this.flamingTime++;
        if (this.flamingTime >= 60) {
            if (this.flameCount >= 4) {
                this.dragon.getPhaseManager().setPhase(EnderDragonPhase.TAKEOFF);
            } else {
                this.dragon.getPhaseManager().setPhase(EnderDragonPhase.SITTING_SCANNING);
            }
        } else if (this.flamingTime > 10) {
            List<LivingEntity> list = this.dragon.world.getEntitiesOfType(LivingEntity.class, this.dragon.m_40604603(), EntityFilter.NOT_SPECTATOR);
            if (!list.isEmpty()) {
                for (LivingEntity livingEntity : list) {
                    livingEntity.takeDamage(DamageSource.magic(this.dragon, this.dragon), 2.0F);
                }
            }
        }
    }

    @Override
    public void start() {
        this.flamingTime = 0;
        this.flameCount++;
    }

    @Override
    public EnderDragonPhase<SittingFlamingPhase> getPhase() {
        return EnderDragonPhase.SITTING_FLAMING;
    }

    public void getFlameCount() {
        this.flameCount = 0;
    }
}

