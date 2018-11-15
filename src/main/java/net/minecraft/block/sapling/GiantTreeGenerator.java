package net.minecraft.block.sapling;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.FlowerConfiguration;

public abstract class GiantTreeGenerator extends TreeGenerator {
    @Override
    public boolean grow(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState, Random random) {
        for (int i = 0; i >= -1; i--) {
            for (int j = 0; j >= -1; j--) {
                if (hasEnoughSaplings(blockState, worldAccess, blockPos, i, j)) {
                    return this.growGiant(worldAccess, blockPos, blockState, random, i, j);
                }
            }
        }

        return super.grow(worldAccess, blockPos, blockState, random);
    }

    @Nullable
    protected abstract AbstractTreeFeature<FlowerConfiguration> pickGiantTree(Random random);

    public boolean growGiant(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState, Random random, int i, int j) {
        AbstractTreeFeature<FlowerConfiguration> abstractTreeFeature = this.pickGiantTree(random);
        if (abstractTreeFeature == null) {
            return false;
        }

        BlockState blockState2 = Blocks.AIR.defaultState();
        worldAccess.setBlockState(blockPos.add(i, 0, j), blockState2, 4);
        worldAccess.setBlockState(blockPos.add(i + 1, 0, j), blockState2, 4);
        worldAccess.setBlockState(blockPos.add(i, 0, j + 1), blockState2, 4);
        worldAccess.setBlockState(blockPos.add(i + 1, 0, j + 1), blockState2, 4);
        if (abstractTreeFeature.place(
            worldAccess,
            (AbstractChunkGenerator<? extends BaseChunkGeneratorSettings>)worldAccess.getChunkSource().getGenerator(),
            random,
            blockPos.add(i, 0, j),
            Configuration.NONE
        )) {
            return true;
        }

        worldAccess.setBlockState(blockPos.add(i, 0, j), blockState, 4);
        worldAccess.setBlockState(blockPos.add(i + 1, 0, j), blockState, 4);
        worldAccess.setBlockState(blockPos.add(i, 0, j + 1), blockState, 4);
        worldAccess.setBlockState(blockPos.add(i + 1, 0, j + 1), blockState, 4);
        return false;
    }

    public static boolean hasEnoughSaplings(BlockState blockState, BlockView blockView, BlockPos blockPos, int i, int j) {
        Block block = blockState.getBlock();
        return block == blockView.getBlockState(blockPos.add(i, 0, j)).getBlock()
            && block == blockView.getBlockState(blockPos.add(i + 1, 0, j)).getBlock()
            && block == blockView.getBlockState(blockPos.add(i, 0, j + 1)).getBlock()
            && block == blockView.getBlockState(blockPos.add(i + 1, 0, j + 1)).getBlock();
    }
}

