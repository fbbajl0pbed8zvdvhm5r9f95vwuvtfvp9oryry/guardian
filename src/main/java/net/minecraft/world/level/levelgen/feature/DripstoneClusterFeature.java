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
        float f = dripstoneClusterConfiguration.wetness.sample(random);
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
        WorldGenLevel level, Random random, BlockPos pos, int i, int j, float f, double d, int k, float g, DripstoneClusterConfiguration config
    ) {
        Optional<Column> optional = Column.scan(
            level, pos, config.floorToCeilingSearchRange, DripstoneUtils::isEmptyOrWater, DripstoneUtils::isDripstoneBaseOrLava
        );
        if (optional.isPresent()) {
            OptionalInt optionalInt = optional.get().getCeiling();
            OptionalInt optionalInt2 = optional.get().getFloor();
            if (optionalInt.isPresent() || optionalInt2.isPresent()) {
                boolean bl = random.nextFloat() < f;
                Column column;
                if (bl && optionalInt2.isPresent() && this.canPlacePool(level, pos.atY(optionalInt2.getAsInt()))) {
                    int l = optionalInt2.getAsInt();
                    column = optional.get().withFloor(OptionalInt.of(l - 1));
                    level.setBlock(pos.atY(l), Blocks.WATER.defaultBlockState(), 2);
                } else {
                    column = optional.get();
                }

                OptionalInt optionalInt3 = column.getFloor();
                boolean bl2 = random.nextDouble() < d;
                int p;
                if (optionalInt.isPresent() && bl2 && !this.isLava(level, pos.atY(optionalInt.getAsInt()))) {
                    int m = config.dripstoneBlockLayerThickness.sample(random);
                    this.replaceBlocksWithDripstoneBlocks(level, pos.atY(optionalInt.getAsInt()), m, Direction.UP);
                    int n;
                    if (optionalInt3.isPresent()) {
                        n = Math.min(k, optionalInt.getAsInt() - optionalInt3.getAsInt());
                    } else {
                        n = k;
                    }

                    p = this.getDripstoneHeight(random, i, j, g, n, config);
                } else {
                    p = 0;
                }

                boolean bl3 = random.nextDouble() < d;
                int s;
                if (optionalInt3.isPresent() && bl3 && !this.isLava(level, pos.atY(optionalInt3.getAsInt()))) {
                    int r = config.dripstoneBlockLayerThickness.sample(random);
                    this.replaceBlocksWithDripstoneBlocks(level, pos.atY(optionalInt3.getAsInt()), r, Direction.DOWN);
                    s = Math.max(0, p + Mth.randomBetweenInclusive(random, -config.maxStalagmiteStalactiteHeightDiff, config.maxStalagmiteStalactiteHeightDiff));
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
                    DripstoneUtils.growPointedDripstone(level, pos.atY(optionalInt.getAsInt() - 1), Direction.DOWN, ab, bl4);
                }

                if (optionalInt3.isPresent()) {
                    DripstoneUtils.growPointedDripstone(level, pos.atY(optionalInt3.getAsInt() + 1), Direction.UP, bb, bl4);
                }
            }
        }
    }

    private boolean isLava(LevelReader level, BlockPos pos) {
        return level.getBlockState(pos).is(Blocks.LAVA);
    }

    private int getDripstoneHeight(Random random, int i, int j, float failChance, int k, DripstoneClusterConfiguration config) {
        if (random.nextFloat() > failChance) {
            return 0;
        }

        int l = Math.abs(i) + Math.abs(j);
        float f = (float)Mth.clampedMap(l, 0.0, config.maxDistanceFromCenterAffectingHeightBias, k / 2.0, 0.0);
        return (int)randomBetweenBiased(random, 0.0F, k, f, config.heightDeviation);
    }

    private boolean canPlacePool(WorldGenLevel level, BlockPos pos) {
        BlockState blockState = level.getBlockState(pos);
        if (!blockState.is(Blocks.WATER) && !blockState.is(Blocks.DRIPSTONE_BLOCK) && !blockState.is(Blocks.POINTED_DRIPSTONE)) {
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                if (!this.canBeAdjacentToWater(level, pos.relative(direction))) {
                    return false;
                }
            }

            return this.canBeAdjacentToWater(level, pos.below());
        } else {
            return false;
        }
    }

    private boolean canBeAdjacentToWater(LevelAccessor level, BlockPos pos) {
        BlockState blockState = level.getBlockState(pos);
        return blockState.is(BlockTags.BASE_STONE_OVERWORLD) || blockState.getFluidState().is(FluidTags.WATER);
    }

    private void replaceBlocksWithDripstoneBlocks(WorldGenLevel level, BlockPos pos, int i, Direction direction) {
        BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();

        for (int j = 0; j < i; j++) {
            if (!DripstoneUtils.placeDripstoneBlockIfPossible(level, mutableBlockPos)) {
                return;
            }

            mutableBlockPos.move(direction);
        }
    }

    private double getChanceOfStalagmiteOrStalactite(int i, int j, int k, int l, DripstoneClusterConfiguration config) {
        int m = i - Math.abs(k);
        int n = j - Math.abs(l);
        int o = Math.min(m, n);
        return Mth.clampedMap(o, 0.0, config.maxDistanceFromEdgeAffectingChanceOfDripstoneColumn, config.chanceOfDripstoneColumnAtMaxDistanceFromCenter, 1.0);
    }

    private static float randomBetweenBiased(Random random, float f, float g, float h, float i) {
        return ClampedNormalFloat.sample(random, h, i, f, g);
    }
}

