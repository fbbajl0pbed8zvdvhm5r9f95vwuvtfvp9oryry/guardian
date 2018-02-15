package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.BushBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;

public class SeaGrassFeature extends Feature<SeaGrassConfiguration> {
    public boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        SeaGrassConfiguration seaGrassConfiguration
    ) {
        int i = 0;

        for (int j = 0; j < seaGrassConfiguration.count; j++) {
            int k = random.nextInt(8) - random.nextInt(8);
            int l = random.nextInt(8) - random.nextInt(8);
            int m = worldAccess.getHeight(HeightMap.Type.SOLID, blockPos.getX() + k, blockPos.getZ() + l) + 1;
            BlockPos blockPos2 = new BlockPos(blockPos.getX() + k, m, blockPos.getZ() + l);
            if (worldAccess.getBlockState(blockPos2).getBlock() == Blocks.WATER) {
                boolean bl = random.nextDouble() < seaGrassConfiguration.tallProbability;
                BlockState blockState = bl ? Blocks.TALL_SEAGRASS.defaultState() : Blocks.SEA_GRASS.defaultState();
                if (blockState.canSurvive(worldAccess, blockPos2)) {
                    if (bl) {
                        BlockState blockState2 = blockState.set(BushBlock.HALF, BushBlock.Half.UPPER);
                        BlockPos blockPos3 = blockPos2.up();
                        Block block = worldAccess.getBlockState(blockPos3.up()).getBlock();
                        if (worldAccess.getBlockState(blockPos3).getBlock() == Blocks.WATER && (block == Blocks.WATER || block == Blocks.FLOWING_WATER)) {
                            worldAccess.setBlockState(blockPos2, blockState, 2);
                            worldAccess.setBlockState(blockPos3, blockState2, 2);
                        }
                    } else {
                        worldAccess.setBlockState(blockPos2, blockState, 2);
                    }

                    i++;
                }
            }
        }

        return i > 0;
    }
}

