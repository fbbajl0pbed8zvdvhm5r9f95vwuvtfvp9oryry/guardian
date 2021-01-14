package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class TwistingVinesFeature extends Feature<NoneFeatureConfiguration> {
    public TwistingVinesFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public boolean place(
        WorldGenLevel worldGenLevel, ChunkGenerator chunkGenerator, Random random, BlockPos blockPos, NoneFeatureConfiguration noneFeatureConfiguration
    ) {
        return place(worldGenLevel, random, blockPos, 8, 4, 8);
    }

    public static boolean place(LevelAccessor level, Random random, BlockPos pos, int verticalOffset, int horizontalOffset, int height) {
        if (isInvalidPlacementLocation(level, pos)) {
            return false;
        }

        placeTwistingVines(level, random, pos, verticalOffset, horizontalOffset, height);
        return true;
    }

    private static void placeTwistingVines(LevelAccessor level, Random random, BlockPos pos, int verticalOffset, int horizontalOffset, int height) {
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for (int i = 0; i < verticalOffset * verticalOffset; i++) {
            mutableBlockPos.set(pos)
                .move(
                    Mth.nextInt(random, -verticalOffset, verticalOffset),
                    Mth.nextInt(random, -horizontalOffset, horizontalOffset),
                    Mth.nextInt(random, -verticalOffset, verticalOffset)
                );
            if (findFirstAirBlockAboveGround(level, mutableBlockPos) && !isInvalidPlacementLocation(level, mutableBlockPos)) {
                int j = Mth.nextInt(random, 1, height);
                if (random.nextInt(6) == 0) {
                    j *= 2;
                }

                if (random.nextInt(5) == 0) {
                    j = 1;
                }

                int k = 17;
                int l = 25;
                placeWeepingVinesColumn(level, random, mutableBlockPos, j, 17, 25);
            }
        }
    }

    private static boolean findFirstAirBlockAboveGround(LevelAccessor level, BlockPos.MutableBlockPos pos) {
        do {
            pos.move(0, -1, 0);
            if (Level.isOutsideBuildHeight(pos)) {
                return false;
            }
        } while (level.getBlockState(pos).isAir());

        pos.move(0, 1, 0);
        return true;
    }

    public static void placeWeepingVinesColumn(LevelAccessor level, Random random, BlockPos.MutableBlockPos pos, int i, int minAge, int maxAge) {
        for (int j = 1; j <= i; j++) {
            if (level.isEmptyBlock(pos)) {
                if (j == i || !level.isEmptyBlock(pos.above())) {
                    level.setBlock(pos, Blocks.TWISTING_VINES.defaultBlockState().setValue(GrowingPlantHeadBlock.AGE, Mth.nextInt(random, minAge, maxAge)), 2);
                    break;
                }

                level.setBlock(pos, Blocks.TWISTING_VINES_PLANT.defaultBlockState(), 2);
            }

            pos.move(Direction.UP);
        }
    }

    private static boolean isInvalidPlacementLocation(LevelAccessor level, BlockPos pos) {
        if (!level.isEmptyBlock(pos)) {
            return true;
        }

        BlockState blockState = level.getBlockState(pos.below());
        return !blockState.is(Blocks.NETHERRACK) && !blockState.is(Blocks.WARPED_NYLIUM) && !blockState.is(Blocks.WARPED_WART_BLOCK);
    }
}

