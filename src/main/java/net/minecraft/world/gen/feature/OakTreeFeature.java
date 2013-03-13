package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

public class OakTreeFeature extends Feature {
    @Override
    public boolean method_4028(World var1, Random var2, int var3, int var4, int var5) {
        int var6 = var2.nextInt(4) + 5;

        while (var1.getMaterial(var3, var4 - 1, var5) == Material.WATER) {
            var4--;
        }

        boolean var7 = true;
        if (var4 >= 1 && var4 + var6 + 1 <= 128) {
            for (int var8 = var4; var8 <= var4 + 1 + var6; var8++) {
                byte var9 = 1;
                if (var8 == var4) {
                    var9 = 0;
                }

                if (var8 >= var4 + 1 + var6 - 2) {
                    var9 = 3;
                }

                for (int var10 = var3 - var9; var10 <= var3 + var9 && var7; var10++) {
                    for (int var11 = var5 - var9; var11 <= var5 + var9 && var7; var11++) {
                        if (var8 >= 0 && var8 < 128) {
                            int var12 = var1.getBlock(var10, var8, var11);
                            if (var12 != 0 && var12 != Block.LEAVES.id) {
                                if (var12 != Block.WATER.id && var12 != Block.FLOWING_WATER.id) {
                                    var7 = false;
                                } else if (var8 > var4) {
                                    var7 = false;
                                }
                            }
                        } else {
                            var7 = false;
                        }
                    }
                }
            }

            if (!var7) {
                return false;
            }

            int var16 = var1.getBlock(var3, var4 - 1, var5);
            if ((var16 == Block.GRASS_BLOCK.id || var16 == Block.DIRT.id) && var4 < 128 - var6 - 1) {
                this.method_4026(var1, var3, var4 - 1, var5, Block.DIRT.id);

                for (int var17 = var4 - 3 + var6; var17 <= var4 + var6; var17++) {
                    int var20 = var17 - (var4 + var6);
                    int var23 = 2 - var20 / 2;

                    for (int var25 = var3 - var23; var25 <= var3 + var23; var25++) {
                        int var13 = var25 - var3;

                        for (int var14 = var5 - var23; var14 <= var5 + var23; var14++) {
                            int var15 = var14 - var5;
                            if ((Math.abs(var13) != var23 || Math.abs(var15) != var23 || var2.nextInt(2) != 0 && var20 != 0)
                                && !Block.field_493[var1.getBlock(var25, var17, var14)]) {
                                this.method_4026(var1, var25, var17, var14, Block.LEAVES.id);
                            }
                        }
                    }
                }

                for (int var18 = 0; var18 < var6; var18++) {
                    int var21 = var1.getBlock(var3, var4 + var18, var5);
                    if (var21 == 0 || var21 == Block.LEAVES.id || var21 == Block.FLOWING_WATER.id || var21 == Block.WATER.id) {
                        this.method_4026(var1, var3, var4 + var18, var5, Block.LOG.id);
                    }
                }

                for (int var19 = var4 - 3 + var6; var19 <= var4 + var6; var19++) {
                    int var22 = var19 - (var4 + var6);
                    int var24 = 2 - var22 / 2;

                    for (int var26 = var3 - var24; var26 <= var3 + var24; var26++) {
                        for (int var27 = var5 - var24; var27 <= var5 + var24; var27++) {
                            if (var1.getBlock(var26, var19, var27) == Block.LEAVES.id) {
                                if (var2.nextInt(4) == 0 && var1.getBlock(var26 - 1, var19, var27) == 0) {
                                    this.method_4032(var1, var26 - 1, var19, var27, 8);
                                }

                                if (var2.nextInt(4) == 0 && var1.getBlock(var26 + 1, var19, var27) == 0) {
                                    this.method_4032(var1, var26 + 1, var19, var27, 2);
                                }

                                if (var2.nextInt(4) == 0 && var1.getBlock(var26, var19, var27 - 1) == 0) {
                                    this.method_4032(var1, var26, var19, var27 - 1, 1);
                                }

                                if (var2.nextInt(4) == 0 && var1.getBlock(var26, var19, var27 + 1) == 0) {
                                    this.method_4032(var1, var26, var19, var27 + 1, 4);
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

    private void method_4032(World var1, int var2, int var3, int var4, int var5) {
        this.method_4027(var1, var2, var3, var4, Block.VINE.id, var5);

        for (int var6 = 4; var1.getBlock(var2, --var3, var4) == 0 && var6 > 0; var6--) {
            this.method_4027(var1, var2, var3, var4, Block.VINE.id, var5);
        }
    }
}

