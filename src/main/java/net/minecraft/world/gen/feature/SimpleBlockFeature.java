package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;

public class SimpleBlockFeature extends Feature<SimpleBlockConfiguration> {
    public boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        SimpleBlockConfiguration simpleBlockConfiguration
    ) {
        if (simpleBlockConfiguration.placeOn.contains(worldAccess.getBlockState(blockPos.down()))
            && simpleBlockConfiguration.placeIn.contains(worldAccess.getBlockState(blockPos))
            && simpleBlockConfiguration.placeUnder.contains(worldAccess.getBlockState(blockPos.up()))) {
            worldAccess.setBlockState(blockPos, simpleBlockConfiguration.state, 2);
            return true;
        } else {
            return false;
        }
    }
}

