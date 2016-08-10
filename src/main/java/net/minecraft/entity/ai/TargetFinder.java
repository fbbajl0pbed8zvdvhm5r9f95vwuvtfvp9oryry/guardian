package net.minecraft.entity.ai;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.material.Material;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class TargetFinder {
    private static Vec3d startOffset = Vec3d.ZERO;

    @Nullable
    public static Vec3d getTarget(PathFinderMobEntity pathFinderMobEntity, int i, int j) {
        return getTarget(pathFinderMobEntity, i, j, null);
    }

    @Nullable
    public static Vec3d getTargetOnLand(PathFinderMobEntity pathFinderMobEntity, int i, int j) {
        return getTarget(pathFinderMobEntity, i, j, null, false);
    }

    @Nullable
    public static Vec3d getTargetAwayFromPosition(PathFinderMobEntity pathFinderMobEntity, int i, int j, Vec3d vec3d) {
        startOffset = vec3d.subtract(pathFinderMobEntity.x, pathFinderMobEntity.y, pathFinderMobEntity.z);
        return getTarget(pathFinderMobEntity, i, j, startOffset);
    }

    @Nullable
    public static Vec3d getTargetAwayFromEntity(PathFinderMobEntity pathFinderMobEntity, int i, int j, Vec3d vec3d) {
        startOffset = new Vec3d(pathFinderMobEntity.x, pathFinderMobEntity.y, pathFinderMobEntity.z).subtract(vec3d);
        return getTarget(pathFinderMobEntity, i, j, startOffset);
    }

    @Nullable
    private static Vec3d getTarget(PathFinderMobEntity pathFinderMobEntity, int i, int j, @Nullable Vec3d vec3d) {
        return getTarget(pathFinderMobEntity, i, j, vec3d, true);
    }

    @Nullable
    private static Vec3d getTarget(PathFinderMobEntity pathFinderMobEntity, int i, int j, @Nullable Vec3d vec3d, boolean bl) {
        PathNavigation pathNavigation = pathFinderMobEntity.getNavigation();
        Random random = pathFinderMobEntity.getRandom();
        boolean bl2;
        if (pathFinderMobEntity.inVillage()) {
            double d = pathFinderMobEntity.getPos()
                    .squaredDistanceTo(
                        MathHelper.floor(pathFinderMobEntity.x), MathHelper.floor(pathFinderMobEntity.y), MathHelper.floor(pathFinderMobEntity.z)
                    )
                + 4.0;
            double e = pathFinderMobEntity.getVillageRadius() + i;
            bl2 = d < e * e;
        } else {
            bl2 = false;
        }

        boolean bl4 = false;
        float f = -99999.0F;
        int k = 0;
        int l = 0;
        int m = 0;

        for (int n = 0; n < 10; n++) {
            int o = random.nextInt(2 * i + 1) - i;
            int p = random.nextInt(2 * j + 1) - j;
            int q = random.nextInt(2 * i + 1) - i;
            if (vec3d == null || !(o * vec3d.x + q * vec3d.z < 0.0)) {
                if (pathFinderMobEntity.inVillage() && i > 1) {
                    BlockPos blockPos = pathFinderMobEntity.getPos();
                    if (pathFinderMobEntity.x > blockPos.getX()) {
                        o -= random.nextInt(i / 2);
                    } else {
                        o += random.nextInt(i / 2);
                    }

                    if (pathFinderMobEntity.z > blockPos.getZ()) {
                        q -= random.nextInt(i / 2);
                    } else {
                        q += random.nextInt(i / 2);
                    }
                }

                BlockPos blockPos2 = new BlockPos(o + pathFinderMobEntity.x, p + pathFinderMobEntity.y, q + pathFinderMobEntity.z);
                if ((!bl2 || pathFinderMobEntity.isValidGoalTarget(blockPos2)) && pathNavigation.isStableDestination(blockPos2)) {
                    if (!bl) {
                        blockPos2 = moveAboveSolid(blockPos2, pathFinderMobEntity);
                        if (isWater(blockPos2, pathFinderMobEntity)) {
                            continue;
                        }
                    }

                    float g = pathFinderMobEntity.getPathfindingFavor(blockPos2);
                    if (g > f) {
                        f = g;
                        k = o;
                        l = p;
                        m = q;
                        bl4 = true;
                    }
                }
            }
        }

        return bl4 ? new Vec3d(k + pathFinderMobEntity.x, l + pathFinderMobEntity.y, m + pathFinderMobEntity.z) : null;
    }

    private static BlockPos moveAboveSolid(BlockPos blockPos, PathFinderMobEntity pathFinderMobEntity) {
        if (!pathFinderMobEntity.world.getBlockState(blockPos).getMaterial().isSolid()) {
            return blockPos;
        }

        BlockPos blockPos2 = blockPos.up();

        while (blockPos2.getY() < pathFinderMobEntity.world.getHeight() && pathFinderMobEntity.world.getBlockState(blockPos2).getMaterial().isSolid()) {
            blockPos2 = blockPos2.up();
        }

        return blockPos2;
    }

    private static boolean isWater(BlockPos blockPos, PathFinderMobEntity pathFinderMobEntity) {
        return pathFinderMobEntity.world.getBlockState(blockPos).getMaterial() == Material.WATER;
    }
}

