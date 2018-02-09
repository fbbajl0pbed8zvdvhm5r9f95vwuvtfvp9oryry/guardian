package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;

public class SugarcaneFeature extends Feature<FeatureConfiguration> {
    public boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        FeatureConfiguration featureConfiguration
    ) {
        int i = 0;

        for (int j = 0; j < 20; j++) {
            BlockPos blockPos2 = blockPos.add(random.nextInt(4) - random.nextInt(4), 0, random.nextInt(4) - random.nextInt(4));
            if (worldAccess.isAir(blockPos2)) {
                BlockPos blockPos3 = blockPos2.down();
                if (worldAccess.getBlockState(blockPos3.west()).getMaterial() == Material.WATER
                    || worldAccess.getBlockState(blockPos3.east()).getMaterial() == Material.WATER
                    || worldAccess.getBlockState(blockPos3.north()).getMaterial() == Material.WATER
                    || worldAccess.getBlockState(blockPos3.south()).getMaterial() == Material.WATER) {
                    int k = 2 + random.nextInt(random.nextInt(3) + 1);

                    for (int l = 0; l < k; l++) {
                        if (Blocks.REEDS.defaultState().canSurvive(worldAccess, blockPos2)) {
                            worldAccess.setBlockState(blockPos2.up(l), Blocks.REEDS.defaultState(), 2);
                            i++;
                        }
                    }
                }
            }
        }

        return i > 0;
    }
}

