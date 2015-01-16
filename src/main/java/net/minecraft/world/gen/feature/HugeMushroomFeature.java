package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.class_2195;
import net.minecraft.class_2553;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.MushroomBlock;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class HugeMushroomFeature extends Feature {
    private Block block;

    public HugeMushroomFeature(Block var1) {
        super(true);
        this.block = var1;
    }

    public HugeMushroomFeature() {
        super(false);
    }

    @Override
    public boolean generate(World var1, Random var2, BlockPos var3) {
        if (this.block == null) {
            this.block = var2.nextBoolean() ? Blocks.BROWN_MUSHROOM_BLOCK : Blocks.RED_MUSHROOM_BLOCK;
        }

        int var4 = var2.nextInt(3) + 4;
        boolean var5 = true;
        if (var3.getY() >= 1 && var3.getY() + var4 + 1 < 256) {
            for (int var6 = var3.getY(); var6 <= var3.getY() + 1 + var4; var6++) {
                byte var7 = 3;
                if (var6 <= var3.getY() + 3) {
                    var7 = 0;
                }

                class_2553 var8 = new class_2553();

                for (int var9 = var3.getX() - var7; var9 <= var3.getX() + var7 && var5; var9++) {
                    for (int var10 = var3.getZ() - var7; var10 <= var3.getZ() + var7 && var5; var10++) {
                        if (var6 >= 0 && var6 < 256) {
                            Block var11 = var1.getBlockState(var8.method_10512(var9, var6, var10)).getBlock();
                            if (var11.getMaterial() != Material.AIR && var11.getMaterial() != Material.FOLIAGE) {
                                var5 = false;
                            }
                        } else {
                            var5 = false;
                        }
                    }
                }
            }

            if (!var5) {
                return false;
            }

            Block var14 = var1.getBlockState(var3.down()).getBlock();
            if (var14 != Blocks.DIRT && var14 != Blocks.GRASS && var14 != Blocks.MYCELIUM) {
                return false;
            }

            int var15 = var3.getY() + var4;
            if (this.block == Blocks.RED_MUSHROOM_BLOCK) {
                var15 = var3.getY() + var4 - 3;
            }

            for (int var16 = var15; var16 <= var3.getY() + var4; var16++) {
                int var18 = 1;
                if (var16 < var3.getY() + var4) {
                    var18++;
                }

                if (this.block == Blocks.BROWN_MUSHROOM_BLOCK) {
                    var18 = 3;
                }

                for (int var20 = var3.getX() - var18; var20 <= var3.getX() + var18; var20++) {
                    for (int var21 = var3.getZ() - var18; var21 <= var3.getZ() + var18; var21++) {
                        class_2195 var12 = class_2195.CENTER;
                        if (var20 == var3.getX() - var18) {
                            var12 = class_2195.WEST;
                        } else if (var20 == var3.getX() + var18) {
                            var12 = class_2195.EAST;
                        }

                        if (var21 == var3.getZ() - var18) {
                            var12 = class_2195.NORTH;
                        } else if (var21 == var3.getZ() + var18) {
                            var12 = class_2195.SOUTH;
                        }

                        if (this.block == Blocks.BROWN_MUSHROOM_BLOCK || var16 < var3.getY() + var4) {
                            if ((var20 == var3.getX() - var18 || var20 == var3.getX() + var18)
                                && (var21 == var3.getZ() - var18 || var21 == var3.getZ() + var18)) {
                                continue;
                            }

                            if (var20 == var3.getX() - (var18 - 1) && var21 == var3.getZ() - var18) {
                                var12 = class_2195.NORTH_WEST;
                            }

                            if (var20 == var3.getX() - var18 && var21 == var3.getZ() - (var18 - 1)) {
                                var12 = class_2195.NORTH_WEST;
                            }

                            if (var20 == var3.getX() + (var18 - 1) && var21 == var3.getZ() - var18) {
                                var12 = class_2195.NORTH_EAST;
                            }

                            if (var20 == var3.getX() + var18 && var21 == var3.getZ() - (var18 - 1)) {
                                var12 = class_2195.NORTH_EAST;
                            }

                            if (var20 == var3.getX() - (var18 - 1) && var21 == var3.getZ() + var18) {
                                var12 = class_2195.SOUTH_WEST;
                            }

                            if (var20 == var3.getX() - var18 && var21 == var3.getZ() + (var18 - 1)) {
                                var12 = class_2195.SOUTH_WEST;
                            }

                            if (var20 == var3.getX() + (var18 - 1) && var21 == var3.getZ() + var18) {
                                var12 = class_2195.SOUTH_EAST;
                            }

                            if (var20 == var3.getX() + var18 && var21 == var3.getZ() + (var18 - 1)) {
                                var12 = class_2195.SOUTH_EAST;
                            }
                        }

                        if (var12 == class_2195.CENTER && var16 < var3.getY() + var4) {
                            var12 = class_2195.ALL_INSIDE;
                        }

                        if (var3.getY() >= var3.getY() + var4 - 1 || var12 != class_2195.ALL_INSIDE) {
                            BlockPos var13 = new BlockPos(var20, var16, var21);
                            if (!var1.getBlockState(var13).getBlock().isFullBlock()) {
                                this.setBlockStateWithoutUpdatingNeighbors(var1, var13, this.block.getDefaultState().with(MushroomBlock.VARIANT, var12));
                            }
                        }
                    }
                }
            }

            for (int var17 = 0; var17 < var4; var17++) {
                Block var19 = var1.getBlockState(var3.up(var17)).getBlock();
                if (!var19.isFullBlock()) {
                    this.setBlockStateWithoutUpdatingNeighbors(var1, var3.up(var17), this.block.getDefaultState().with(MushroomBlock.VARIANT, class_2195.STEM));
                }
            }

            return true;
        } else {
            return false;
        }
    }
}

