package net.minecraft.entity.ai.goal;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.PathAwareEntity;
import net.minecraft.util.RandomVectorGenerator;
import net.minecraft.util.math.Vec3d;

public class GoToEntityTargetGoal extends Goal {
    private PathAwareEntity mob;
    private LivingEntity target;
    private double x;
    private double y;
    private double z;
    private double speed;
    private float maxDistance;

    public GoToEntityTargetGoal(PathAwareEntity var1, double var2, float var4) {
        this.mob = var1;
        this.speed = var2;
        this.maxDistance = var4;
        this.setCategoryBits(1);
    }

    @Override
    public boolean canStart() {
        this.target = this.mob.getTarget();
        if (this.target == null) {
            return false;
        }

        if (this.target.squaredDistanceTo(this.mob) > this.maxDistance * this.maxDistance) {
            return false;
        }

        Vec3d var1 = RandomVectorGenerator.method_2800(this.mob, 16, 7, this.mob.world.method_22399().method_22408(this.target.x, this.target.y, this.target.z));
        if (var1 == null) {
            return false;
        }

        this.x = var1.x;
        this.y = var1.y;
        this.z = var1.z;
        return true;
    }

    @Override
    public boolean shouldContinue() {
        return !this.mob.getNavigation().isIdle() && this.target.isAlive() && this.target.squaredDistanceTo(this.mob) < this.maxDistance * this.maxDistance;
    }

    @Override
    public void stop() {
        this.target = null;
    }

    @Override
    public void start() {
        this.mob.getNavigation().startMovingTo(this.x, this.y, this.z, this.speed);
    }
}

