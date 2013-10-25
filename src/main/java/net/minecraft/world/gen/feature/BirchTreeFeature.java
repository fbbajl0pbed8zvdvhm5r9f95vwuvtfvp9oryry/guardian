package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

public class BirchTreeFeature extends FoliageFeature {
    private boolean generateTall;

    public BirchTreeFeature(boolean var1, boolean var2) {
        super(var1);
        this.generateTall = var2;
    }

    @Override
    public boolean method_4028(World var1, Random var2, int var3, int var4, int var5) {
        int var6 = var2.nextInt(3) + 5;
        if (this.generateTall) {
            var6 += var2.nextInt(7);
        }

        boolean var7 = true;
        if (var4 >= 1 && var4 + var6 + 1 <= 256) {
            for (int var8 = var4; var8 <= var4 + 1 + var6; var8++) {
                byte var9 = 1;
                if (var8 == var4) {
                    var9 = 0;
                }

                if (var8 >= var4 + 1 + var6 - 2) {
                    var9 = 2;
                }

                for (int var10 = var3 - var9; var10 <= var3 + var9 && var7; var10++) {
                    for (int var11 = var5 - var9; var11 <= var5 + var9 && var7; var11++) {
                        if (var8 >= 0 && var8 < 256) {
                            Block var12 = var1.getBlock(var10, var8, var11);
                            if (!this.isBlockReplaceable(var12)) {
                                var7 = false;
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

            Block var17 = var1.getBlock(var3, var4 - 1, var5);
            if ((var17 == Blocks.GRASS || var17 == Blocks.DIRT || var17 == Blocks.FARMLAND) && var4 < 256 - var6 - 1) {
                this.method_4026(var1, var3, var4 - 1, var5, Blocks.DIRT);

                for (int var18 = var4 - 3 + var6; var18 <= var4 + var6; var18++) {
                    int var20 = var18 - (var4 + var6);
                    int var22 = 1 - var20 / 2;

                    for (int var23 = var3 - var22; var23 <= var3 + var22; var23++) {
                        int var13 = var23 - var3;

                        for (int var14 = var5 - var22; var14 <= var5 + var22; var14++) {
                            int var15 = var14 - var5;
                            if (Math.abs(var13) != var22 || Math.abs(var15) != var22 || var2.nextInt(2) != 0 && var20 != 0) {
                                Block var16 = var1.getBlock(var23, var18, var14);
                                if (var16.getMaterial() == Material.AIR || var16.getMaterial() == Material.FOLIAGE) {
                                    this.method_4027(var1, var23, var18, var14, Blocks.LEAVES, 2);
                                }
                            }
                        }
                    }
                }

                for (int var19 = 0; var19 < var6; var19++) {
                    Block var21 = var1.getBlock(var3, var4 + var19, var5);
                    if (var21.getMaterial() == Material.AIR || var21.getMaterial() == Material.FOLIAGE) {
                        this.method_4027(var1, var3, var4 + var19, var5, Blocks.LOG, 2);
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

