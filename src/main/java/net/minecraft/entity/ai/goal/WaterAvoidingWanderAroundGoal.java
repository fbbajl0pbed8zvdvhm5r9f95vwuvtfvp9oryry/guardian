package net.minecraft.entity.ai.goal;

import javax.annotation.Nullable;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.util.math.Vec3d;

public class WaterAvoidingWanderAroundGoal extends WanderAroundGoal {
    protected final float probability;

    public WaterAvoidingWanderAroundGoal(PathFinderMobEntity pathFinderMobEntity, double d) {
        this(pathFinderMobEntity, d, 0.001F);
    }

    public WaterAvoidingWanderAroundGoal(PathFinderMobEntity pathFinderMobEntity, double d, float f) {
        super(pathFinderMobEntity, d);
        this.probability = f;
    }

    @Nullable
    @Override
    protected Vec3d getTarget() {
        if (this.entity.isInWaterOrInBubbleColumn()) {
            Vec3d vec3d = TargetFinder.getTargetOnLand(this.entity, 15, 7);
            return vec3d == null ? super.getTarget() : vec3d;
        } else {
            return this.entity.getRandom().nextFloat() >= this.probability ? TargetFinder.getTargetOnLand(this.entity, 10, 7) : super.getTarget();
        }
    }
}

