package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.util.math.Vec3d;

public class WanderAroundGoal extends Goal {
    protected final PathFinderMobEntity entity;
    protected double targetX;
    protected double targetY;
    protected double targetZ;
    protected final double speed;
    protected int interval;
    protected boolean shouldUpdateGoal;

    public WanderAroundGoal(PathFinderMobEntity pathFinderMobEntity, double d) {
        this(pathFinderMobEntity, d, 120);
    }

    public WanderAroundGoal(PathFinderMobEntity pathFinderMobEntity, double d, int i) {
        this.entity = pathFinderMobEntity;
        this.speed = d;
        this.interval = i;
        this.setControls(EnumSet.of(Goal.C_6614172.f_0740888));
    }

    @Override
    public boolean canStart() {
        if (this.entity.hasPassengers()) {
            return false;
        }

        if (!this.shouldUpdateGoal) {
            if (this.entity.getDespawnTimer() >= 100) {
                return false;
            }

            if (this.entity.getRandom().nextInt(this.interval) != 0) {
                return false;
            }
        }

        Vec3d vec3d = this.getTarget();
        if (vec3d == null) {
            return false;
        }

        this.targetX = vec3d.x;
        this.targetY = vec3d.y;
        this.targetZ = vec3d.z;
        this.shouldUpdateGoal = false;
        return true;
    }

    @Nullable
    protected Vec3d getTarget() {
        return TargetFinder.getTarget(this.entity, 10, 7);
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

    public void setInterval(int i) {
        this.interval = i;
    }
}

