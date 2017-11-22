package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BushFeature extends TreeFeature {
    private final BlockState leaves;
    private final BlockState log;

    public BushFeature(BlockState blockState, BlockState blockState2) {
        super(false);
        this.log = blockState;
        this.leaves = blockState2;
    }

    @Override
    public boolean place(World world, Random random, BlockPos blockPos) {
        for (BlockState blockState = world.getBlockState(blockPos);
            (blockState.isAir() || blockState.getMaterial() == Material.LEAVES) && blockPos.getY() > 0;
            blockState = world.getBlockState(blockPos)
        ) {
            blockPos = blockPos.down();
        }

        Block block = world.getBlockState(blockPos).getBlock();
        if (Block.isDirt(block) || block == Blocks.GRASS_BLOCK) {
            blockPos = blockPos.up();
            this.setBlockState(world, blockPos, this.log);

            for (int i = blockPos.getY(); i <= blockPos.getY() + 2; i++) {
                int j = i - blockPos.getY();
                int k = 2 - j;

                for (int l = blockPos.getX() - k; l <= blockPos.getX() + k; l++) {
                    int m = l - blockPos.getX();

                    for (int n = blockPos.getZ() - k; n <= blockPos.getZ() + k; n++) {
                        int o = n - blockPos.getZ();
                        if (Math.abs(m) != k || Math.abs(o) != k || random.nextInt(2) != 0) {
                            BlockPos blockPos2 = new BlockPos(l, i, n);
                            BlockState blockState2 = world.getBlockState(blockPos2);
                            if (blockState2.isAir() || blockState2.getMaterial() == Material.LEAVES) {
                                this.setBlockState(world, blockPos2, this.leaves);
                            }
                        }
                    }
                }
            }
        }

        return true;
    }
}

