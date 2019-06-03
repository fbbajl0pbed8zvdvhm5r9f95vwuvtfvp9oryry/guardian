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
    public static Vec3d m_44138788(PathFinderMobEntity pathFinderMobEntity, int i, int j, Vec3d vec3d) {
        Vec3d vec3d2 = new Vec3d(pathFinderMobEntity.x, pathFinderMobEntity.y, pathFinderMobEntity.z).subtract(vec3d);
        return getTarget(pathFinderMobEntity, i, j, vec3d2, false, (float) (Math.PI / 2), pathFinderMobEntity::m_52479375);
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
            bl2 = pathFinderMobEntity.m_46941397().m_69706092(pathFinderMobEntity.m_91583273(), pathFinderMobEntity.m_11384622() + i + 1.0);
        } else {
            bl2 = false;
        }

        boolean bl4 = false;
        double e = Double.NEGATIVE_INFINITY;
        BlockPos blockPos = new BlockPos(pathFinderMobEntity);

        for (int k = 0; k < 10; k++) {
            BlockPos blockPos2 = m_81797969(random, i, j, vec3d, d);
            if (blockPos2 != null) {
                int l = blockPos2.getX();
                int m = blockPos2.getY();
                int n = blockPos2.getZ();
                if (pathFinderMobEntity.m_75982436() && i > 1) {
                    BlockPos blockPos3 = pathFinderMobEntity.m_46941397();
                    if (pathFinderMobEntity.x > blockPos3.getX()) {
                        l -= random.nextInt(i / 2);
                    } else {
                        l += random.nextInt(i / 2);
                    }

                    if (pathFinderMobEntity.z > blockPos3.getZ()) {
                        n -= random.nextInt(i / 2);
                    } else {
                        n += random.nextInt(i / 2);
                    }
                }

                BlockPos blockPos4 = new BlockPos(l + pathFinderMobEntity.x, m + pathFinderMobEntity.y, n + pathFinderMobEntity.z);
                if ((!bl2 || pathFinderMobEntity.m_73145172(blockPos4)) && pathNavigation.isStableDestination(blockPos4)) {
                    if (!bl) {
                        blockPos4 = moveAboveSolid(blockPos4, pathFinderMobEntity);
                        if (isWater(blockPos4, pathFinderMobEntity)) {
                            continue;
                        }
                    }

                    double f = toDoubleFunction.applyAsDouble(blockPos4);
                    if (f > e) {
                        e = f;
                        blockPos = blockPos4;
                        bl4 = true;
                    }
                }
            }
        }

        return bl4 ? new Vec3d(blockPos) : null;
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

