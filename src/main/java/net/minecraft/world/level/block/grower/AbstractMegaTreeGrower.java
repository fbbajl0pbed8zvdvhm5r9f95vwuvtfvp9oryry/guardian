package net.minecraft.world.level.block.grower;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;

public abstract class AbstractMegaTreeGrower extends AbstractTreeGrower {
    @Override
    public boolean growTree(ServerLevel level, ChunkGenerator chunkGenerator, BlockPos pos, BlockState state, Random rand) {
        for (int i = 0; i >= -1; i--) {
            for (int j = 0; j >= -1; j--) {
                if (isTwoByTwoSapling(state, level, pos, i, j)) {
                    return this.placeMega(level, chunkGenerator, pos, state, rand, i, j);
                }
            }
        }

        return super.growTree(level, chunkGenerator, pos, state, rand);
    }

    /**
     * @return a {@link net.minecraft.world.level.levelgen.feature.ConfiguredFeature} of the huge variant of this tree
     */
    @Nullable
    protected abstract ConfiguredFeature<TreeConfiguration, ?> getConfiguredMegaFeature(Random random);

    public boolean placeMega(ServerLevel level, ChunkGenerator chunkGenerator, BlockPos pos, BlockState state, Random random, int branchX, int branchY) {
        ConfiguredFeature<TreeConfiguration, ?> configuredFeature = this.getConfiguredMegaFeature(random);
        if (configuredFeature == null) {
            return false;
        }

        configuredFeature.config.setFromSapling();
        BlockState blockState = Blocks.AIR.defaultBlockState();
        level.setBlock(pos.offset(branchX, 0, branchY), blockState, 4);
        level.setBlock(pos.offset(branchX + 1, 0, branchY), blockState, 4);
        level.setBlock(pos.offset(branchX, 0, branchY + 1), blockState, 4);
        level.setBlock(pos.offset(branchX + 1, 0, branchY + 1), blockState, 4);
        if (configuredFeature.place(level, chunkGenerator, random, pos.offset(branchX, 0, branchY))) {
            return true;
        }

        level.setBlock(pos.offset(branchX, 0, branchY), state, 4);
        level.setBlock(pos.offset(branchX + 1, 0, branchY), state, 4);
        level.setBlock(pos.offset(branchX, 0, branchY + 1), state, 4);
        level.setBlock(pos.offset(branchX + 1, 0, branchY + 1), state, 4);
        return false;
    }

    public static boolean isTwoByTwoSapling(BlockState blockUnder, BlockGetter level, BlockPos pos, int xOffset, int zOffset) {
        Block block = blockUnder.getBlock();
        return block == level.getBlockState(pos.offset(xOffset, 0, zOffset)).getBlock()
            && block == level.getBlockState(pos.offset(xOffset + 1, 0, zOffset)).getBlock()
            && block == level.getBlockState(pos.offset(xOffset, 0, zOffset + 1)).getBlock()
            && block == level.getBlockState(pos.offset(xOffset + 1, 0, zOffset + 1)).getBlock();
    }
}

