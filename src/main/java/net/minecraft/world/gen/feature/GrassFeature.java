package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;

public class GrassFeature extends Feature<GrassConfiguration> {
    public boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        GrassConfiguration grassConfiguration
    ) {
        for (BlockState blockState = worldAccess.getBlockState(blockPos);
            (blockState.isAir() || blockState.getMaterial() == Material.LEAVES) && blockPos.getY() > 0;
            blockState = worldAccess.getBlockState(blockPos)
        ) {
            blockPos = blockPos.down();
        }

        int i = 0;

        for (int j = 0; j < 128; j++) {
            BlockPos blockPos2 = blockPos.add(
                random.nextInt(8) - random.nextInt(8), random.nextInt(4) - random.nextInt(4), random.nextInt(8) - random.nextInt(8)
            );
            if (worldAccess.isAir(blockPos2) && grassConfiguration.state.canSurvive(worldAccess, blockPos2)) {
                worldAccess.setBlockState(blockPos2, grassConfiguration.state, 2);
                i++;
            }
        }

        return i > 0;
    }
}

