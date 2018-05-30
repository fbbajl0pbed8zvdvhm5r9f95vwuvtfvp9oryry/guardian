package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.PodzolBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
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
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        BlockPos.Mutable mutable2 = new BlockPos.Mutable();

        for (int i = 0; i < 16; i++) {
            for (int j = 0; j < 16; j++) {
                int k = blockPos.getX() + i;
                int l = blockPos.getZ() + j;
                int m = worldAccess.getHeight(HeightMap.Type.MOTION_BLOCKING, k, l);
                mutable.set(k, m, l);
                mutable2.set(mutable).move(Direction.DOWN, 1);
                Biome biome = worldAccess.getBiome(mutable);
                if (biome.isFreezing(worldAccess, mutable2, false)) {
                    worldAccess.setBlockState(mutable2, Blocks.ICE.defaultState(), 2);
                }

                if (biome.isSnowing(worldAccess, mutable)) {
                    worldAccess.setBlockState(mutable, Blocks.SNOW_LAYER.defaultState(), 2);
                    BlockState blockState = worldAccess.getBlockState(mutable2);
                    if (blockState.has(PodzolBlock.SNOWY)) {
                        worldAccess.setBlockState(mutable2, blockState.set(PodzolBlock.SNOWY, true), 2);
                    }
                }
            }
        }

        return true;
    }
}

