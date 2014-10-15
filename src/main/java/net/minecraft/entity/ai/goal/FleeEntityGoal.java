package net.minecraft.entity.ai.goal;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.util.math.Vec3d;

public class FleeEntityGoal extends Goal {
    private final Predicate entityFilter = new FleeEntityGoal__08596603(this);
    protected PathFinderMobEntity mob;
    private double speedWhenFar;
    private double speedWhenClose;
    protected Entity target;
    private float range;
    private Path path;
    private PathNavigation navigation;
    private Class targetType;
    private Predicate targetFilter;

    public FleeEntityGoal(PathFinderMobEntity var1, Class var2, float var3, double var4, double var6) {
        this(var1, var2, Predicates.alwaysTrue(), var3, var4, var6);
    }

    public FleeEntityGoal(PathFinderMobEntity var1, Class var2, Predicate var3, float var4, double var5, double var7) {
        this.mob = var1;
        this.targetType = var2;
        this.targetFilter = var3;
        this.range = var4;
        this.speedWhenFar = var5;
        this.speedWhenClose = var7;
        this.navigation = var1.getNavigation();
        this.setControls(1);
    }

    @Override
    public boolean canStart() {
        List var1 = this.mob
            .world
            .getEntitiesOfType(
                this.targetType,
                this.mob.getShape().grown(this.range, 3.0, this.range),
                Predicates.and(EntityFilter.NOT_SPECTATOR, this.entityFilter, this.targetFilter)
            );
        if (var1.isEmpty()) {
            return false;
        }

        this.target = (Entity)var1.get(0);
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

