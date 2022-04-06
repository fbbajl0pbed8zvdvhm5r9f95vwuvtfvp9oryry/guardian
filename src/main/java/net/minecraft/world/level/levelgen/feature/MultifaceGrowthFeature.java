package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.MultifaceGrowthConfiguration;

public class MultifaceGrowthFeature extends Feature<MultifaceGrowthConfiguration> {
    public MultifaceGrowthFeature(Codec<MultifaceGrowthConfiguration> codec) {
        super(codec);
    }

    public boolean place(FeaturePlaceContext<MultifaceGrowthConfiguration> featurePlaceContext) {
        WorldGenLevel worldGenLevel = featurePlaceContext.level();
        BlockPos blockPos = featurePlaceContext.origin();
        RandomSource randomSource = featurePlaceContext.random();
        MultifaceGrowthConfiguration multifaceGrowthConfiguration = (MultifaceGrowthConfiguration)featurePlaceContext.config();
        if (!isAirOrWater(worldGenLevel.getBlockState(blockPos))) {
            return false;
        } else {
            List<Direction> list = getShuffledDirections(multifaceGrowthConfiguration, randomSource);
            if (placeGrowthIfPossible(worldGenLevel, blockPos, worldGenLevel.getBlockState(blockPos), multifaceGrowthConfiguration, randomSource, list)) {
                return true;
            } else {
                BlockPos.MutableBlockPos mutableBlockPos = blockPos.mutable();
                Iterator var8 = list.iterator();

                while(var8.hasNext()) {
                    Direction direction = (Direction)var8.next();
                    mutableBlockPos.set(blockPos);
                    List<Direction> list2 = getShuffledDirectionsExcept(multifaceGrowthConfiguration, randomSource, direction.getOpposite());

                    for(int i = 0; i < multifaceGrowthConfiguration.searchRange; ++i) {
                        mutableBlockPos.setWithOffset(blockPos, (Direction)direction);
                        BlockState blockState = worldGenLevel.getBlockState(mutableBlockPos);
                        if (!isAirOrWater(blockState) && !blockState.is(multifaceGrowthConfiguration.placeBlock)) {
                            break;
                        }

                        if (placeGrowthIfPossible(worldGenLevel, mutableBlockPos, blockState, multifaceGrowthConfiguration, randomSource, list2)) {
                            return true;
                        }
                    }
                }

                return false;
            }
        }
    }

    public static boolean placeGrowthIfPossible(WorldGenLevel worldGenLevel, BlockPos blockPos, BlockState blockState, MultifaceGrowthConfiguration multifaceGrowthConfiguration, RandomSource randomSource, List<Direction> list) {
        BlockPos.MutableBlockPos mutableBlockPos = blockPos.mutable();
        Iterator var7 = list.iterator();

        Direction direction;
        BlockState blockState2;
        do {
            if (!var7.hasNext()) {
                return false;
            }

            direction = (Direction)var7.next();
            blockState2 = worldGenLevel.getBlockState(mutableBlockPos.setWithOffset(blockPos, (Direction)direction));
        } while(!blockState2.is(multifaceGrowthConfiguration.canBePlacedOn));

        BlockState blockState3 = multifaceGrowthConfiguration.placeBlock.getStateForPlacement(blockState, worldGenLevel, blockPos, direction);
        if (blockState3 == null) {
            return false;
        } else {
            worldGenLevel.setBlock(blockPos, blockState3, 3);
            worldGenLevel.getChunk(blockPos).markPosForPostprocessing(blockPos);
            if (randomSource.nextFloat() < multifaceGrowthConfiguration.chanceOfSpreading) {
                multifaceGrowthConfiguration.placeBlock.getSpreader().spreadFromFaceTowardRandomDirection(blockState3, worldGenLevel, blockPos, direction, randomSource, true);
            }

            return true;
        }
    }

    public static List<Direction> getShuffledDirections(MultifaceGrowthConfiguration multifaceGrowthConfiguration, RandomSource randomSource) {
        return Util.shuffledCopy(multifaceGrowthConfiguration.validDirections, randomSource);
    }

    public static List<Direction> getShuffledDirectionsExcept(MultifaceGrowthConfiguration multifaceGrowthConfiguration, RandomSource randomSource, Direction direction) {
        return Util.shuffledCopy((List)multifaceGrowthConfiguration.validDirections.stream().filter((direction2) -> {
            return direction2 != direction;
        }).collect(Collectors.toList()), randomSource);
    }

    private static boolean isAirOrWater(BlockState blockState) {
        return blockState.isAir() || blockState.is(Blocks.WATER);
    }
}

