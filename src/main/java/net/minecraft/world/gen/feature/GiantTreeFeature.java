package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public abstract class GiantTreeFeature extends AbstractTreeFeature {
    protected final int baseHeight;
    protected final BlockState log;
    protected final BlockState leaves;
    protected int bonusHeight;

    public GiantTreeFeature(boolean bl, int i, int j, BlockState blockState, BlockState blockState2) {
        super(bl);
        this.baseHeight = i;
        this.bonusHeight = j;
        this.log = blockState;
        this.leaves = blockState2;
    }

    protected int getRandomHeight(Random random) {
        int i = random.nextInt(3) + this.baseHeight;
        if (this.bonusHeight > 1) {
            i += random.nextInt(this.bonusHeight);
        }

        return i;
    }

    private boolean canGrow(World world, BlockPos blockPos, int i) {
        boolean bl = true;
        if (blockPos.getY() >= 1 && blockPos.getY() + i + 1 <= 256) {
            for (int j = 0; j <= 1 + i; j++) {
                int k = 2;
                if (j == 0) {
                    k = 1;
                } else if (j >= 1 + i - 2) {
                    k = 2;
                }

                for (int l = -k; l <= k && bl; l++) {
                    for (int m = -k; m <= k && bl; m++) {
                        if (blockPos.getY() + j < 0 || blockPos.getY() + j >= 256 || !this.canReplace(world.getBlockState(blockPos.add(l, j, m)).getBlock())) {
                            bl = false;
                        }
                    }
                }
            }

            return bl;
        } else {
            return false;
        }
    }

    private boolean checkAndPlaceDirtUnderneath(BlockPos blockPos, World world) {
        BlockPos blockPos2 = blockPos.down();
        Block block = world.getBlockState(blockPos2).getBlock();
        if ((block == Blocks.GRASS || block == Blocks.DIRT) && blockPos.getY() >= 2) {
            this.placeDirt(world, blockPos2);
            this.placeDirt(world, blockPos2.east());
            this.placeDirt(world, blockPos2.south());
            this.placeDirt(world, blockPos2.south().east());
            return true;
        } else {
            return false;
        }
    }

    protected boolean canGrow(World world, Random random, BlockPos blockPos, int i) {
        return this.canGrow(world, blockPos, i) && this.checkAndPlaceDirtUnderneath(blockPos, world);
    }

    protected void placeLeavesRingStrict(World world, BlockPos blockPos, int i) {
        int j = i * i;

        for (int k = -i; k <= i + 1; k++) {
            for (int l = -i; l <= i + 1; l++) {
                int m = k - 1;
                int n = l - 1;
                if (k * k + l * l <= j || m * m + n * n <= j || k * k + n * n <= j || m * m + l * l <= j) {
                    BlockPos blockPos2 = blockPos.add(k, 0, l);
                    Material material = world.getBlockState(blockPos2).getBlock().getMaterial();
                    if (material == Material.AIR || material == Material.LEAVES) {
                        this.setBlockState(world, blockPos2, this.leaves);
                    }
                }
            }
        }
    }

    protected void placeLeavesRing(World world, BlockPos blockPos, int i) {
        int j = i * i;

        for (int k = -i; k <= i; k++) {
            for (int l = -i; l <= i; l++) {
                if (k * k + l * l <= j) {
                    BlockPos blockPos2 = blockPos.add(k, 0, l);
                    Material material = world.getBlockState(blockPos2).getBlock().getMaterial();
                    if (material == Material.AIR || material == Material.LEAVES) {
                        this.setBlockState(world, blockPos2, this.leaves);
                    }
                }
            }
        }
    }
}

