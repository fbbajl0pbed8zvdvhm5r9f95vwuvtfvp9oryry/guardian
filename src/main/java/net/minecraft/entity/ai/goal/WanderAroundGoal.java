package net.minecraft.entity.ai.goal;

import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.mob.PathFinderMobEntity;
import net.minecraft.util.math.Vec3d;

public class WanderAroundGoal extends Goal {
    private PathFinderMobEntity entity;
    private double targetX;
    private double targetY;
    private double targetZ;
    private float speed;

    public WanderAroundGoal(PathFinderMobEntity var1, float var2) {
        this.entity = var1;
        this.speed = var2;
        this.setControls(1);
    }

    @Override
    public boolean canStart() {
        if (this.entity.getDespawnTimer() >= 100) {
            return false;
        }

        if (this.entity.getRandom().nextInt(120) != 0) {
            return false;
        }

        Vec3d var1 = TargetFinder.getTarget(this.entity, 10, 7);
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
        return !this.entity.getPathNavigation().isDone();
    }

    @Override
    public void start() {
        this.entity.getPathNavigation().moveTo(this.targetX, this.targetY, this.targetZ, this.speed);
    }
}

