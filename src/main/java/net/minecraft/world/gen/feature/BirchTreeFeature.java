package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.LogBlock;
import net.minecraft.block.PlanksBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BirchTreeFeature extends AbstractTreeFeature {
    private static final BlockState LOG = Blocks.LOG.defaultState().set(LogBlock.VARIANT, PlanksBlock.Variant.BIRCH);
    private static final BlockState LEAVES = Blocks.LEAVES
        .defaultState()
        .set(LeavesBlock.VARIANT, PlanksBlock.Variant.BIRCH)
        .set(LeavesBlock.CHECK_DECAY, false);
    private boolean tall;

    public BirchTreeFeature(boolean bl, boolean bl2) {
        super(bl);
        this.tall = bl2;
    }

    @Override
    public boolean place(World world, Random random, BlockPos blockPos) {
        int i = random.nextInt(3) + 5;
        if (this.tall) {
            i += random.nextInt(7);
        }

        boolean bl = true;
        if (blockPos.getY() >= 1 && blockPos.getY() + i + 1 <= 256) {
            for (int j = blockPos.getY(); j <= blockPos.getY() + 1 + i; j++) {
                int k = 1;
                if (j == blockPos.getY()) {
                    k = 0;
                }

                if (j >= blockPos.getY() + 1 + i - 2) {
                    k = 2;
                }

                BlockPos.Mutable mutable = new BlockPos.Mutable();

                for (int l = blockPos.getX() - k; l <= blockPos.getX() + k && bl; l++) {
                    for (int m = blockPos.getZ() - k; m <= blockPos.getZ() + k && bl; m++) {
                        if (j < 0 || j >= 256) {
                            bl = false;
                        } else if (!this.canReplace(world.getBlockState(mutable.set(l, j, m)).getBlock())) {
                            bl = false;
                        }
                    }
                }
            }

            if (!bl) {
                return false;
            }

            Block block = world.getBlockState(blockPos.down()).getBlock();
            if ((block == Blocks.GRASS || block == Blocks.DIRT || block == Blocks.FARMLAND) && blockPos.getY() < 256 - i - 1) {
                this.placeDirt(world, blockPos.down());

                for (int n = blockPos.getY() - 3 + i; n <= blockPos.getY() + i; n++) {
                    int o = n - (blockPos.getY() + i);
                    int p = 1 - o / 2;

                    for (int q = blockPos.getX() - p; q <= blockPos.getX() + p; q++) {
                        int r = q - blockPos.getX();

                        for (int s = blockPos.getZ() - p; s <= blockPos.getZ() + p; s++) {
                            int t = s - blockPos.getZ();
                            if (Math.abs(r) != p || Math.abs(t) != p || random.nextInt(2) != 0 && o != 0) {
                                BlockPos blockPos2 = new BlockPos(q, n, s);
                                Block block2 = world.getBlockState(blockPos2).getBlock();
                                if (block2.getMaterial() == Material.AIR || block2.getMaterial() == Material.LEAVES) {
                                    this.setBlockState(world, blockPos2, LEAVES);
                                }
                            }
                        }
                    }
                }

                for (int u = 0; u < i; u++) {
                    Block block3 = world.getBlockState(blockPos.up(u)).getBlock();
                    if (block3.getMaterial() == Material.AIR || block3.getMaterial() == Material.LEAVES) {
                        this.setBlockState(world, blockPos.up(u), LOG);
                    }
                }

                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }
}

