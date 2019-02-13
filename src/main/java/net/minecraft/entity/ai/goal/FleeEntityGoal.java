package net.minecraft.entity.ai.goal;

import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.util.math.Vec3d;

public class FleeEntityGoal<T extends Entity> extends Goal {
    protected final Predicate<Entity> entityFilter = new Predicate<Entity>() {
        public boolean test(@Nullable Entity entity) {
            return entity.isAlive() && FleeEntityGoal.this.mob.getMobVisibilityCache().canSee(entity) && !FleeEntityGoal.this.mob.isAlliedTo(entity);
        }
    };
    protected final PathFinderMobEntity mob;
    private final double speedWhenFar;
    private final double speedWhenClose;
    protected T target;
    protected final float range;
    protected Path path;
    protected final PathNavigation navigation;
    protected final Class<T> targetType;
    protected final Predicate<? super Entity> targetFilter;
    protected final Predicate<? super Entity> f_64177404;

    public FleeEntityGoal(PathFinderMobEntity pathFinderMobEntity, Class<T> class_, float f, double d, double e) {
        this(pathFinderMobEntity, class_, entity -> true, f, d, e, EntityFilter.NOT_SPECTATOR_NOT_CREATIVE);
    }

    public FleeEntityGoal(
        PathFinderMobEntity pathFinderMobEntity,
        Class<T> class_,
        Predicate<? super Entity> predicate,
        float f,
        double d,
        double e,
        Predicate<Entity> predicate2
    ) {
        this.mob = pathFinderMobEntity;
        this.targetType = class_;
        this.targetFilter = predicate;
        this.range = f;
        this.speedWhenFar = d;
        this.speedWhenClose = e;
        this.f_64177404 = predicate2;
        this.navigation = pathFinderMobEntity.getNavigation();
        this.setControls(1);
    }

    public FleeEntityGoal(PathFinderMobEntity pathFinderMobEntity, Class<T> class_, float f, double d, double e, Predicate<Entity> predicate) {
        this(pathFinderMobEntity, class_, entity -> true, f, d, e, predicate);
    }

    @Override
    public boolean canStart() {
        List<T> list = this.mob
            .world
            .getEntities(
                this.targetType,
                this.mob.getShape().grown(this.range, 3.0, this.range),
                entity -> this.f_64177404.test(entity) && this.entityFilter.test(entity) && this.targetFilter.test(entity)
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

