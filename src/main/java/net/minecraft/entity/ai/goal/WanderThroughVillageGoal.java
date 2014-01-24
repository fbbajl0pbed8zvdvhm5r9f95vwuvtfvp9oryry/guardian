package net.minecraft.entity.ai.goal;

import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class WanderThroughVillageGoal extends Goal {
    private PathFinderMobEntity entity;
    private double targetX;
    private double targetY;
    private double targetZ;
    private double speed;

    public WanderThroughVillageGoal(PathFinderMobEntity var1, double var2) {
        this.entity = var1;
        this.speed = var2;
        this.setControls(1);
    }

    @Override
    public boolean canStart() {
        if (this.entity.isInVillage()) {
            return false;
        }

        BlockPos var1 = this.entity.getPos();
        Vec3d var2 = TargetFinder.getTargetAwayFromPosition(this.entity, 16, 7, new Vec3d(var1.getX(), var1.getY(), var1.getZ()));
        if (var2 == null) {
            return false;
        }

        this.targetX = var2.x;
        this.targetY = var2.y;
        this.targetZ = var2.z;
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
}

