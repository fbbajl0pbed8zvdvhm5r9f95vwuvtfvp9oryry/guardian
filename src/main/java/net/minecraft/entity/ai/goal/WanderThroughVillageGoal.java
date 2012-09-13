package net.minecraft.entity.ai.goal;

import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.mob.PathFinderMobEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;

public class WanderThroughVillageGoal extends Goal {
    private PathFinderMobEntity entity;
    private double targetX;
    private double targetY;
    private double targetZ;
    private float speed;

    public WanderThroughVillageGoal(PathFinderMobEntity var1, float var2) {
        this.entity = var1;
        this.speed = var2;
        this.setControls(1);
    }

    @Override
    public boolean canStart() {
        if (this.entity.canReachHouse()) {
            return false;
        }

        Vec3i var1 = this.entity.getHousePosition();
        Vec3d var2 = TargetFinder.getTargetAwayFromPosition(this.entity, 16, 7, this.entity.world.getVec3dPool().create(var1.x, var1.y, var1.z));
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
        return !this.entity.getPathNavigation().isDone();
    }

    @Override
    public void start() {
        this.entity.getPathNavigation().moveTo(this.targetX, this.targetY, this.targetZ, this.speed);
    }
}

