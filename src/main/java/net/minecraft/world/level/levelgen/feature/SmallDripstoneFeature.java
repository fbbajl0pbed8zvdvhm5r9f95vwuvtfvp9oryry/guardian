package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.SmallDripstoneConfiguration;

public class SmallDripstoneFeature extends Feature<SmallDripstoneConfiguration> {
    public SmallDripstoneFeature(Codec<SmallDripstoneConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<SmallDripstoneConfiguration> featurePlaceContext) {
        WorldGenLevel worldGenLevel = featurePlaceContext.level();
        BlockPos blockPos = featurePlaceContext.origin();
        Random random = featurePlaceContext.random();
        SmallDripstoneConfiguration smallDripstoneConfiguration = featurePlaceContext.config();
        if (!DripstoneUtils.isEmptyOrWater(worldGenLevel, blockPos)) {
            return false;
        }

        int i = Mth.randomBetweenInclusive(random, 1, smallDripstoneConfiguration.maxPlacements);
        boolean bl = false;

        for (int j = 0; j < i; j++) {
            BlockPos blockPos2 = randomOffset(random, blockPos, smallDripstoneConfiguration);
            if (searchAndTryToPlaceDripstone(worldGenLevel, random, blockPos2, smallDripstoneConfiguration)) {
                bl = true;
            }
        }

        return bl;
    }

    private static boolean searchAndTryToPlaceDripstone(WorldGenLevel level, Random random, BlockPos pos, SmallDripstoneConfiguration config) {
        Direction direction = Direction.getRandom(random);
        Direction direction2 = random.nextBoolean() ? Direction.UP : Direction.DOWN;
        BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();

        for (int i = 0; i < config.emptySpaceSearchRadius; i++) {
            if (!DripstoneUtils.isEmptyOrWater(level, mutableBlockPos)) {
                return false;
            }

            if (tryToPlaceDripstone(level, random, mutableBlockPos, direction2, config)) {
                return true;
            }

            if (tryToPlaceDripstone(level, random, mutableBlockPos, direction2.getOpposite(), config)) {
                return true;
            }

            mutableBlockPos.move(direction);
        }

        return false;
    }

    private static boolean tryToPlaceDripstone(WorldGenLevel level, Random random, BlockPos pos, Direction direction, SmallDripstoneConfiguration config) {
        if (!DripstoneUtils.isEmptyOrWater(level, pos)) {
            return false;
        }

        BlockPos blockPos = pos.relative(direction.getOpposite());
        BlockState blockState = level.getBlockState(blockPos);
        if (!DripstoneUtils.isDripstoneBase(blockState)) {
            return false;
        }

        createPatchOfDripstoneBlocks(level, random, blockPos);
        int i = random.nextFloat() < config.chanceOfTallerDripstone && DripstoneUtils.isEmptyOrWater(level, pos.relative(direction)) ? 2 : 1;
        DripstoneUtils.growPointedDripstone(level, pos, direction, i, false);
        return true;
    }

    private static void createPatchOfDripstoneBlocks(WorldGenLevel level, Random random, BlockPos pos) {
        DripstoneUtils.placeDripstoneBlockIfPossible(level, pos);

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (!(random.nextFloat() < 0.3F)) {
                BlockPos blockPos = pos.relative(direction);
                DripstoneUtils.placeDripstoneBlockIfPossible(level, blockPos);
                if (!random.nextBoolean()) {
                    BlockPos blockPos2 = blockPos.relative(Direction.getRandom(random));
                    DripstoneUtils.placeDripstoneBlockIfPossible(level, blockPos2);
                    if (!random.nextBoolean()) {
                        BlockPos blockPos3 = blockPos2.relative(Direction.getRandom(random));
                        DripstoneUtils.placeDripstoneBlockIfPossible(level, blockPos3);
                    }
                }
            }
        }
    }

    private static BlockPos randomOffset(Random random, BlockPos pos, SmallDripstoneConfiguration config) {
        return pos.offset(
            Mth.randomBetweenInclusive(random, -config.maxOffsetFromOrigin, config.maxOffsetFromOrigin),
            Mth.randomBetweenInclusive(random, -config.maxOffsetFromOrigin, config.maxOffsetFromOrigin),
            Mth.randomBetweenInclusive(random, -config.maxOffsetFromOrigin, config.maxOffsetFromOrigin)
        );
    }
}

