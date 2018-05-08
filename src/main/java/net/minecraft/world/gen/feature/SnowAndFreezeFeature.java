package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;

public class SnowAndFreezeFeature extends Feature<FeatureConfiguration> {
    public boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        FeatureConfiguration featureConfiguration
    ) {
        for (int i = 0; i < 16; i++) {
            for (int j = 0; j < 16; j++) {
                BlockPos blockPos2 = worldAccess.getHeight(HeightMap.Type.MOTION_BLOCKING, blockPos.add(i, 0, j));
                BlockPos blockPos3 = blockPos2.down();
                Biome biome = worldAccess.getBiome(blockPos2);
                if (biome.isFreezing(worldAccess, blockPos3, false)) {
                    worldAccess.setBlockState(blockPos3, Blocks.ICE.defaultState(), 2);
                }

                if (biome.isSnowing(worldAccess, blockPos2)) {
                    worldAccess.setBlockState(blockPos2, Blocks.SNOW_LAYER.defaultState(), 2);
                }
            }
        }

        return true;
    }
}

