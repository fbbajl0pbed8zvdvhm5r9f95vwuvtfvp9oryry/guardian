package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.util.math.Vec3d;

public class PounceAtTargetGoal extends Goal {
    private final MobEntity mob;
    private LivingEntity targetEntity;
    private final float speed;

    public PounceAtTargetGoal(MobEntity mobEntity, float f) {
        this.mob = mobEntity;
        this.speed = f;
        this.setControls(EnumSet.of(Goal.C_6614172.f_8551593, Goal.C_6614172.f_0740888));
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
        Vec3d vec3d = this.mob.m_9899189();
        Vec3d vec3d2 = new Vec3d(this.targetEntity.x - this.mob.x, 0.0, this.targetEntity.z - this.mob.z);
        if (vec3d2.squaredDistanceToOrigin() > 1.0E-7) {
            vec3d2 = vec3d2.normalize().scale(0.4).add(vec3d.scale(0.2));
        }

        this.mob.m_3016726(vec3d2.x, this.speed, vec3d2.z);
    }
}

