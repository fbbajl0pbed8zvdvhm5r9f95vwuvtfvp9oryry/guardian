package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.AbstractLeavesBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.CocoaBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.LogBlock;
import net.minecraft.block.PlanksBlock;
import net.minecraft.block.VineBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class TreeFeature extends AbstractTreeFeature {
    private static final BlockState DEFAULT_LOG = Blocks.LOG.defaultState().set(LogBlock.VARIANT, PlanksBlock.Variant.OAK);
    private static final BlockState DEFAULT_LEAVES = Blocks.LEAVES
        .defaultState()
        .set(LeavesBlock.VARIANT, PlanksBlock.Variant.OAK)
        .set(AbstractLeavesBlock.CHECK_DECAY, false);
    private final int baseHeight;
    private final boolean placeVines;
    private final BlockState log;
    private final BlockState leaves;

    public TreeFeature(boolean bl) {
        this(bl, 4, DEFAULT_LOG, DEFAULT_LEAVES, false);
    }

    public TreeFeature(boolean bl, int i, BlockState blockState, BlockState blockState2, boolean bl2) {
        super(bl);
        this.baseHeight = i;
        this.log = blockState;
        this.leaves = blockState2;
        this.placeVines = bl2;
    }

    @Override
    public boolean place(World world, Random random, BlockPos blockPos) {
        int i = random.nextInt(3) + this.baseHeight;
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
                int n = 3;
                int o = 0;

                for (int p = blockPos.getY() - n + i; p <= blockPos.getY() + i; p++) {
                    int q = p - (blockPos.getY() + i);
                    int r = o + 1 - q / 2;

                    for (int s = blockPos.getX() - r; s <= blockPos.getX() + r; s++) {
                        int t = s - blockPos.getX();

                        for (int u = blockPos.getZ() - r; u <= blockPos.getZ() + r; u++) {
                            int v = u - blockPos.getZ();
                            if (Math.abs(t) != r || Math.abs(v) != r || random.nextInt(2) != 0 && q != 0) {
                                BlockPos blockPos2 = new BlockPos(s, p, u);
                                Block block2 = world.getBlockState(blockPos2).getBlock();
                                if (block2.getMaterial() == Material.AIR
                                    || block2.getMaterial() == Material.LEAVES
                                    || block2.getMaterial() == Material.REPLACEABLE_PLANT) {
                                    this.setBlockState(world, blockPos2, this.leaves);
                                }
                            }
                        }
                    }
                }

                for (int w = 0; w < i; w++) {
                    Block block3 = world.getBlockState(blockPos.up(w)).getBlock();
                    if (block3.getMaterial() == Material.AIR || block3.getMaterial() == Material.LEAVES || block3.getMaterial() == Material.REPLACEABLE_PLANT) {
                        this.setBlockState(world, blockPos.up(w), this.log);
                        if (this.placeVines && w > 0) {
                            if (random.nextInt(3) > 0 && world.isAir(blockPos.add(-1, w, 0))) {
                                this.placeVine(world, blockPos.add(-1, w, 0), VineBlock.EAST);
                            }

                            if (random.nextInt(3) > 0 && world.isAir(blockPos.add(1, w, 0))) {
                                this.placeVine(world, blockPos.add(1, w, 0), VineBlock.WEST);
                            }

                            if (random.nextInt(3) > 0 && world.isAir(blockPos.add(0, w, -1))) {
                                this.placeVine(world, blockPos.add(0, w, -1), VineBlock.SOUTH);
                            }

                            if (random.nextInt(3) > 0 && world.isAir(blockPos.add(0, w, 1))) {
                                this.placeVine(world, blockPos.add(0, w, 1), VineBlock.NORTH);
                            }
                        }
                    }
                }

                if (this.placeVines) {
                    for (int x = blockPos.getY() - 3 + i; x <= blockPos.getY() + i; x++) {
                        int y = x - (blockPos.getY() + i);
                        int z = 2 - y / 2;
                        BlockPos.Mutable mutable2 = new BlockPos.Mutable();

                        for (int ab = blockPos.getX() - z; ab <= blockPos.getX() + z; ab++) {
                            for (int bb = blockPos.getZ() - z; bb <= blockPos.getZ() + z; bb++) {
                                mutable2.set(ab, x, bb);
                                if (world.getBlockState(mutable2).getBlock().getMaterial() == Material.LEAVES) {
                                    BlockPos blockPos3 = mutable2.west();
                                    BlockPos blockPos4 = mutable2.east();
                                    BlockPos blockPos5 = mutable2.north();
                                    BlockPos blockPos6 = mutable2.south();
                                    if (random.nextInt(4) == 0 && world.getBlockState(blockPos3).getBlock().getMaterial() == Material.AIR) {
                                        this.placeVines(world, blockPos3, VineBlock.EAST);
                                    }

                                    if (random.nextInt(4) == 0 && world.getBlockState(blockPos4).getBlock().getMaterial() == Material.AIR) {
                                        this.placeVines(world, blockPos4, VineBlock.WEST);
                                    }

                                    if (random.nextInt(4) == 0 && world.getBlockState(blockPos5).getBlock().getMaterial() == Material.AIR) {
                                        this.placeVines(world, blockPos5, VineBlock.SOUTH);
                                    }

                                    if (random.nextInt(4) == 0 && world.getBlockState(blockPos6).getBlock().getMaterial() == Material.AIR) {
                                        this.placeVines(world, blockPos6, VineBlock.NORTH);
                                    }
                                }
                            }
                        }
                    }

                    if (random.nextInt(5) == 0 && i > 5) {
                        for (int cb = 0; cb < 2; cb++) {
                            for (Direction direction : Direction.Plane.HORIZONTAL) {
                                if (random.nextInt(4 - cb) == 0) {
                                    Direction direction2 = direction.getOpposite();
                                    this.placeCocoa(
                                        world, random.nextInt(3), blockPos.add(direction2.getOffsetX(), i - 5 + cb, direction2.getOffsetZ()), direction
                                    );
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

    private void placeCocoa(World world, int i, BlockPos blockPos, Direction direction) {
        this.setBlockState(world, blockPos, Blocks.COCOA.defaultState().set(CocoaBlock.AGE, i).set(CocoaBlock.FACING, direction));
    }

    private void placeVine(World world, BlockPos blockPos, BooleanProperty booleanProperty) {
        this.setBlockState(world, blockPos, Blocks.VINE.defaultState().set(booleanProperty, true));
    }

    private void placeVines(World world, BlockPos blockPos, BooleanProperty booleanProperty) {
        this.placeVine(world, blockPos, booleanProperty);
        int i = 4;

        for (BlockPos var5 = blockPos.down(); world.getBlockState(var5).getBlock().getMaterial() == Material.AIR && i > 0; i--) {
            this.placeVine(world, var5, booleanProperty);
            var5 = var5.down();
        }
    }
}

