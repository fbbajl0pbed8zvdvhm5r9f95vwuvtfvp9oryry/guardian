package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChorusFlowerBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;

public class ChorusPlantFeature extends Feature<FeatureConfiguration> {
    public boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        FeatureConfiguration featureConfiguration
    ) {
        if (worldAccess.isAir(blockPos.up()) && worldAccess.getBlockState(blockPos).getBlock() == Blocks.END_STONE) {
            ChorusFlowerBlock.generate(worldAccess, blockPos.up(), random, 8);
            return true;
        } else {
            return false;
        }
    }
}

