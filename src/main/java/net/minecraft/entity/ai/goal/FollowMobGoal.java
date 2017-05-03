package net.minecraft.entity.ai.goal;

import com.google.common.base.Predicate;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.entity.ai.control.LookControl;
import net.minecraft.entity.ai.pathing.AirPathNavigation;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.ai.pathing.PathBlockingType;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.living.mob.MobEntity;

public class FollowMobGoal extends Goal {
    private final MobEntity entity;
    private final Predicate<MobEntity> targetPredicate;
    private MobEntity target;
    private final double speed;
    private final PathNavigation navigation;
    private int updateTimer;
    private final float stopDistance;
    private float oldWaterWeight;
    private final float area;

    public FollowMobGoal(final MobEntity mobEntity, double d, float f, float g) {
        this.entity = mobEntity;
        this.targetPredicate = new Predicate<MobEntity>() {
            public boolean apply(@Nullable MobEntity mobEntityx) {
                return mobEntity != null && mobEntity.getClass() != mobEntity.getClass();
            }
        };
        this.speed = d;
        this.navigation = mobEntity.getNavigation();
        this.stopDistance = f;
        this.area = g;
        this.setControls(3);
        if (!(mobEntity.getNavigation() instanceof GroundPathNavigation) && !(mobEntity.getNavigation() instanceof AirPathNavigation)) {
            throw new IllegalArgumentException("Unsupported mob type for FollowMobGoal");
        }
    }

    @Override
    public boolean canStart() {
        List<MobEntity> list = this.entity.world.getEntitiesOfType(MobEntity.class, this.entity.getShape().expand(this.area), this.targetPredicate);
        if (!list.isEmpty()) {
            Iterator var2 = list.iterator();
            if (var2.hasNext()) {
                MobEntity mobEntity = (MobEntity)var2.next();
                this.target = mobEntity;
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean shouldContinue() {
        return this.target != null && !this.navigation.isDone() && this.entity.squaredDistanceTo(this.target) > this.stopDistance * this.stopDistance;
    }

    @Override
    public void start() {
        this.updateTimer = 0;
        this.oldWaterWeight = this.entity.getPathfindingPenalty(PathBlockingType.WATER);
        this.entity.setPathfindingPenalty(PathBlockingType.WATER, 0.0F);
    }

    @Override
    public void stop() {
        this.target = null;
        this.navigation.stop();
        this.entity.setPathfindingPenalty(PathBlockingType.WATER, this.oldWaterWeight);
    }

    @Override
    public void tick() {
        if (this.target != null && !this.entity.isLeashed()) {
            this.entity.getLookControl().setLookatValues(this.target, 10.0F, this.entity.getLookPitchSpeed());
            if (--this.updateTimer <= 0) {
                this.updateTimer = 10;
                double d = this.entity.x - this.target.x;
                double e = this.entity.y - this.target.y;
                double f = this.entity.z - this.target.z;
                double g = d * d + e * e + f * f;
                if (!(g <= this.stopDistance * this.stopDistance)) {
                    this.navigation.moveTo(this.target, this.speed);
                } else {
                    this.navigation.stop();
                    LookControl lookControl = this.target.getLookControl();
                    if (g <= this.stopDistance
                        || lookControl.getLookX() == this.entity.x && lookControl.getLookY() == this.entity.y && lookControl.getLookZ() == this.entity.z) {
                        double h = this.target.x - this.entity.x;
                        double i = this.target.z - this.entity.z;
                        this.navigation.moveTo(this.entity.x - h, this.entity.y, this.entity.z - i, this.speed);
                    }
                }
            }
        }
    }
}

