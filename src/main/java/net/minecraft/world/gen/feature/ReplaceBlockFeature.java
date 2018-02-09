package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;

public class ReplaceBlockFeature extends Feature<ReplaceBlockConfiguration> {
    public boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        ReplaceBlockConfiguration replaceBlockConfiguration
    ) {
        if (replaceBlockConfiguration.replacePredicate.test(worldAccess.getBlockState(blockPos))) {
            worldAccess.setBlockState(blockPos, replaceBlockConfiguration.state, 2);
        }

        return true;
    }
}

