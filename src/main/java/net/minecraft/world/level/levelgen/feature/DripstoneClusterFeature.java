package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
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

    @Override
    public boolean place(FeaturePlaceContext<DripstoneClusterConfiguration> featurePlaceContext) {
        WorldGenLevel worldGenLevel = featurePlaceContext.level();
        BlockPos blockPos = featurePlaceContext.origin();
        DripstoneClusterConfiguration dripstoneClusterConfiguration = featurePlaceContext.config();
        Random random = featurePlaceContext.random();
        if (!DripstoneUtils.isEmptyOrWater(worldGenLevel, blockPos)) {
            return false;
        }

        int i = dripstoneClusterConfiguration.height.sample(random);
        float f = randomBetweenBiased(
            random,
            dripstoneClusterConfiguration.wetness.getBaseValue(),
            dripstoneClusterConfiguration.wetness.getMaxValue(),
            dripstoneClusterConfiguration.wetnessMean,
            dripstoneClusterConfiguration.wetnessDeviation
        );
        float g = dripstoneClusterConfiguration.density.sample(random);
        int j = dripstoneClusterConfiguration.radius.sample(random);
        int k = dripstoneClusterConfiguration.radius.sample(random);

        for (int l = -j; l <= j; l++) {
            for (int m = -k; m <= k; m++) {
                double d = this.getChanceOfStalagmiteOrStalactite(j, k, l, m, dripstoneClusterConfiguration);
                BlockPos blockPos2 = blockPos.offset(l, 0, m);
                this.placeColumn(worldGenLevel, random, blockPos2, l, m, f, d, i, g, dripstoneClusterConfiguration);
            }
        }

        return true;
    }

    private void placeColumn(
        WorldGenLevel worldGenLevel,
        Random random,
        BlockPos blockPos,
        int i,
        int j,
        float f,
        double d,
        int k,
        float g,
        DripstoneClusterConfiguration dripstoneClusterConfiguration
    ) {
        Optional<Column> optional = Column.scan(
            worldGenLevel,
            blockPos,
            dripstoneClusterConfiguration.floorToCeilingSearchRange,
            DripstoneUtils::isEmptyOrWater,
            DripstoneUtils::isDripstoneBaseOrLava
        );
        if (optional.isPresent()) {
            OptionalInt optionalInt = optional.get().getCeiling();
            OptionalInt optionalInt2 = optional.get().getFloor();
            if (optionalInt.isPresent() || optionalInt2.isPresent()) {
                boolean bl = random.nextFloat() < f;
                Column column;
                if (bl && optionalInt2.isPresent() && this.canPlacePool(worldGenLevel, blockPos.atY(optionalInt2.getAsInt()))) {
                    int l = optionalInt2.getAsInt();
                    column = optional.get().withFloor(OptionalInt.of(l - 1));
                    worldGenLevel.setBlock(blockPos.atY(l), Blocks.WATER.defaultBlockState(), 2);
                } else {
                    column = optional.get();
                }

                OptionalInt optionalInt3 = column.getFloor();
                boolean bl2 = random.nextDouble() < d;
                int p;
                if (optionalInt.isPresent() && bl2 && !this.isLava(worldGenLevel, blockPos.atY(optionalInt.getAsInt()))) {
                    int m = dripstoneClusterConfiguration.dripstoneBlockLayerThickness.sample(random);
                    this.replaceBlocksWithDripstoneBlocks(worldGenLevel, blockPos.atY(optionalInt.getAsInt()), m, Direction.UP);
                    int n;
                    if (optionalInt3.isPresent()) {
                        n = Math.min(k, optionalInt.getAsInt() - optionalInt3.getAsInt());
                    } else {
                        n = k;
                    }

                    p = this.getDripstoneHeight(random, i, j, g, n, dripstoneClusterConfiguration);
                } else {
                    p = 0;
                }

                boolean bl3 = random.nextDouble() < d;
                int s;
                if (optionalInt3.isPresent() && bl3 && !this.isLava(worldGenLevel, blockPos.atY(optionalInt3.getAsInt()))) {
                    int r = dripstoneClusterConfiguration.dripstoneBlockLayerThickness.sample(random);
                    this.replaceBlocksWithDripstoneBlocks(worldGenLevel, blockPos.atY(optionalInt3.getAsInt()), r, Direction.DOWN);
                    s = Math.max(
                        0,
                        p
                            + Mth.randomBetweenInclusive(
                                random,
                                -dripstoneClusterConfiguration.maxStalagmiteStalactiteHeightDiff,
                                dripstoneClusterConfiguration.maxStalagmiteStalactiteHeightDiff
                            )
                    );
                } else {
                    s = 0;
                }

                int bb;
                int ab;
                if (optionalInt.isPresent() && optionalInt3.isPresent() && optionalInt.getAsInt() - p <= optionalInt3.getAsInt() + s) {
                    int u = optionalInt3.getAsInt();
                    int v = optionalInt.getAsInt();
                    int w = Math.max(v - p, u + 1);
                    int x = Math.min(u + s, v - 1);
                    int y = Mth.randomBetweenInclusive(random, w, x + 1);
                    int z = y - 1;
                    ab = v - y;
                    bb = z - u;
                } else {
                    ab = p;
                    bb = s;
                }

                boolean bl4 = random.nextBoolean() && ab > 0 && bb > 0 && column.getHeight().isPresent() && ab + bb == column.getHeight().getAsInt();
                if (optionalInt.isPresent()) {
                    DripstoneUtils.growPointedDripstone(worldGenLevel, blockPos.atY(optionalInt.getAsInt() - 1), Direction.DOWN, ab, bl4);
                }

                if (optionalInt3.isPresent()) {
                    DripstoneUtils.growPointedDripstone(worldGenLevel, blockPos.atY(optionalInt3.getAsInt() + 1), Direction.UP, bb, bl4);
                }
            }
        }
    }

    private boolean isLava(LevelReader levelReader, BlockPos blockPos) {
        return levelReader.getBlockState(blockPos).is(Blocks.LAVA);
    }

    private int getDripstoneHeight(Random random, int i, int j, float f, int k, DripstoneClusterConfiguration dripstoneClusterConfiguration) {
        if (random.nextFloat() > f) {
            return 0;
        }

        int l = Math.abs(i) + Math.abs(j);
        float g = (float)Mth.clampedMap(l, 0.0, dripstoneClusterConfiguration.maxDistanceFromCenterAffectingHeightBias, k / 2.0, 0.0);
        return (int)randomBetweenBiased(random, 0.0F, k, g, dripstoneClusterConfiguration.heightDeviation);
    }

    private boolean canPlacePool(WorldGenLevel worldGenLevel, BlockPos blockPos) {
        BlockState blockState = worldGenLevel.getBlockState(blockPos);
        if (!blockState.is(Blocks.WATER) && !blockState.is(Blocks.DRIPSTONE_BLOCK) && !blockState.is(Blocks.POINTED_DRIPSTONE)) {
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                if (!this.canBeAdjacentToWater(worldGenLevel, blockPos.relative(direction))) {
                    return false;
                }
            }

            return this.canBeAdjacentToWater(worldGenLevel, blockPos.below());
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

        for (int j = 0; j < i; j++) {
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
        return Mth.clampedMap(
            o,
            0.0,
            dripstoneClusterConfiguration.maxDistanceFromEdgeAffectingChanceOfDripstoneColumn,
            dripstoneClusterConfiguration.chanceOfDripstoneColumnAtMaxDistanceFromCenter,
            1.0
        );
    }

    private static float randomBetweenBiased(Random random, float f, float g, float h, float i) {
        return Mth.clamp(Mth.normal(random, h, i), f, g);
    }
}

