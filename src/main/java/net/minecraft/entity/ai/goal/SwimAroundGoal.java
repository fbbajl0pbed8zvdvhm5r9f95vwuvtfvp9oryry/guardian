package net.minecraft.entity.ai.goal;

import javax.annotation.Nullable;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class SwimAroundGoal extends WanderAroundGoal {
    public SwimAroundGoal(PathFinderMobEntity pathFinderMobEntity, double d, int i) {
        super(pathFinderMobEntity, d, i);
    }

    @Nullable
    @Override
    protected Vec3d getTarget() {
        Vec3d vec3d = TargetFinder.getTarget(this.entity, 10, 7);
        int i = 0;

        while (
            vec3d != null
                && !this.entity.world.getBlockState(new BlockPos(vec3d)).canWalkThrough(this.entity.world, new BlockPos(vec3d), EntityNavigationType.WATER)
                && i++ < 10
        ) {
            vec3d = TargetFinder.getTarget(this.entity, 10, 7);
        }

        return vec3d;
    }
}

