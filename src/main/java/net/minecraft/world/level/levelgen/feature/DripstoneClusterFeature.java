package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.Iterator;
import java.util.Optional;
import java.util.OptionalInt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ClampedNormalFloat;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Column;
import net.minecraft.world.level.levelgen.feature.configurations.DripstoneClusterConfiguration;

public class DripstoneClusterFeature extends Feature<DripstoneClusterConfiguration> {
    public DripstoneClusterFeature(Codec<DripstoneClusterConfiguration> codec) {
        super(codec);
    }

    public boolean place(FeaturePlaceContext<DripstoneClusterConfiguration> featurePlaceContext) {
        WorldGenLevel worldGenLevel = featurePlaceContext.level();
        BlockPos blockPos = featurePlaceContext.origin();
        DripstoneClusterConfiguration dripstoneClusterConfiguration = (DripstoneClusterConfiguration)featurePlaceContext.config();
        RandomSource randomSource = featurePlaceContext.random();
        if (!DripstoneUtils.isEmptyOrWater(worldGenLevel, blockPos)) {
            return false;
        } else {
            int i = dripstoneClusterConfiguration.height.sample(randomSource);
            float f = dripstoneClusterConfiguration.wetness.sample(randomSource);
            float g = dripstoneClusterConfiguration.density.sample(randomSource);
            int j = dripstoneClusterConfiguration.radius.sample(randomSource);
            int k = dripstoneClusterConfiguration.radius.sample(randomSource);

            for(int l = -j; l <= j; ++l) {
                for(int m = -k; m <= k; ++m) {
                    double d = this.getChanceOfStalagmiteOrStalactite(j, k, l, m, dripstoneClusterConfiguration);
                    BlockPos blockPos2 = blockPos.offset(l, 0, m);
                    this.placeColumn(worldGenLevel, randomSource, blockPos2, l, m, f, d, i, g, dripstoneClusterConfiguration);
                }
            }

            return true;
        }
    }

    private void placeColumn(WorldGenLevel worldGenLevel, RandomSource randomSource, BlockPos blockPos, int i, int j, float f, double d, int k, float g, DripstoneClusterConfiguration dripstoneClusterConfiguration) {
        Optional<Column> optional = Column.scan(worldGenLevel, blockPos, dripstoneClusterConfiguration.floorToCeilingSearchRange, DripstoneUtils::isEmptyOrWater, DripstoneUtils::isNeitherEmptyNorWater);
        if (optional.isPresent()) {
            OptionalInt optionalInt = ((Column)optional.get()).getCeiling();
            OptionalInt optionalInt2 = ((Column)optional.get()).getFloor();
            if (optionalInt.isPresent() || optionalInt2.isPresent()) {
                boolean bl = randomSource.nextFloat() < f;
                Column column2;
                if (bl && optionalInt2.isPresent() && this.canPlacePool(worldGenLevel, blockPos.atY(optionalInt2.getAsInt()))) {
                    int l = optionalInt2.getAsInt();
                    column2 = ((Column)optional.get()).withFloor(OptionalInt.of(l - 1));
                    worldGenLevel.setBlock(blockPos.atY(l), Blocks.WATER.defaultBlockState(), 2);
                } else {
                    column2 = (Column)optional.get();
                }

                OptionalInt optionalInt3 = column2.getFloor();
                boolean bl2 = randomSource.nextDouble() < d;
                int q;
                int u;
                if (optionalInt.isPresent() && bl2 && !this.isLava(worldGenLevel, blockPos.atY(optionalInt.getAsInt()))) {
                    u = dripstoneClusterConfiguration.dripstoneBlockLayerThickness.sample(randomSource);
                    this.replaceBlocksWithDripstoneBlocks(worldGenLevel, blockPos.atY(optionalInt.getAsInt()), u, Direction.UP);
                    int o;
                    if (optionalInt3.isPresent()) {
                        o = Math.min(k, optionalInt.getAsInt() - optionalInt3.getAsInt());
                    } else {
                        o = k;
                    }

                    q = this.getDripstoneHeight(randomSource, i, j, g, o, dripstoneClusterConfiguration);
                } else {
                    q = 0;
                }

                boolean bl3 = randomSource.nextDouble() < d;
                int db;
                if (optionalInt3.isPresent() && bl3 && !this.isLava(worldGenLevel, blockPos.atY(optionalInt3.getAsInt()))) {
                    db = dripstoneClusterConfiguration.dripstoneBlockLayerThickness.sample(randomSource);
                    this.replaceBlocksWithDripstoneBlocks(worldGenLevel, blockPos.atY(optionalInt3.getAsInt()), db, Direction.DOWN);
                    if (optionalInt.isPresent()) {
                        u = Math.max(0, q + Mth.randomBetweenInclusive(randomSource, -dripstoneClusterConfiguration.maxStalagmiteStalactiteHeightDiff, dripstoneClusterConfiguration.maxStalagmiteStalactiteHeightDiff));
                    } else {
                        u = this.getDripstoneHeight(randomSource, i, j, g, k, dripstoneClusterConfiguration);
                    }
                } else {
                    u = 0;
                }

                int eb;
                if (optionalInt.isPresent() && optionalInt3.isPresent() && optionalInt.getAsInt() - q <= optionalInt3.getAsInt() + u) {
                    int v = optionalInt3.getAsInt();
                    int w = optionalInt.getAsInt();
                    int x = Math.max(w - q, v + 1);
                    int y = Math.min(v + u, w - 1);
                    int z = Mth.randomBetweenInclusive(randomSource, x, y + 1);
                    int ab = z - 1;
                    db = w - z;
                    eb = ab - v;
                } else {
                    db = q;
                    eb = u;
                }

                boolean bl4 = randomSource.nextBoolean() && db > 0 && eb > 0 && column2.getHeight().isPresent() && db + eb == column2.getHeight().getAsInt();
                if (optionalInt.isPresent()) {
                    DripstoneUtils.growPointedDripstone(worldGenLevel, blockPos.atY(optionalInt.getAsInt() - 1), Direction.DOWN, db, bl4);
                }

                if (optionalInt3.isPresent()) {
                    DripstoneUtils.growPointedDripstone(worldGenLevel, blockPos.atY(optionalInt3.getAsInt() + 1), Direction.UP, eb, bl4);
                }

            }
        }
    }

