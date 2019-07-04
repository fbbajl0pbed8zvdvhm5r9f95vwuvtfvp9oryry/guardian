package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import java.util.function.Predicate;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.unmapped.C_33411697;
import net.minecraft.util.math.Vec3d;

public class FleeEntityGoal<T extends LivingEntity> extends Goal {
    protected final PathFinderMobEntity mob;
    private final double speedWhenFar;
    private final double speedWhenClose;
    protected T target;
    protected final float range;
    protected Path path;
    protected final PathNavigation navigation;
    protected final Class<T> targetType;
    protected final Predicate<LivingEntity> targetFilter;
    protected final Predicate<LivingEntity> f_64177404;
    private final C_33411697 f_20262232;

    public FleeEntityGoal(PathFinderMobEntity pathFinderMobEntity, Class<T> class_, float f, double d, double e) {
        this(pathFinderMobEntity, class_, livingEntity -> true, f, d, e, EntityFilter.NOT_SPECTATOR_NOT_CREATIVE::test);
    }

    public FleeEntityGoal(
        PathFinderMobEntity pathFinderMobEntity,
        Class<T> class_,
        Predicate<LivingEntity> predicate,
        float f,
        double d,
        double e,
        Predicate<LivingEntity> predicate2
    ) {
        this.mob = pathFinderMobEntity;
        this.targetType = class_;
        this.targetFilter = predicate;
        this.range = f;
        this.speedWhenFar = d;
        this.speedWhenClose = e;
        this.f_64177404 = predicate2;
        this.navigation = pathFinderMobEntity.getNavigation();
        this.setControls(EnumSet.of(Goal.C_33472295.MOVE));
        this.f_20262232 = new C_33411697().m_19840068(f).m_83486930(predicate2.and(predicate));
    }

    public FleeEntityGoal(PathFinderMobEntity pathFinderMobEntity, Class<T> class_, float f, double d, double e, Predicate<LivingEntity> predicate) {
        this(pathFinderMobEntity, class_, livingEntity -> true, f, d, e, predicate);
    }

    @Override
    public boolean canStart() {
        this.target = this.mob
            .world
            .m_51778944(this.targetType, this.f_20262232, this.mob, this.mob.x, this.mob.y, this.mob.z, this.mob.getShape().grown(this.range, 3.0, this.range));
        if (this.target == null) {
            return false;
        }

        Vec3d vec3d = TargetFinder.getTargetAwayFromEntity(this.mob, 16, 7, new Vec3d(this.target.x, this.target.y, this.target.z));
        if (vec3d == null) {
            return false;
        }

        if (this.target.squaredDistanceTo(vec3d.x, vec3d.y, vec3d.z) < this.target.squaredDistanceTo(this.mob)) {
            return false;
        }

        this.path = this.navigation.findPath(vec3d.x, vec3d.y, vec3d.z, 0);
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

