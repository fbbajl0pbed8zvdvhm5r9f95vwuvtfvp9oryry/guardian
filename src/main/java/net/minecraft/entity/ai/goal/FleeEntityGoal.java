package net.minecraft.entity.ai.goal;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.util.math.Vec3d;

public class FleeEntityGoal<T extends Entity> extends Goal {
    private final Predicate<Entity> entityFilter = new Predicate<Entity>() {
        public boolean apply(@Nullable Entity entity) {
            return entity.isAlive() && FleeEntityGoal.this.mob.getMobVisibilityCache().canSee(entity) && !FleeEntityGoal.this.mob.isAlliedTo(entity);
        }
    };
    protected PathFinderMobEntity mob;
    private final double speedWhenFar;
    private final double speedWhenClose;
    protected T target;
    private final float range;
    private Path path;
    private final PathNavigation navigation;
    private final Class<T> targetType;
    private final Predicate<? super T> targetFilter;

    public FleeEntityGoal(PathFinderMobEntity pathFinderMobEntity, Class<T> class_, float f, double d, double e) {
        this(pathFinderMobEntity, class_, Predicates.alwaysTrue(), f, d, e);
    }

    public FleeEntityGoal(PathFinderMobEntity pathFinderMobEntity, Class<T> class_, Predicate<? super T> predicate, float f, double d, double e) {
        this.mob = pathFinderMobEntity;
        this.targetType = class_;
        this.targetFilter = predicate;
        this.range = f;
        this.speedWhenFar = d;
        this.speedWhenClose = e;
        this.navigation = pathFinderMobEntity.getNavigation();
        this.setControls(1);
    }

    @Override
    public boolean canStart() {
        List<T> list = this.mob
            .world
            .getEntitiesOfType(
                this.targetType,
                this.mob.getShape().grown(this.range, 3.0, this.range),
                Predicates.and(EntityFilter.NOT_SPECTATOR_NOT_CREATIVE, this.entityFilter, this.targetFilter)
            );
        if (list.isEmpty()) {
            return false;
        }

        this.target = list.get(0);
        Vec3d vec3d = TargetFinder.getTargetAwayFromEntity(this.mob, 16, 7, new Vec3d(this.target.x, this.target.y, this.target.z));
        if (vec3d == null) {
            return false;
        }

        if (this.target.squaredDistanceTo(vec3d.x, vec3d.y, vec3d.z) < this.target.squaredDistanceTo(this.mob)) {
            return false;
        }

        this.path = this.navigation.findPath(vec3d.x, vec3d.y, vec3d.z);
        return this.path != null;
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

