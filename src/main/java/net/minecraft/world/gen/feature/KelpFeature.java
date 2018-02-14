package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.KelpBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.unmapped.C_16046960;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;

public class KelpFeature extends Feature<C_16046960> {
    public boolean place(
        WorldAccess worldAccess, ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator, Random random, BlockPos blockPos, C_16046960 c_16046960
    ) {
        int i = 0;

        for (int j = 0; j < c_16046960.f_60007271; j++) {
            int k = random.nextInt(8) - random.nextInt(8);
            int l = random.nextInt(8) - random.nextInt(8);
            int m = worldAccess.getHeight(HeightMap.Type.SOLID, blockPos.getX() + k, blockPos.getZ() + l) + 1;
            BlockPos blockPos2 = new BlockPos(blockPos.getX() + k, m, blockPos.getZ() + l);
            if (worldAccess.getBlockState(blockPos2) == Blocks.WATER.defaultState()) {
                BlockState blockState = Blocks.KELP_PLANT.defaultState();
                BlockState blockState2 = Blocks.KELP.defaultState();
                int n = 2 + random.nextInt(7);

                for (int o = 0; o < n; o++) {
                    if (worldAccess.getBlockState(blockPos2) == Blocks.WATER.defaultState()
                        && worldAccess.getBlockState(blockPos2.up()) == Blocks.WATER.defaultState()
                        && blockState2.canSurvive(worldAccess, blockPos2)) {
                        if (o == n - 1) {
                            worldAccess.setBlockState(blockPos2, blockState.set(KelpBlock.AGE, random.nextInt(20)), 2);
                        } else {
                            worldAccess.setBlockState(blockPos2, blockState2, 2);
                        }
                    } else if (o > 0) {
                        worldAccess.setBlockState(blockPos2.add(0, -1, 0), blockState.set(KelpBlock.AGE, random.nextInt(20)), 2);
                        break;
                    }

                    blockPos2 = blockPos2.add(0, 1, 0);
                    i++;
                }
            }
        }

        return i > 0;
    }
}

