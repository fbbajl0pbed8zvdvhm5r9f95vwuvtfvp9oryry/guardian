package net.minecraft.entity.ai.goal;

import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.util.math.Vec3d;

public class GoToEntityTargetGoal extends Goal {
    private PathFinderMobEntity entity;
    private LivingEntity targetEntity;
    private double targetX;
    private double targetY;
    private double targetZ;
    private double speed;
    private float maxDistance;

    public GoToEntityTargetGoal(PathFinderMobEntity var1, double var2, float var4) {
        this.entity = var1;
        this.speed = var2;
        this.maxDistance = var4;
        this.setControls(1);
    }

    @Override
    public boolean canStart() {
        this.targetEntity = this.entity.getAttackTarget();
        if (this.targetEntity == null) {
            return false;
        }

        if (this.targetEntity.squaredDistanceTo(this.entity) > this.maxDistance * this.maxDistance) {
            return false;
        }

        Vec3d var1 = TargetFinder.getTargetAwayFromPosition(
            this.entity, 16, 7, this.entity.world.getVec3dPool().create(this.targetEntity.x, this.targetEntity.y, this.targetEntity.z)
        );
        if (var1 == null) {
            return false;
        }

        this.targetX = var1.x;
        this.targetY = var1.y;
        this.targetZ = var1.z;
        return true;
    }

    @Override
    public boolean shouldContinue() {
        return !this.entity.getNavigation().isDone()
            && this.targetEntity.isAlive()
            && this.targetEntity.squaredDistanceTo(this.entity) < this.maxDistance * this.maxDistance;
    }

    @Override
    public void stop() {
        this.targetEntity = null;
    }

    @Override
    public void start() {
        this.entity.getNavigation().moveTo(this.targetX, this.targetY, this.targetZ, this.speed);
    }
}

