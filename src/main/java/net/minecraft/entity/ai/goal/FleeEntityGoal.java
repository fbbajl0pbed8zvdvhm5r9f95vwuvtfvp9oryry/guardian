package net.minecraft.entity.ai.goal;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import java.util.List;
import net.minecraft.class_4985;
import net.minecraft.entity.Entity;
import net.minecraft.entity.PathAwareEntity;
import net.minecraft.entity.ai.pathing.EntityNavigation;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.predicate.EntityPredicate;
import net.minecraft.util.RandomVectorGenerator;
import net.minecraft.util.math.Vec3d;

public class FleeEntityGoal extends Goal {
    public final Predicate inclusionSelector = new class_4985(this);
    protected PathAwareEntity mob;
    private double slowSpeed;
    private double fastSpeed;
    protected Entity targetEntity;
    private float fleeDistance;
    private Path fleePath;
    private EntityNavigation fleeingEntityNavigation;
    private Predicate extraInclusionSelector;

    public FleeEntityGoal(PathAwareEntity var1, Predicate var2, float var3, double var4, double var6) {
        this.mob = var1;
        this.extraInclusionSelector = var2;
        this.fleeDistance = var3;
        this.slowSpeed = var4;
        this.fastSpeed = var6;
        this.fleeingEntityNavigation = var1.getNavigation();
        this.setCategoryBits(1);
    }

    @Override
    public boolean canStart() {
        List var1 = this.mob
            .world
            .getEntitiesIn(
                this.mob,
                this.mob.getBoundingBox().expand(this.fleeDistance, 3.0, this.fleeDistance),
                Predicates.and(EntityPredicate.EXCEPT_SPECTATOR, this.inclusionSelector, this.extraInclusionSelector)
            );
        if (var1.isEmpty()) {
            return false;
        }

        this.targetEntity = (Entity)var1.get(0);
        Vec3d var2 = RandomVectorGenerator.method_2801(this.mob, 16, 7, new Vec3d(this.targetEntity.x, this.targetEntity.y, this.targetEntity.z));
        if (var2 == null) {
            return false;
        }

        if (this.targetEntity.squaredDistanceTo(var2.x, var2.y, var2.z) < this.targetEntity.squaredDistanceTo(this.mob)) {
            return false;
        }

        this.fleePath = this.fleeingEntityNavigation.findPathTo(var2.x, var2.y, var2.z);
        return this.fleePath == null ? false : this.fleePath.equalsEndPos(var2);
    }

    @Override
    public boolean shouldContinue() {
        return !this.fleeingEntityNavigation.isIdle();
    }

    @Override
    public void start() {
        this.fleeingEntityNavigation.startMovingAlong(this.fleePath, this.slowSpeed);
    }

    @Override
    public void stop() {
        this.targetEntity = null;
    }

    @Override
    public void tick() {
        if (this.mob.squaredDistanceTo(this.targetEntity) < 49.0) {
            this.mob.getNavigation().setSpeed(this.fastSpeed);
        } else {
            this.mob.getNavigation().setSpeed(this.slowSpeed);
        }
    }
}

