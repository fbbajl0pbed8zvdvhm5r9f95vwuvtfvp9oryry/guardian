package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockPatchFeature extends Feature {
    private final Block block;
    private final int size;

    public BlockPatchFeature(Block block, int i) {
        this.block = block;
        this.size = i;
    }

    @Override
    public boolean place(World world, Random random, BlockPos blockPos) {
        if (world.getBlockState(blockPos).getMaterial() != Material.WATER) {
            return false;
        }

        int i = random.nextInt(this.size - 2) + 2;
        int j = 2;

        for (int k = blockPos.getX() - i; k <= blockPos.getX() + i; k++) {
            for (int l = blockPos.getZ() - i; l <= blockPos.getZ() + i; l++) {
                int m = k - blockPos.getX();
                int n = l - blockPos.getZ();
                if (m * m + n * n <= i * i) {
                    for (int o = blockPos.getY() - 2; o <= blockPos.getY() + 2; o++) {
                        BlockPos blockPos2 = new BlockPos(k, o, l);
                        Block block = world.getBlockState(blockPos2).getBlock();
                        if (Block.isDirt(block) || block == Blocks.GRASS_BLOCK) {
                            world.setBlockState(blockPos2, this.block.defaultState(), 2);
                        }
                    }
                }
            }
        }

        return true;
    }
}

