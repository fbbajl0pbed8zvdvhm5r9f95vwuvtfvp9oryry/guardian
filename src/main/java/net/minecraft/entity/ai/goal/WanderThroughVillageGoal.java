package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class WanderThroughVillageGoal extends Goal {
    private final PathFinderMobEntity entity;
    private double targetX;
    private double targetY;
    private double targetZ;
    private final double speed;

    public WanderThroughVillageGoal(PathFinderMobEntity pathFinderMobEntity, double d) {
        this.entity = pathFinderMobEntity;
        this.speed = d;
        this.setControls(EnumSet.of(Goal.C_6614172.f_0740888));
    }

    @Override
    public boolean canStart() {
        if (this.entity.m_1659451()) {
            return false;
        }

        BlockPos blockPos = this.entity.m_2438436();
        Vec3d vec3d = TargetFinder.getTargetAwayFromPosition(this.entity, 16, 7, new Vec3d(blockPos.getX(), blockPos.getY(), blockPos.getZ()));
        if (vec3d == null) {
            return false;
        }

        this.targetX = vec3d.x;
        this.targetY = vec3d.y;
        this.targetZ = vec3d.z;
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

