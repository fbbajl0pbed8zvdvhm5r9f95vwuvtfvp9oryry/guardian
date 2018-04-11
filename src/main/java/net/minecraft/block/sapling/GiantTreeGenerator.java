package net.minecraft.block.sapling;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.FeatureConfiguration;

public abstract class GiantTreeGenerator extends TreeGenerator {
    @Override
    public boolean grow(World world, BlockPos blockPos, BlockState blockState, Random random) {
        for (int i = 0; i >= -1; i--) {
            for (int j = 0; j >= -1; j--) {
                if (hasEnoughSaplings(blockState, world, blockPos, i, j)) {
                    return this.growGiant(world, blockPos, blockState, random, i, j);
                }
            }
        }

        return super.grow(world, blockPos, blockState, random);
    }

    @Nullable
    protected abstract AbstractTreeFeature<FeatureConfiguration> pickGiantTree(Random random);

    public boolean growGiant(World world, BlockPos blockPos, BlockState blockState, Random random, int i, int j) {
        AbstractTreeFeature<FeatureConfiguration> abstractTreeFeature = this.pickGiantTree(random);
        if (abstractTreeFeature == null) {
            return false;
        }

        BlockState blockState2 = Blocks.AIR.defaultState();
        world.setBlockState(blockPos.add(i, 0, j), blockState2, 4);
        world.setBlockState(blockPos.add(i + 1, 0, j), blockState2, 4);
        world.setBlockState(blockPos.add(i, 0, j + 1), blockState2, 4);
        world.setBlockState(blockPos.add(i + 1, 0, j + 1), blockState2, 4);
        if (abstractTreeFeature.place(
            world, (ChunkGenerator<? extends ChunkGeneratorSettings>)world.getChunkSource().getGenerator(), random, blockPos.add(i, 0, j), Configuration.NONE
        )) {
            return true;
        }

        world.setBlockState(blockPos.add(i, 0, j), blockState, 4);
        world.setBlockState(blockPos.add(i + 1, 0, j), blockState, 4);
        world.setBlockState(blockPos.add(i, 0, j + 1), blockState, 4);
        world.setBlockState(blockPos.add(i + 1, 0, j + 1), blockState, 4);
        return false;
    }

    public static boolean hasEnoughSaplings(BlockState blockState, World world, BlockPos blockPos, int i, int j) {
        Block block = blockState.getBlock();
        return block == world.getBlockState(blockPos.add(i, 0, j)).getBlock()
            && block == world.getBlockState(blockPos.add(i + 1, 0, j)).getBlock()
            && block == world.getBlockState(blockPos.add(i, 0, j + 1)).getBlock()
            && block == world.getBlockState(blockPos.add(i + 1, 0, j + 1)).getBlock();
    }
}

