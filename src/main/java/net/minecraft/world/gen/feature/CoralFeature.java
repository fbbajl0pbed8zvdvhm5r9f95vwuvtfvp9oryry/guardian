package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.SeaPickleBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;

public abstract class CoralFeature extends Feature<FeatureConfiguration> {
    protected static final BlockState[] f_82700845 = new BlockState[]{
        Blocks.TUBE_CORAL_BLOCK.defaultState(),
        Blocks.BRAIN_CORAL_BLOCK.defaultState(),
        Blocks.BUBBLE_CORAL_BLOCK.defaultState(),
        Blocks.FIRE_CORAL_BLOCK.defaultState(),
        Blocks.HORN_CORAL_BLOCK.defaultState()
    };
    protected static final BlockState[] f_55190912 = new BlockState[]{
        Blocks.TUBE_CORAL.defaultState(),
        Blocks.BRAIN_CORAL.defaultState(),
        Blocks.BUBBLE_CORAL.defaultState(),
        Blocks.FIRE_CORAL.defaultState(),
        Blocks.HORN_CORAL.defaultState()
    };

    public boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        FeatureConfiguration featureConfiguration
    ) {
        BlockState blockState = f_82700845[random.nextInt(f_82700845.length)];
        return this.doPlace(worldAccess, random, blockPos, blockState);
    }

    protected abstract boolean doPlace(WorldAccess worldAccess, Random random, BlockPos blockPos, BlockState blockState);

    protected boolean placeCoral(WorldAccess worldAccess, Random random, BlockPos blockPos, BlockState blockState) {
        BlockPos blockPos2 = blockPos.up();
        BlockState blockState2 = worldAccess.getBlockState(blockPos);
        if ((blockState2.getMaterial() == Material.WATER || blockState2.is(BlockTags.CORALS))
            && worldAccess.getBlockState(blockPos2).getMaterial() == Material.WATER) {
            worldAccess.setBlockState(blockPos, blockState, 3);
            if (random.nextFloat() < 0.25F) {
                worldAccess.setBlockState(blockPos2, f_55190912[random.nextInt(f_55190912.length)], 2);
            } else if (random.nextFloat() < 0.05F) {
                worldAccess.setBlockState(blockPos2, Blocks.SEA_PICKLE.defaultState().set(SeaPickleBlock.PICKLES, random.nextInt(4) + 1), 2);
            }

            return true;
        } else {
            return false;
        }
    }
}

