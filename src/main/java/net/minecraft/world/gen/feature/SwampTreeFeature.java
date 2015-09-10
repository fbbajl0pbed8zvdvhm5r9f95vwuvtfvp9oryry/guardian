package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.LogBlock;
import net.minecraft.block.PlanksBlock;
import net.minecraft.block.VineBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SwampTreeFeature extends AbstractTreeFeature {
    private static final BlockState LOG = Blocks.LOG.defaultState().set(LogBlock.VARIANT, PlanksBlock.Variant.OAK);
    private static final BlockState LEAVES = Blocks.LEAVES.defaultState().set(LeavesBlock.VARIANT, PlanksBlock.Variant.OAK).set(LeavesBlock.CHECK_DECAY, false);

    public SwampTreeFeature() {
        super(false);
    }

    @Override
    public boolean place(World world, Random random, BlockPos blockPos) {
        int i = random.nextInt(4) + 5;

        while (world.getBlockState(blockPos.down()).getMaterial() == Material.WATER) {
            blockPos = blockPos.down();
        }

        boolean bl = true;
        if (blockPos.getY() >= 1 && blockPos.getY() + i + 1 <= 256) {
            for (int j = blockPos.getY(); j <= blockPos.getY() + 1 + i; j++) {
                int k = 1;
                if (j == blockPos.getY()) {
                    k = 0;
                }

                if (j >= blockPos.getY() + 1 + i - 2) {
                    k = 3;
                }

                BlockPos.Mutable mutable = new BlockPos.Mutable();

                for (int l = blockPos.getX() - k; l <= blockPos.getX() + k && bl; l++) {
                    for (int m = blockPos.getZ() - k; m <= blockPos.getZ() + k && bl; m++) {
                        if (j >= 0 && j < 256) {
                            BlockState blockState = world.getBlockState(mutable.set(l, j, m));
                            Block block = blockState.getBlock();
                            if (blockState.getMaterial() != Material.AIR && blockState.getMaterial() != Material.LEAVES) {
                                if (block != Blocks.WATER && block != Blocks.FLOWING_WATER) {
                                    bl = false;
                                } else if (j > blockPos.getY()) {
                                    bl = false;
                                }
                            }
                        } else {
                            bl = false;
                        }
                    }
                }
            }

            if (!bl) {
                return false;
            }

            Block block2 = world.getBlockState(blockPos.down()).getBlock();
            if ((block2 == Blocks.GRASS || block2 == Blocks.DIRT) && blockPos.getY() < 256 - i - 1) {
                this.placeDirt(world, blockPos.down());

                for (int n = blockPos.getY() - 3 + i; n <= blockPos.getY() + i; n++) {
                    int o = n - (blockPos.getY() + i);
                    int p = 2 - o / 2;

                    for (int q = blockPos.getX() - p; q <= blockPos.getX() + p; q++) {
                        int r = q - blockPos.getX();

                        for (int s = blockPos.getZ() - p; s <= blockPos.getZ() + p; s++) {
                            int t = s - blockPos.getZ();
                            if (Math.abs(r) != p || Math.abs(t) != p || random.nextInt(2) != 0 && o != 0) {
                                BlockPos blockPos2 = new BlockPos(q, n, s);
                                if (!world.getBlockState(blockPos2).isOpaque()) {
                                    this.setBlockState(world, blockPos2, LEAVES);
                                }
                            }
                        }
                    }
                }

                for (int u = 0; u < i; u++) {
                    BlockState blockState2 = world.getBlockState(blockPos.up(u));
                    Block block3 = blockState2.getBlock();
                    if (blockState2.getMaterial() == Material.AIR
                        || blockState2.getMaterial() == Material.LEAVES
                        || block3 == Blocks.FLOWING_WATER
                        || block3 == Blocks.WATER) {
                        this.setBlockState(world, blockPos.up(u), LOG);
                    }
                }

                for (int v = blockPos.getY() - 3 + i; v <= blockPos.getY() + i; v++) {
                    int w = v - (blockPos.getY() + i);
                    int x = 2 - w / 2;
                    BlockPos.Mutable mutable2 = new BlockPos.Mutable();

                    for (int y = blockPos.getX() - x; y <= blockPos.getX() + x; y++) {
                        for (int z = blockPos.getZ() - x; z <= blockPos.getZ() + x; z++) {
                            mutable2.set(y, v, z);
                            if (world.getBlockState(mutable2).getMaterial() == Material.LEAVES) {
                                BlockPos blockPos3 = mutable2.west();
                                BlockPos blockPos4 = mutable2.east();
                                BlockPos blockPos5 = mutable2.north();
                                BlockPos blockPos6 = mutable2.south();
                                if (random.nextInt(4) == 0 && world.getBlockState(blockPos3).getMaterial() == Material.AIR) {
                                    this.placeVines(world, blockPos3, VineBlock.EAST);
                                }

                                if (random.nextInt(4) == 0 && world.getBlockState(blockPos4).getMaterial() == Material.AIR) {
                                    this.placeVines(world, blockPos4, VineBlock.WEST);
                                }

                                if (random.nextInt(4) == 0 && world.getBlockState(blockPos5).getMaterial() == Material.AIR) {
                                    this.placeVines(world, blockPos5, VineBlock.SOUTH);
                                }

                                if (random.nextInt(4) == 0 && world.getBlockState(blockPos6).getMaterial() == Material.AIR) {
                                    this.placeVines(world, blockPos6, VineBlock.NORTH);
                                }
                            }
                        }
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

    private void placeVines(World world, BlockPos blockPos, BooleanProperty booleanProperty) {
        BlockState blockState = Blocks.VINE.defaultState().set(booleanProperty, true);
        this.setBlockState(world, blockPos, blockState);
        int i = 4;

        for (BlockPos var6 = blockPos.down(); world.getBlockState(var6).getMaterial() == Material.AIR && i > 0; i--) {
            this.setBlockState(world, var6, blockState);
            var6 = var6.down();
        }
    }
}

