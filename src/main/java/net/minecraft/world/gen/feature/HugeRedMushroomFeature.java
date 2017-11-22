package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.MushroomBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class HugeRedMushroomFeature extends Feature {
    public HugeRedMushroomFeature(boolean bl) {
        super(bl);
    }

    @Override
    public boolean place(World world, Random random, BlockPos blockPos) {
        int i = random.nextInt(3) + 4;
        if (random.nextInt(12) == 0) {
            i *= 2;
        }

        int j = blockPos.getY();
        if (j >= 1 && j + i + 1 < 256) {
            Block block = world.getBlockState(blockPos.down()).getBlock();
            if (!Block.isDirt(block) && block != Blocks.GRASS_BLOCK && block != Blocks.MYCELIUM) {
                return false;
            }

            BlockPos.Mutable mutable = new BlockPos.Mutable();

            for (int k = 0; k <= i; k++) {
                int l = 0;
                if (k < i && k >= i - 3) {
                    l = 2;
                } else if (k == i) {
                    l = 1;
                }

                for (int m = -l; m <= l; m++) {
                    for (int n = -l; n <= l; n++) {
                        BlockState blockState = world.getBlockState(mutable.set(blockPos).move(m, k, n));
                        if (!blockState.isAir() && blockState.getMaterial() != Material.LEAVES) {
                            return false;
                        }
                    }
                }
            }

            BlockState blockState2 = Blocks.RED_MUSHROOM_BLOCK.defaultState().set(MushroomBlock.DOWN, false);

            for (int o = i - 3; o <= i; o++) {
                int p = o < i ? 2 : 1;

                for (int q = -p; q <= p; q++) {
                    for (int r = -p; r <= p; r++) {
                        boolean bl = q == -p;
                        boolean bl2 = q == p;
                        boolean bl3 = r == -p;
                        boolean bl4 = r == p;
                        boolean bl5 = bl || bl2;
                        boolean bl6 = bl3 || bl4;
                        if (o >= i || bl5 != bl6) {
                            mutable.set(blockPos).move(q, o, r);
                            if (!world.getBlockState(mutable).isOpaque()) {
                                boolean bl7 = o >= i - 1;
                                boolean bl8 = bl || bl6 && q == 1 - p;
                                boolean bl9 = bl2 || bl6 && q == p - 1;
                                boolean bl10 = bl3 || bl5 && r == 1 - p;
                                boolean bl11 = bl4 || bl5 && r == p - 1;
                                this.setBlockState(
                                    world,
                                    mutable,
                                    blockState2.set(MushroomBlock.UP, bl7)
                                        .set(MushroomBlock.WEST, bl8)
                                        .set(MushroomBlock.EAST, bl9)
                                        .set(MushroomBlock.NORTH, bl10)
                                        .set(MushroomBlock.SOUTH, bl11)
                                );
                            }
                        }
                    }
                }
            }

            BlockState blockState3 = Blocks.MUSHROOM_STEM.defaultState().set(MushroomBlock.UP, false).set(MushroomBlock.DOWN, false);

            for (int s = 0; s < i; s++) {
                mutable.set(blockPos).move(Direction.UP, s);
                if (!world.getBlockState(mutable).isOpaque()) {
                    this.setBlockState(world, mutable, blockState3);
                }
            }

            return true;
        } else {
            return false;
        }
    }
}

