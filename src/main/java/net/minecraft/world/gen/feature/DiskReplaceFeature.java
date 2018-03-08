package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.fluid.Fluids;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;

public class DiskReplaceFeature extends Feature<DiskConfiguration> {
    public boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        DiskConfiguration diskConfiguration
    ) {
        if (worldAccess.getBlockState(blockPos).getFluidState().getFluid() != Fluids.EMPTY) {
            return false;
        }

        int i = 0;
        int j = random.nextInt(diskConfiguration.radius - 2) + 2;

        for (int k = blockPos.getX() - j; k <= blockPos.getX() + j; k++) {
            for (int l = blockPos.getZ() - j; l <= blockPos.getZ() + j; l++) {
                int m = k - blockPos.getX();
                int n = l - blockPos.getZ();
                if (m * m + n * n <= j * j) {
                    for (int o = blockPos.getY() - diskConfiguration.height; o <= blockPos.getY() + diskConfiguration.height; o++) {
                        BlockPos blockPos2 = new BlockPos(k, o, l);
                        Block block = worldAccess.getBlockState(blockPos2).getBlock();
                        if (diskConfiguration.targets.contains(block)) {
                            worldAccess.setBlockState(blockPos2, diskConfiguration.block.defaultState(), 2);
                            i++;
                        }
                    }
                }
            }
        }

        return i > 0;
    }
}

