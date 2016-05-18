package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.MushroomBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class HugeMushroomFeature extends Feature {
    private final Block mushroom;

    public HugeMushroomFeature(Block block) {
        super(true);
        this.mushroom = block;
    }

    public HugeMushroomFeature() {
        super(false);
        this.mushroom = null;
    }

    @Override
    public boolean place(World world, Random random, BlockPos blockPos) {
        Block block = this.mushroom;
        if (block == null) {
            block = random.nextBoolean() ? Blocks.BROWN_MUSHROOM_BLOCK : Blocks.RED_MUSHROOM_BLOCK;
        }

        int i = random.nextInt(3) + 4;
        if (random.nextInt(12) == 0) {
            i *= 2;
        }

        boolean bl = true;
        if (blockPos.getY() >= 1 && blockPos.getY() + i + 1 < 256) {
            for (int j = blockPos.getY(); j <= blockPos.getY() + 1 + i; j++) {
                int k = 3;
                if (j <= blockPos.getY() + 3) {
                    k = 0;
                }

                BlockPos.Mutable mutable = new BlockPos.Mutable();

                for (int l = blockPos.getX() - k; l <= blockPos.getX() + k && bl; l++) {
                    for (int m = blockPos.getZ() - k; m <= blockPos.getZ() + k && bl; m++) {
                        if (j >= 0 && j < 256) {
                            Material material = world.getBlockState(mutable.set(l, j, m)).getMaterial();
                            if (material != Material.AIR && material != Material.LEAVES) {
                                bl = false;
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
            if (block2 != Blocks.DIRT && block2 != Blocks.GRASS && block2 != Blocks.MYCELIUM) {
                return false;
            }

            int n = blockPos.getY() + i;
            if (block == Blocks.RED_MUSHROOM_BLOCK) {
                n = blockPos.getY() + i - 3;
            }

            for (int o = n; o <= blockPos.getY() + i; o++) {
                int p = 1;
                if (o < blockPos.getY() + i) {
                    p++;
                }

                if (block == Blocks.BROWN_MUSHROOM_BLOCK) {
                    p = 3;
                }

                int q = blockPos.getX() - p;
                int r = blockPos.getX() + p;
                int s = blockPos.getZ() - p;
                int t = blockPos.getZ() + p;

                for (int u = q; u <= r; u++) {
                    for (int v = s; v <= t; v++) {
                        int w = 5;
                        if (u == q) {
                            w--;
                        } else if (u == r) {
                            w++;
                        }

                        if (v == s) {
                            w -= 3;
                        } else if (v == t) {
                            w += 3;
                        }

                        MushroomBlock.Variant variant = MushroomBlock.Variant.byId(w);
                        if (block == Blocks.BROWN_MUSHROOM_BLOCK || o < blockPos.getY() + i) {
                            if ((u == q || u == r) && (v == s || v == t)) {
                                continue;
                            }

                            if (u == blockPos.getX() - (p - 1) && v == s) {
                                variant = MushroomBlock.Variant.NORTH_WEST;
                            }

                            if (u == q && v == blockPos.getZ() - (p - 1)) {
                                variant = MushroomBlock.Variant.NORTH_WEST;
                            }

                            if (u == blockPos.getX() + (p - 1) && v == s) {
                                variant = MushroomBlock.Variant.NORTH_EAST;
                            }

                            if (u == r && v == blockPos.getZ() - (p - 1)) {
                                variant = MushroomBlock.Variant.NORTH_EAST;
                            }

                            if (u == blockPos.getX() - (p - 1) && v == t) {
                                variant = MushroomBlock.Variant.SOUTH_WEST;
                            }

                            if (u == q && v == blockPos.getZ() + (p - 1)) {
                                variant = MushroomBlock.Variant.SOUTH_WEST;
                            }

                            if (u == blockPos.getX() + (p - 1) && v == t) {
                                variant = MushroomBlock.Variant.SOUTH_EAST;
                            }

                            if (u == r && v == blockPos.getZ() + (p - 1)) {
                                variant = MushroomBlock.Variant.SOUTH_EAST;
                            }
                        }

                        if (variant == MushroomBlock.Variant.CENTER && o < blockPos.getY() + i) {
                            variant = MushroomBlock.Variant.ALL_INSIDE;
                        }

                        if (blockPos.getY() >= blockPos.getY() + i - 1 || variant != MushroomBlock.Variant.ALL_INSIDE) {
                            BlockPos blockPos2 = new BlockPos(u, o, v);
                            if (!world.getBlockState(blockPos2).isOpaque()) {
                                this.setBlockState(world, blockPos2, block.defaultState().set(MushroomBlock.VARIANT, variant));
                            }
                        }
                    }
                }
            }

            for (int x = 0; x < i; x++) {
                BlockState blockState = world.getBlockState(blockPos.up(x));
                if (!blockState.isOpaque()) {
                    this.setBlockState(world, blockPos.up(x), block.defaultState().set(MushroomBlock.VARIANT, MushroomBlock.Variant.STEM));
                }
            }

            return true;
        } else {
            return false;
        }
    }
}

