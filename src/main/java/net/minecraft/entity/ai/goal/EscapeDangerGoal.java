package net.minecraft.entity.ai.goal;

import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.util.math.Vec3d;

public class EscapeDangerGoal extends Goal {
    private PathFinderMobEntity entity;
    protected double speed;
    private double targetX;
    private double targetY;
    private double targetZ;

    public EscapeDangerGoal(PathFinderMobEntity var1, double var2) {
        this.entity = var1;
        this.speed = var2;
        this.setControls(1);
    }

    @Override
    public boolean canStart() {
        if (this.entity.getAttacker() == null && !this.entity.isOnFire()) {
            return false;
        }

        Vec3d var1 = TargetFinder.getTarget(this.entity, 5, 4);
        if (var1 == null) {
            return false;
        }

        this.targetX = var1.x;
        this.targetY = var1.y;
        this.targetZ = var1.z;
        return true;
    }

    @Override
    public void start() {
        this.entity.getNavigation().moveTo(this.targetX, this.targetY, this.targetZ, this.speed);
    }

    @Override
    public boolean shouldContinue() {
        return !this.entity.getNavigation().isDone();
    }
}

