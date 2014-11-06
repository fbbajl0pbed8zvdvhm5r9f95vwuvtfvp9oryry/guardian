package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.class_2553;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class HugeMushroomFeature extends Feature {
    private int field_22398 = -1;

    public HugeMushroomFeature(int var1) {
        super(true);
        this.field_22398 = var1;
    }

    public HugeMushroomFeature() {
        super(false);
    }

    @Override
    public boolean generate(World var1, Random var2, BlockPos var3) {
        int var4 = var2.nextInt(2);
        if (this.field_22398 >= 0) {
            var4 = this.field_22398;
        }

        int var5 = var2.nextInt(3) + 4;
        boolean var6 = true;
        if (var3.getY() >= 1 && var3.getY() + var5 + 1 < 256) {
            for (int var7 = var3.getY(); var7 <= var3.getY() + 1 + var5; var7++) {
                byte var8 = 3;
                if (var7 <= var3.getY() + 3) {
                    var8 = 0;
                }

                class_2553 var9 = new class_2553();

                for (int var10 = var3.getX() - var8; var10 <= var3.getX() + var8 && var6; var10++) {
                    for (int var11 = var3.getZ() - var8; var11 <= var3.getZ() + var8 && var6; var11++) {
                        if (var7 >= 0 && var7 < 256) {
                            Block var12 = var1.getBlockState(var9.method_10512(var10, var7, var11)).getBlock();
                            if (var12.getMaterial() != Material.AIR && var12.getMaterial() != Material.FOLIAGE) {
                                var6 = false;
                            }
                        } else {
                            var6 = false;
                        }
                    }
                }
            }

            if (!var6) {
                return false;
            }

            Block var15 = var1.getBlockState(var3.down()).getBlock();
            if (var15 != Blocks.DIRT && var15 != Blocks.GRASS && var15 != Blocks.MYCELIUM) {
                return false;
            }

            int var16 = var3.getY() + var5;
            if (var4 == 1) {
                var16 = var3.getY() + var5 - 3;
            }

            for (int var17 = var16; var17 <= var3.getY() + var5; var17++) {
                int var19 = 1;
                if (var17 < var3.getY() + var5) {
                    var19++;
                }

                if (var4 == 0) {
                    var19 = 3;
                }

                for (int var21 = var3.getX() - var19; var21 <= var3.getX() + var19; var21++) {
                    for (int var22 = var3.getZ() - var19; var22 <= var3.getZ() + var19; var22++) {
                        int var13 = 5;
                        if (var21 == var3.getX() - var19) {
                            var13--;
                        }

                        if (var21 == var3.getX() + var19) {
                            var13++;
                        }

                        if (var22 == var3.getZ() - var19) {
                            var13 -= 3;
                        }

                        if (var22 == var3.getZ() + var19) {
                            var13 += 3;
                        }

                        if (var4 == 0 || var17 < var3.getY() + var5) {
                            if ((var21 == var3.getX() - var19 || var21 == var3.getX() + var19)
                                && (var22 == var3.getZ() - var19 || var22 == var3.getZ() + var19)) {
                                continue;
                            }

                            if (var21 == var3.getX() - (var19 - 1) && var22 == var3.getZ() - var19) {
                                var13 = 1;
                            }

                            if (var21 == var3.getX() - var19 && var22 == var3.getZ() - (var19 - 1)) {
                                var13 = 1;
                            }

                            if (var21 == var3.getX() + (var19 - 1) && var22 == var3.getZ() - var19) {
                                var13 = 3;
                            }

                            if (var21 == var3.getX() + var19 && var22 == var3.getZ() - (var19 - 1)) {
                                var13 = 3;
                            }

                            if (var21 == var3.getX() - (var19 - 1) && var22 == var3.getZ() + var19) {
                                var13 = 7;
                            }

                            if (var21 == var3.getX() - var19 && var22 == var3.getZ() + (var19 - 1)) {
                                var13 = 7;
                            }

                            if (var21 == var3.getX() + (var19 - 1) && var22 == var3.getZ() + var19) {
                                var13 = 9;
                            }

                            if (var21 == var3.getX() + var19 && var22 == var3.getZ() + (var19 - 1)) {
                                var13 = 9;
                            }
                        }

                        if (var13 == 5 && var17 < var3.getY() + var5) {
                            var13 = 0;
                        }

                        if (var13 != 0 || var3.getY() >= var3.getY() + var5 - 1) {
                            BlockPos var14 = new BlockPos(var21, var17, var22);
                            if (!var1.getBlockState(var14).getBlock().isFullBlock()) {
                                this.method_21822(var1, var14, Block.getById(Block.getIdByBlock(Blocks.BROWN_MUSHROOM_BLOCK) + var4), var13);
                            }
                        }
                    }
                }
            }

            for (int var18 = 0; var18 < var5; var18++) {
                Block var20 = var1.getBlockState(var3.up(var18)).getBlock();
                if (!var20.isFullBlock()) {
                    this.method_21822(var1, var3.up(var18), Block.getById(Block.getIdByBlock(Blocks.BROWN_MUSHROOM_BLOCK) + var4), 10);
                }
            }

            return true;
        } else {
            return false;
        }
    }
}

