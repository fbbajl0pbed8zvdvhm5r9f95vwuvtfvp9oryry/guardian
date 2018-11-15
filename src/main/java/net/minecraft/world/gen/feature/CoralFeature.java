package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.BaseCoralWallFanBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.SeaPickleBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public abstract class CoralFeature extends Feature<FlowerConfiguration> {
    public CoralFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        FlowerConfiguration flowerConfiguration
    ) {
        BlockState blockState = BlockTags.CORAL_BLOCKS.pick(random).defaultState();
        return this.doPlace(worldAccess, random, blockPos, blockState);
    }

    protected abstract boolean doPlace(WorldAccess worldAccess, Random random, BlockPos blockPos, BlockState blockState);

    protected boolean placeCoral(WorldAccess worldAccess, Random random, BlockPos blockPos, BlockState blockState) {
        BlockPos blockPos2 = blockPos.up();
        BlockState blockState2 = worldAccess.getBlockState(blockPos);
        if ((blockState2.getBlock() == Blocks.WATER || blockState2.is(BlockTags.CORALS)) && worldAccess.getBlockState(blockPos2).getBlock() == Blocks.WATER) {
            worldAccess.setBlockState(blockPos, blockState, 3);
            if (random.nextFloat() < 0.25F) {
                worldAccess.setBlockState(blockPos2, BlockTags.CORALS.pick(random).defaultState(), 2);
            } else if (random.nextFloat() < 0.05F) {
                worldAccess.setBlockState(blockPos2, Blocks.SEA_PICKLE.defaultState().set(SeaPickleBlock.PICKLES, random.nextInt(4) + 1), 2);
            }

            for (Direction direction : Direction.Plane.HORIZONTAL) {
                if (random.nextFloat() < 0.2F) {
                    BlockPos blockPos3 = blockPos.offset(direction);
                    if (worldAccess.getBlockState(blockPos3).getBlock() == Blocks.WATER) {
                        BlockState blockState3 = BlockTags.WALL_CORALS.pick(random).defaultState().set(BaseCoralWallFanBlock.FACING, direction);
                        worldAccess.setBlockState(blockPos3, blockState3, 2);
                    }
                }
            }

            return true;
        } else {
            return false;
        }
    }
}

