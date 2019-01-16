package net.minecraft.entity.living.mob.monster.boss.dragon;

import net.minecraft.entity.AreaEffectCloudEntity;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class SittingFlamingPhase extends SittingPhase {
    private int flamingTime;
    private int flameCount;
    private AreaEffectCloudEntity flame;

    public SittingFlamingPhase(EnderDragonEntity enderDragonEntity) {
        super(enderDragonEntity);
    }

    @Override
    public void clientTick() {
        this.flamingTime++;
        if (this.flamingTime % 2 == 0 && this.flamingTime < 10) {
            Vec3d vec3d = this.dragon.getRotationVectorFromPhase(1.0F).normalize();
            vec3d.rotateY((float) (-Math.PI / 4));
            double d = this.dragon.head.x;
            double e = this.dragon.head.y + this.dragon.head.m_94915055() / 2.0F;
            double f = this.dragon.head.z;

            for (int i = 0; i < 8; i++) {
                double g = d + this.dragon.getRandom().nextGaussian() / 2.0;
                double h = e + this.dragon.getRandom().nextGaussian() / 2.0;
                double j = f + this.dragon.getRandom().nextGaussian() / 2.0;

                for (int k = 0; k < 6; k++) {
                    this.dragon.world.addParticle(ParticleTypes.DRAGON_BREATH, g, h, j, -vec3d.x * 0.08F * k, -vec3d.y * 0.6F, -vec3d.z * 0.08F * k);
                }

                vec3d.rotateY((float) (Math.PI / 16));
            }
        }
    }

    @Override
    public void serverTick() {
        this.flamingTime++;
        if (this.flamingTime >= 200) {
            if (this.flameCount >= 4) {
                this.dragon.getPhaseManager().setPhase(EnderDragonPhase.TAKEOFF);
            } else {
                this.dragon.getPhaseManager().setPhase(EnderDragonPhase.SITTING_SCANNING);
            }
        } else if (this.flamingTime == 10) {
            Vec3d vec3d = new Vec3d(this.dragon.head.x - this.dragon.x, 0.0, this.dragon.head.z - this.dragon.z).normalize();
            float f = 5.0F;
            double d = this.dragon.head.x + vec3d.x * 5.0 / 2.0;
            double e = this.dragon.head.z + vec3d.z * 5.0 / 2.0;
            double g = this.dragon.head.y + this.dragon.head.m_94915055() / 2.0F;
            BlockPos.Mutable mutable = new BlockPos.Mutable(MathHelper.floor(d), MathHelper.floor(g), MathHelper.floor(e));

            while (this.dragon.world.isAir(mutable)) {
                mutable.set(MathHelper.floor(d), MathHelper.floor(--g), MathHelper.floor(e));
            }

            g = MathHelper.floor(g) + 1;
            this.flame = new AreaEffectCloudEntity(this.dragon.world, d, g, e);
            this.flame.setOwner(this.dragon);
            this.flame.setRadius(5.0F);
            this.flame.setDuration(200);
            this.flame.setParticleType(ParticleTypes.DRAGON_BREATH);
            this.flame.addEffect(new StatusEffectInstance(StatusEffects.INSTANT_DAMAGE));
            this.dragon.world.addEntity(this.flame);
        }
    }

    @Override
    public void start() {
        this.flamingTime = 0;
        this.flameCount++;
    }

    @Override
    public void end() {
        if (this.flame != null) {
            this.flame.remove();
            this.flame = null;
        }
    }

    @Override
    public EnderDragonPhase<SittingFlamingPhase> getPhase() {
        return EnderDragonPhase.SITTING_FLAMING;
    }

    public void getFlameCount() {
        this.flameCount = 0;
    }
}

