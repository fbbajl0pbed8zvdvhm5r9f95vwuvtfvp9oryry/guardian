package net.minecraft.entity.ai;

import java.util.Random;
import java.util.function.ToDoubleFunction;
import javax.annotation.Nullable;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class TargetFinder {
    @Nullable
    public static Vec3d getTarget(PathFinderMobEntity pathFinderMobEntity, int i, int j) {
        return getTarget(pathFinderMobEntity, i, j, null);
    }

    @Nullable
    public static Vec3d getTargetOnLand(PathFinderMobEntity pathFinderMobEntity, int i, int j) {
        return m_98601697(pathFinderMobEntity, i, j, pathFinderMobEntity::m_52479375);
    }

    @Nullable
    public static Vec3d m_98601697(PathFinderMobEntity pathFinderMobEntity, int i, int j, ToDoubleFunction<BlockPos> toDoubleFunction) {
        return getTarget(pathFinderMobEntity, i, j, null, false, 0.0, toDoubleFunction);
    }

    @Nullable
    public static Vec3d getTargetAwayFromPosition(PathFinderMobEntity pathFinderMobEntity, int i, int j, Vec3d vec3d) {
        Vec3d vec3d2 = vec3d.subtract(pathFinderMobEntity.x, pathFinderMobEntity.y, pathFinderMobEntity.z);
        return getTarget(pathFinderMobEntity, i, j, vec3d2);
    }

    @Nullable
    public static Vec3d getTarget(PathFinderMobEntity pathFinderMobEntity, int i, int j, Vec3d vec3d, double d) {
        Vec3d vec3d2 = vec3d.subtract(pathFinderMobEntity.x, pathFinderMobEntity.y, pathFinderMobEntity.z);
        return getTarget(pathFinderMobEntity, i, j, vec3d2, true, d, pathFinderMobEntity::m_52479375);
    }

    @Nullable
    public static Vec3d getTargetAwayFromEntity(PathFinderMobEntity pathFinderMobEntity, int i, int j, Vec3d vec3d) {
        Vec3d vec3d2 = new Vec3d(pathFinderMobEntity.x, pathFinderMobEntity.y, pathFinderMobEntity.z).subtract(vec3d);
        return getTarget(pathFinderMobEntity, i, j, vec3d2);
    }

    @Nullable
    private static Vec3d getTarget(PathFinderMobEntity pathFinderMobEntity, int i, int j, @Nullable Vec3d vec3d) {
        return getTarget(pathFinderMobEntity, i, j, vec3d, true, (float) (Math.PI / 2), pathFinderMobEntity::m_52479375);
    }

    @Nullable
    private static Vec3d getTarget(
        PathFinderMobEntity pathFinderMobEntity, int i, int j, @Nullable Vec3d vec3d, boolean bl, double d, ToDoubleFunction<BlockPos> toDoubleFunction
    ) {
        PathNavigation pathNavigation = pathFinderMobEntity.getNavigation();
        Random random = pathFinderMobEntity.getRandom();
        boolean bl2;
        if (pathFinderMobEntity.m_75982436()) {
            double e = pathFinderMobEntity.m_46941397()
                    .squaredDistanceTo(
                        MathHelper.floor(pathFinderMobEntity.x), MathHelper.floor(pathFinderMobEntity.y), MathHelper.floor(pathFinderMobEntity.z)
                    )
                + 4.0;
            double f = pathFinderMobEntity.m_11384622() + i;
            bl2 = e < f * f;
        } else {
            bl2 = false;
        }

        boolean bl4 = false;
        double g = Double.NEGATIVE_INFINITY;
        int k = 0;
        int l = 0;
        int m = 0;

        for (int n = 0; n < 10; n++) {
            BlockPos blockPos = m_81797969(random, i, j, vec3d, d);
            if (blockPos != null) {
                int o = blockPos.getX();
                int p = blockPos.getY();
                int q = blockPos.getZ();
                if (pathFinderMobEntity.m_75982436() && i > 1) {
                    BlockPos blockPos2 = pathFinderMobEntity.m_46941397();
                    if (pathFinderMobEntity.x > blockPos2.getX()) {
                        o -= random.nextInt(i / 2);
                    } else {
                        o += random.nextInt(i / 2);
                    }

                    if (pathFinderMobEntity.z > blockPos2.getZ()) {
                        q -= random.nextInt(i / 2);
                    } else {
                        q += random.nextInt(i / 2);
                    }
                }

                BlockPos blockPos3 = new BlockPos(o + pathFinderMobEntity.x, p + pathFinderMobEntity.y, q + pathFinderMobEntity.z);
                if ((!bl2 || pathFinderMobEntity.m_73145172(blockPos3)) && pathNavigation.isStableDestination(blockPos3)) {
                    if (!bl) {
                        blockPos3 = moveAboveSolid(blockPos3, pathFinderMobEntity);
                        if (isWater(blockPos3, pathFinderMobEntity)) {
                            continue;
                        }
                    }

                    double h = toDoubleFunction.applyAsDouble(blockPos3);
                    if (h > g) {
                        g = h;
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

    @Nullable
    private static BlockPos m_81797969(Random random, int i, int j, @Nullable Vec3d vec3d, double d) {
        if (vec3d != null && !(d >= Math.PI)) {
            double e = MathHelper.fastAtan2(vec3d.z, vec3d.x) - (float) (Math.PI / 2);
            double f = e + (2.0F * random.nextFloat() - 1.0F) * d;
            double g = Math.sqrt(random.nextDouble()) * MathHelper.SQRT_TWO * i;
            double h = -g * Math.sin(f);
            double n = g * Math.cos(f);
            if (!(Math.abs(h) > i) && !(Math.abs(n) > i)) {
                int o = random.nextInt(2 * j + 1) - j;
                return new BlockPos(h, o, n);
            } else {
                return null;
            }
        } else {
            int k = random.nextInt(2 * i + 1) - i;
            int l = random.nextInt(2 * j + 1) - j;
            int m = random.nextInt(2 * i + 1) - i;
            return new BlockPos(k, l, m);
        }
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
        return pathFinderMobEntity.world.getFluidState(blockPos).is(FluidTags.WATER);
    }
}

