package net.minecraft.world.level.levelgen.feature;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.ColumnFeatureConfiguration;

public class BasaltColumnsFeature extends Feature<ColumnFeatureConfiguration> {
    private static final ImmutableList<Block> CANNOT_PLACE_ON = ImmutableList.of(
        Blocks.LAVA,
        Blocks.BEDROCK,
        Blocks.MAGMA_BLOCK,
        Blocks.SOUL_SAND,
        Blocks.NETHER_BRICKS,
        Blocks.NETHER_BRICK_FENCE,
        Blocks.NETHER_BRICK_STAIRS,
        Blocks.NETHER_WART,
        Blocks.CHEST,
        Blocks.SPAWNER
    );
    private static final int CLUSTERED_REACH = 5;
    private static final int CLUSTERED_SIZE = 50;
    private static final int UNCLUSTERED_REACH = 8;
    private static final int UNCLUSTERED_SIZE = 15;

    public BasaltColumnsFeature(Codec<ColumnFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<ColumnFeatureConfiguration> featurePlaceContext) {
        int i = featurePlaceContext.chunkGenerator().getSeaLevel();
        BlockPos blockPos = featurePlaceContext.origin();
        WorldGenLevel worldGenLevel = featurePlaceContext.level();
        Random random = featurePlaceContext.random();
        ColumnFeatureConfiguration columnFeatureConfiguration = featurePlaceContext.config();
        if (!canPlaceAt(worldGenLevel, i, blockPos.mutable())) {
            return false;
        }

        int j = columnFeatureConfiguration.height().sample(random);
        boolean bl = random.nextFloat() < 0.9F;
        int k = Math.min(j, bl ? 5 : 8);
        int l = bl ? 50 : 15;
        boolean bl2 = false;

        for (BlockPos blockPos2 : BlockPos.randomBetweenClosed(
            random, l, blockPos.getX() - k, blockPos.getY(), blockPos.getZ() - k, blockPos.getX() + k, blockPos.getY(), blockPos.getZ() + k
        )) {
            int m = j - blockPos2.distManhattan(blockPos);
            if (m >= 0) {
                bl2 |= this.placeColumn(worldGenLevel, i, blockPos2, m, columnFeatureConfiguration.reach().sample(random));
            }
        }

        return bl2;
    }

    private boolean placeColumn(LevelAccessor level, int i, BlockPos pos, int j, int k) {
        boolean bl = false;

        for (BlockPos blockPos : BlockPos.betweenClosed(pos.getX() - k, pos.getY(), pos.getZ() - k, pos.getX() + k, pos.getY(), pos.getZ() + k)) {
            int l = blockPos.distManhattan(pos);
            BlockPos blockPos2 = isAirOrLavaOcean(level, i, blockPos) ? findSurface(level, i, blockPos.mutable(), l) : findAir(level, blockPos.mutable(), l);
            if (blockPos2 != null) {
                int m = j - l / 2;
                BlockPos.MutableBlockPos mutableBlockPos = blockPos2.mutable();

                while (m >= 0) {
                    if (isAirOrLavaOcean(level, i, mutableBlockPos)) {
                        this.setBlock(level, mutableBlockPos, Blocks.BASALT.defaultBlockState());
                        mutableBlockPos.move(Direction.UP);
                        bl = true;
                    } else {
                        if (!level.getBlockState(mutableBlockPos).is(Blocks.BASALT)) {
                            break;
                        }

                        mutableBlockPos.move(Direction.UP);
                    }

                    m--;
                }
            }
        }

        return bl;
    }

    @Nullable
    private static BlockPos findSurface(LevelAccessor level, int height, BlockPos.MutableBlockPos pos, int posHeight) {
        while (pos.getY() > level.getMinBuildHeight() + 1 && posHeight > 0) {
            posHeight--;
            if (canPlaceAt(level, height, pos)) {
                return pos;
            }

            pos.move(Direction.DOWN);
        }

        return null;
    }

    private static boolean canPlaceAt(LevelAccessor level, int height, BlockPos.MutableBlockPos pos) {
        if (!isAirOrLavaOcean(level, height, pos)) {
            return false;
        }

        BlockState blockState = level.getBlockState(pos.move(Direction.DOWN));
        pos.move(Direction.UP);
        return !blockState.isAir() && !CANNOT_PLACE_ON.contains(blockState.getBlock());
    }

    @Nullable
    private static BlockPos findAir(LevelAccessor level, BlockPos.MutableBlockPos pos, int height) {
        while (pos.getY() < level.getMaxBuildHeight() && height > 0) {
            height--;
            BlockState blockState = level.getBlockState(pos);
            if (CANNOT_PLACE_ON.contains(blockState.getBlock())) {
                return null;
            }

            if (blockState.isAir()) {
                return pos;
            }

            pos.move(Direction.UP);
        }

        return null;
    }

    private static boolean isAirOrLavaOcean(LevelAccessor level, int height, BlockPos pos) {
        BlockState blockState = level.getBlockState(pos);
        return blockState.isAir() || blockState.is(Blocks.LAVA) && pos.getY() <= height;
    }
}

