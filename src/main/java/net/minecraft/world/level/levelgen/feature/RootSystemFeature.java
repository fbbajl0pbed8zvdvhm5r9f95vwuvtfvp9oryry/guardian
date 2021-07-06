package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.Random;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.Tag;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.configurations.RootSystemConfiguration;

public class RootSystemFeature extends Feature<RootSystemConfiguration> {
    public RootSystemFeature(Codec<RootSystemConfiguration> codec) {
        super(codec);
    }

    /**
     * Places the given feature at the given location.
     * During world generation, features are provided with a 3x3 region of chunks, centered on the chunk being generated, that they can safely generate into.
     * 
     * @param context A context object with a reference to the level and the position the feature is being placed at
     */
    @Override
    public boolean place(FeaturePlaceContext<RootSystemConfiguration> context) {
        WorldGenLevel worldGenLevel = context.level();
        BlockPos blockPos = context.origin();
        if (!worldGenLevel.getBlockState(blockPos).isAir()) {
            return false;
        }

        Random random = context.random();
        BlockPos blockPos2 = context.origin();
        RootSystemConfiguration rootSystemConfiguration = context.config();
        BlockPos.MutableBlockPos mutableBlockPos = blockPos2.mutable();
        if (this.placeDirtAndTree(worldGenLevel, context.chunkGenerator(), rootSystemConfiguration, random, mutableBlockPos, blockPos2)) {
            this.placeRoots(worldGenLevel, rootSystemConfiguration, random, blockPos2, mutableBlockPos);
        }

        return true;
    }

    private boolean spaceForTree(WorldGenLevel level, RootSystemConfiguration config, BlockPos pos) {
        BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();

        for (int i = 1; i <= config.requiredVerticalSpaceForTree; i++) {
            mutableBlockPos.move(Direction.UP);
            BlockState blockState = level.getBlockState(mutableBlockPos);
            if (!isAllowedTreeSpace(blockState, i, config.allowedVerticalWaterForTree)) {
                return false;
            }
        }

        return true;
    }

    private static boolean isAllowedTreeSpace(BlockState state, int y, int allowedVerticalWater) {
        return state.isAir() || y <= allowedVerticalWater && state.getFluidState().is(FluidTags.WATER);
    }

    private boolean placeDirtAndTree(
        WorldGenLevel level, ChunkGenerator generator, RootSystemConfiguration config, Random random, BlockPos.MutableBlockPos mutablePos, BlockPos basePos
    ) {
        int i = basePos.getX();
        int j = basePos.getZ();

        for (int k = 0; k < config.rootColumnMaxHeight; k++) {
            mutablePos.move(Direction.UP);
            if (TreeFeature.validTreePos(level, mutablePos)) {
                if (this.spaceForTree(level, config, mutablePos)) {
                    BlockPos blockPos = mutablePos.below();
                    if (level.getFluidState(blockPos).is(FluidTags.LAVA) || !level.getBlockState(blockPos).getMaterial().isSolid()) {
                        return false;
                    }

                    if (this.tryPlaceAzaleaTree(level, generator, config, random, mutablePos)) {
                        return true;
                    }
                }
            } else {
                this.placeRootedDirt(level, config, random, i, j, mutablePos);
            }
        }

        return false;
    }

    private boolean tryPlaceAzaleaTree(WorldGenLevel level, ChunkGenerator chunkGenerator, RootSystemConfiguration config, Random random, BlockPos pos) {
        return config.treeFeature.get().place(level, chunkGenerator, random, pos);
    }

    private void placeRootedDirt(WorldGenLevel level, RootSystemConfiguration config, Random random, int i, int j, BlockPos.MutableBlockPos pos) {
        int k = config.rootRadius;
        Tag<Block> tag = BlockTags.getAllTags().getTag(config.rootReplaceable);
        Predicate<BlockState> predicate = tag == null ? blockState -> true : blockState -> blockState.is(tag);

        for (int l = 0; l < config.rootPlacementAttempts; l++) {
            pos.setWithOffset(pos, random.nextInt(k) - random.nextInt(k), 0, random.nextInt(k) - random.nextInt(k));
            if (predicate.test(level.getBlockState(pos))) {
                level.setBlock(pos, config.rootStateProvider.getState(random, pos), 2);
            }

            pos.setX(i);
            pos.setZ(j);
        }
    }

    private void placeRoots(WorldGenLevel level, RootSystemConfiguration config, Random random, BlockPos basePos, BlockPos.MutableBlockPos mutablePos) {
        int i = config.hangingRootRadius;
        int j = config.hangingRootsVerticalSpan;

        for (int k = 0; k < config.hangingRootPlacementAttempts; k++) {
            mutablePos.setWithOffset(
                basePos, random.nextInt(i) - random.nextInt(i), random.nextInt(j) - random.nextInt(j), random.nextInt(i) - random.nextInt(i)
            );
            if (level.isEmptyBlock(mutablePos)) {
                BlockState blockState = config.hangingRootStateProvider.getState(random, mutablePos);
                if (blockState.canSurvive(level, mutablePos) && level.getBlockState(mutablePos.above()).isFaceSturdy(level, mutablePos, Direction.DOWN)) {
                    level.setBlock(mutablePos, blockState, 2);
                }
            }
        }
    }
}

