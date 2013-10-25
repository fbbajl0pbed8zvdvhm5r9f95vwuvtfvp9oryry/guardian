package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

public class OakTreeFeature extends FoliageFeature {
    public OakTreeFeature() {
        super(false);
    }

    @Override
    public boolean method_4028(World var1, Random var2, int var3, int var4, int var5) {
        int var6 = var2.nextInt(4) + 5;

        while (var1.getBlock(var3, var4 - 1, var5).getMaterial() == Material.WATER) {
            var4--;
        }

        boolean var7 = true;
        if (var4 >= 1 && var4 + var6 + 1 <= 256) {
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
                        if (var8 >= 0 && var8 < 256) {
                            Block var12 = var1.getBlock(var10, var8, var11);
                            if (var12.getMaterial() != Material.AIR && var12.getMaterial() != Material.FOLIAGE) {
                                if (var12 != Blocks.WATER && var12 != Blocks.FLOWING_WATER) {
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

            Block var16 = var1.getBlock(var3, var4 - 1, var5);
            if ((var16 == Blocks.GRASS || var16 == Blocks.DIRT) && var4 < 256 - var6 - 1) {
                this.method_4026(var1, var3, var4 - 1, var5, Blocks.DIRT);

                for (int var17 = var4 - 3 + var6; var17 <= var4 + var6; var17++) {
                    int var20 = var17 - (var4 + var6);
                    int var23 = 2 - var20 / 2;

                    for (int var25 = var3 - var23; var25 <= var3 + var23; var25++) {
                        int var13 = var25 - var3;

                        for (int var14 = var5 - var23; var14 <= var5 + var23; var14++) {
                            int var15 = var14 - var5;
                            if ((Math.abs(var13) != var23 || Math.abs(var15) != var23 || var2.nextInt(2) != 0 && var20 != 0)
                                && !var1.getBlock(var25, var17, var14).isFullBlock()) {
                                this.method_4026(var1, var25, var17, var14, Blocks.LEAVES);
                            }
                        }
                    }
                }

                for (int var18 = 0; var18 < var6; var18++) {
                    Block var21 = var1.getBlock(var3, var4 + var18, var5);
                    if (var21.getMaterial() == Material.AIR
                        || var21.getMaterial() == Material.FOLIAGE
                        || var21 == Blocks.FLOWING_WATER
                        || var21 == Blocks.WATER) {
                        this.method_4026(var1, var3, var4 + var18, var5, Blocks.LOG);
                    }
                }

                for (int var19 = var4 - 3 + var6; var19 <= var4 + var6; var19++) {
                    int var22 = var19 - (var4 + var6);
                    int var24 = 2 - var22 / 2;

                    for (int var26 = var3 - var24; var26 <= var3 + var24; var26++) {
                        for (int var27 = var5 - var24; var27 <= var5 + var24; var27++) {
                            if (var1.getBlock(var26, var19, var27).getMaterial() == Material.FOLIAGE) {
                                if (var2.nextInt(4) == 0 && var1.getBlock(var26 - 1, var19, var27).getMaterial() == Material.AIR) {
                                    this.method_6564(var1, var26 - 1, var19, var27, 8);
                                }

                                if (var2.nextInt(4) == 0 && var1.getBlock(var26 + 1, var19, var27).getMaterial() == Material.AIR) {
                                    this.method_6564(var1, var26 + 1, var19, var27, 2);
                                }

                                if (var2.nextInt(4) == 0 && var1.getBlock(var26, var19, var27 - 1).getMaterial() == Material.AIR) {
                                    this.method_6564(var1, var26, var19, var27 - 1, 1);
                                }

                                if (var2.nextInt(4) == 0 && var1.getBlock(var26, var19, var27 + 1).getMaterial() == Material.AIR) {
                                    this.method_6564(var1, var26, var19, var27 + 1, 4);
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

    private void method_6564(World var1, int var2, int var3, int var4, int var5) {
        this.method_4027(var1, var2, var3, var4, Blocks.VINE, var5);

        for (int var6 = 4; var1.getBlock(var2, --var3, var4).getMaterial() == Material.AIR && var6 > 0; var6--) {
            this.method_4027(var1, var2, var3, var4, Blocks.VINE, var5);
        }
    }
}

