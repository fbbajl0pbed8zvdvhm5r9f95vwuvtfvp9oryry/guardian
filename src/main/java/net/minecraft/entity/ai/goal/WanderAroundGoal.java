package net.minecraft.entity.ai.goal;

import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.util.math.Vec3d;

public class WanderAroundGoal extends Goal {
    private PathFinderMobEntity entity;
    private double targetX;
    private double targetY;
    private double targetZ;
    private double speed;
    private int interval;
    private boolean shouldUpdateGoal;

    public WanderAroundGoal(PathFinderMobEntity var1, double var2) {
        this(var1, var2, 120);
    }

    public WanderAroundGoal(PathFinderMobEntity var1, double var2, int var4) {
        this.entity = var1;
        this.speed = var2;
        this.interval = var4;
        this.setControls(1);
    }

    @Override
    public boolean canStart() {
        if (!this.shouldUpdateGoal) {
            if (this.entity.getDespawnTimer() >= 100) {
                return false;
            }

            if (this.entity.getRandom().nextInt(this.interval) != 0) {
                return false;
            }
        }

        Vec3d var1 = TargetFinder.getTarget(this.entity, 10, 7);
        if (var1 == null) {
            return false;
        }

        this.targetX = var1.x;
        this.targetY = var1.y;
        this.targetZ = var1.z;
        this.shouldUpdateGoal = false;
        return true;
    }

    @Override
    public boolean shouldContinue() {
        return !this.entity.getNavigation().isDone();
    }

    @Override
    public void start() {
        this.entity.getNavigation().moveTo(this.targetX, this.targetY, this.targetZ, this.speed);
    }

    public void updateGoal() {
        this.shouldUpdateGoal = true;
    }

    public void setInterval(int var1) {
        this.interval = var1;
    }
}