    private boolean isLava(LevelReader levelReader, BlockPos blockPos) {
        return levelReader.getBlockState(blockPos).is(Blocks.LAVA);
    }

    private int getDripstoneHeight(RandomSource randomSource, int i, int j, float f, int k, DripstoneClusterConfiguration dripstoneClusterConfiguration) {
        if (randomSource.nextFloat() > f) {
            return 0;
        } else {
            int l = Math.abs(i) + Math.abs(j);
            float g = (float)Mth.clampedMap((double)l, 0.0, (double)dripstoneClusterConfiguration.maxDistanceFromCenterAffectingHeightBias, (double)k / 2.0, 0.0);
            return (int)randomBetweenBiased(randomSource, 0.0F, (float)k, g, (float)dripstoneClusterConfiguration.heightDeviation);
        }
    }

    private boolean canPlacePool(WorldGenLevel worldGenLevel, BlockPos blockPos) {
        BlockState blockState = worldGenLevel.getBlockState(blockPos);
        if (!blockState.is(Blocks.WATER) && !blockState.is(Blocks.DRIPSTONE_BLOCK) && !blockState.is(Blocks.POINTED_DRIPSTONE)) {
            if (worldGenLevel.getBlockState(blockPos.above()).getFluidState().is(FluidTags.WATER)) {
                return false;
            } else {
                Iterator var4 = Direction.Plane.HORIZONTAL.iterator();

                Direction direction;
                do {
                    if (!var4.hasNext()) {
                        return this.canBeAdjacentToWater(worldGenLevel, blockPos.below());
                    }

                    direction = (Direction)var4.next();
                } while(this.canBeAdjacentToWater(worldGenLevel, blockPos.relative(direction)));

                return false;
            }
        } else {
            return false;
        }
    }

    private boolean canBeAdjacentToWater(LevelAccessor levelAccessor, BlockPos blockPos) {
        BlockState blockState = levelAccessor.getBlockState(blockPos);
        return blockState.is(BlockTags.BASE_STONE_OVERWORLD) || blockState.getFluidState().is(FluidTags.WATER);
    }

    private void replaceBlocksWithDripstoneBlocks(WorldGenLevel worldGenLevel, BlockPos blockPos, int i, Direction direction) {
        BlockPos.MutableBlockPos mutableBlockPos = blockPos.mutable();

        for(int j = 0; j < i; ++j) {
            if (!DripstoneUtils.placeDripstoneBlockIfPossible(worldGenLevel, mutableBlockPos)) {
                return;
            }

            mutableBlockPos.move(direction);
        }

    }

    private double getChanceOfStalagmiteOrStalactite(int i, int j, int k, int l, DripstoneClusterConfiguration dripstoneClusterConfiguration) {
        int m = i - Math.abs(k);
        int n = j - Math.abs(l);
        int o = Math.min(m, n);
        return (double)Mth.clampedMap((float)o, 0.0F, (float)dripstoneClusterConfiguration.maxDistanceFromEdgeAffectingChanceOfDripstoneColumn, dripstoneClusterConfiguration.chanceOfDripstoneColumnAtMaxDistanceFromCenter, 1.0F);
    }

    private static float randomBetweenBiased(RandomSource randomSource, float f, float g, float h, float i) {
        return ClampedNormalFloat.sample(randomSource, h, i, f, g);
    }
}

