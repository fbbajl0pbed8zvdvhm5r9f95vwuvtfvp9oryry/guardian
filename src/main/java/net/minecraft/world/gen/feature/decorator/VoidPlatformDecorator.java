package net.minecraft.world.gen.feature.decorator;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

public class VoidPlatformDecorator extends FeatureDecorator {
    @Override
    public void decorate(World world, Random random, Biome biome, BlockPos blockPos) {
        BlockPos blockPos2 = world.getSpawnPoint();
        int i = 16;
        double d = blockPos2.squaredDistanceTo(blockPos.add(8, blockPos2.getY(), 8));
        if (!(d > 1024.0)) {
            BlockPos blockPos3 = new BlockPos(blockPos2.getX() - 16, blockPos2.getY() - 1, blockPos2.getZ() - 16);
            BlockPos blockPos4 = new BlockPos(blockPos2.getX() + 16, blockPos2.getY() - 1, blockPos2.getZ() + 16);
            BlockPos.Mutable mutable = new BlockPos.Mutable(blockPos3);

            for (int j = blockPos.getZ(); j < blockPos.getZ() + 16; j++) {
                for (int k = blockPos.getX(); k < blockPos.getX() + 16; k++) {
                    if (j >= blockPos3.getZ() && j <= blockPos4.getZ() && k >= blockPos3.getX() && k <= blockPos4.getX()) {
                        mutable.set(k, mutable.getY(), j);
                        if (blockPos2.getX() == k && blockPos2.getZ() == j) {
                            world.setBlockState(mutable, Blocks.COBBLESTONE.defaultState(), 2);
                        } else {
                            world.setBlockState(mutable, Blocks.STONE.defaultState(), 2);
                        }
                    }
                }
            }
        }
    }
}

