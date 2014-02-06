package net.minecraft.entity.ai.goal;

import java.util.List;
import net.minecraft.entity.ChainedEntityFilter;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.TameableEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

public class FleeEntityGoal extends Goal {
    public final EntityFilter entityFilter = new FleeEntityGoal__08596603(this);
    private PathFinderMobEntity mob;
    private double speedWhenFar;
    private double speedWhenClose;
    private Entity target;
    private float range;
    private Path path;
    private PathNavigation navigation;
    private Class targetType;

    public FleeEntityGoal(PathFinderMobEntity var1, Class var2, float var3, double var4, double var6) {
        this.mob = var1;
        this.targetType = var2;
        this.range = var3;
        this.speedWhenFar = var4;
        this.speedWhenClose = var6;
        this.navigation = var1.getNavigation();
        this.setControls(1);
    }

    @Override
    public boolean canStart() {
        if (this.targetType == PlayerEntity.class) {
            if (this.mob instanceof TameableEntity && ((TameableEntity)this.mob).isTamed()) {
                return false;
            }

            this.target = this.mob.world.getNearestPlayer(this.mob, this.range);
            if (this.target == null) {
                return false;
            }
        } else {
            List var1 = this.mob
                .world
                .getEntitiesOfType(
                    this.targetType,
                    this.mob.getShape().grown(this.range, 3.0, this.range),
                    ChainedEntityFilter.and(EntityFilter.NOT_SPECTATOR, this.entityFilter)
                );
            if (var1.isEmpty()) {
                return false;
            }

            this.target = (Entity)var1.get(0);
        }

        Vec3d var2 = TargetFinder.getTargetAwayFromEntity(this.mob, 16, 7, new Vec3d(this.target.x, this.target.y, this.target.z));
        if (var2 == null) {
            return false;
        }

        if (this.target.squaredDistanceTo(var2.x, var2.y, var2.z) < this.target.squaredDistanceTo(this.mob)) {
            return false;
        }

        this.path = this.navigation.findPath(var2.x, var2.y, var2.z);
        return this.path == null ? false : this.path.isOnTarget(var2);
    }

    @Override
    public boolean shouldContinue() {
        return !this.navigation.isDone();
    }

    @Override
    public void start() {
        this.navigation.moveAlong(this.path, this.speedWhenFar);
    }

    @Override
    public void stop() {
        this.target = null;
    }

    @Override
    public void tick() {
        if (this.mob.squaredDistanceTo(this.target) < 49.0) {
            this.mob.getNavigation().setSpeed(this.speedWhenClose);
        } else {
            this.mob.getNavigation().setSpeed(this.speedWhenFar);
        }
    }
}

