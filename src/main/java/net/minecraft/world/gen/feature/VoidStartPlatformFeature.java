package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class VoidStartPlatformFeature extends Feature<FlowerConfiguration> {
    public VoidStartPlatformFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        FlowerConfiguration flowerConfiguration
    ) {
        BlockPos blockPos2 = worldAccess.getSpawnPoint();
        int i = 16;
        double d = blockPos2.squaredDistanceTo(blockPos.add(8, blockPos2.getY(), 8));
        if (d > 1024.0) {
            return true;
        }

        BlockPos blockPos3 = new BlockPos(blockPos2.getX() - 16, Math.max(blockPos2.getY(), 4) - 1, blockPos2.getZ() - 16);
        BlockPos blockPos4 = new BlockPos(blockPos2.getX() + 16, Math.max(blockPos2.getY(), 4) - 1, blockPos2.getZ() + 16);
        BlockPos.Mutable mutable = new BlockPos.Mutable(blockPos3);

        for (int j = blockPos.getZ(); j < blockPos.getZ() + 16; j++) {
            for (int k = blockPos.getX(); k < blockPos.getX() + 16; k++) {
                if (j >= blockPos3.getZ() && j <= blockPos4.getZ() && k >= blockPos3.getX() && k <= blockPos4.getX()) {
                    mutable.set(k, mutable.getY(), j);
                    if (blockPos2.getX() == k && blockPos2.getZ() == j) {
                        worldAccess.setBlockState(mutable, Blocks.COBBLESTONE.defaultState(), 2);
                    } else {
                        worldAccess.setBlockState(mutable, Blocks.STONE.defaultState(), 2);
                    }
                }
            }
        }

        return true;
    }
}

