package net.minecraft.world.entity.ai.behavior;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.phys.Vec3;

public class RandomSwim extends RandomStroll {
    public static final int[][] XY_DISTANCE_TIERS = new int[][]{{1, 1}, {3, 3}, {5, 5}, {6, 5}, {7, 7}, {10, 7}};

    public RandomSwim(float f) {
        super(f);
    }

    protected boolean checkExtraStartConditions(ServerLevel serverLevel, PathfinderMob pathfinderMob) {
        return pathfinderMob.isInWaterOrBubble();
    }

    @Nullable
    protected Vec3 getTargetPos(PathfinderMob pathfinderMob) {
        Vec3 vec3 = null;
        Vec3 vec32 = null;
        int[][] var4 = XY_DISTANCE_TIERS;
        int var5 = var4.length;

        for(int var6 = 0; var6 < var5; ++var6) {
            int[] is = var4[var6];
            if (vec3 == null) {
                vec32 = BehaviorUtils.getRandomSwimmablePos(pathfinderMob, is[0], is[1]);
            } else {
                vec32 = pathfinderMob.position().add(pathfinderMob.position().vectorTo(vec3).normalize().multiply((double)is[0], (double)is[1], (double)is[0]));
            }

            if (vec32 == null || pathfinderMob.level.getFluidState(new BlockPos(vec32)).isEmpty()) {
                return vec3;
            }

            vec3 = vec32;
        }

        return vec32;
    }
}

