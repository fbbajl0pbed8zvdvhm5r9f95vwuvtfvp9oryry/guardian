package net.minecraft.entity.ai.goal;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.util.math.MathHelper;

public class PounceAtTargetGoal extends Goal {
    private final MobEntity mob;
    private LivingEntity targetEntity;
    private final float speed;

    public PounceAtTargetGoal(MobEntity mobEntity, float f) {
        this.mob = mobEntity;
        this.speed = f;
        this.setControls(5);
    }

    @Override
    public boolean canStart() {
        if (this.mob.hasPassengers()) {
            return false;
        } else {
            this.targetEntity = this.mob.getAttackTarget();
            if (this.targetEntity == null) {
                return false;
            } else {
                double d = this.mob.squaredDistanceTo(this.targetEntity);
                if (d < 4.0 || d > 16.0) {
                    return false;
                } else {
                    return !this.mob.onGround ? false : this.mob.getRandom().nextInt(5) == 0;
                }
            }
        }
    }

    @Override
    public boolean shouldContinue() {
        return !this.mob.onGround;
    }

    @Override
    public void start() {
        double d = this.targetEntity.x - this.mob.x;
        double e = this.targetEntity.z - this.mob.z;
        float f = MathHelper.sqrt(d * d + e * e);
        if (f >= 1.0E-4) {
            this.mob.velocityX = this.mob.velocityX + (d / f * 0.5 * 0.8F + this.mob.velocityX * 0.2F);
            this.mob.velocityZ = this.mob.velocityZ + (e / f * 0.5 * 0.8F + this.mob.velocityZ * 0.2F);
        }

        this.mob.velocityY = this.speed;
    }
}

