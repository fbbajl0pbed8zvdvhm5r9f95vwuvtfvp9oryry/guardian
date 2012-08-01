package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;

public class PineTreeFeature extends Feature {
    @Override
    public boolean place(World var1, Random var2, int var3, int var4, int var5) {
        int var6 = var2.nextInt(5) + 7;
        int var7 = var6 - var2.nextInt(2) - 3;
        int var8 = var6 - var7;
        int var9 = 1 + var2.nextInt(var8 + 1);
        boolean var10 = true;
        if (var4 >= 1 && var4 + var6 + 1 <= 128) {
            for (int var11 = var4; var11 <= var4 + 1 + var6 && var10; var11++) {
                int var12 = 1;
                if (var11 - var4 < var7) {
                    var12 = 0;
                } else {
                    var12 = var9;
                }

                for (int var13 = var3 - var12; var13 <= var3 + var12 && var10; var13++) {
                    for (int var14 = var5 - var12; var14 <= var5 + var12 && var10; var14++) {
                        if (var11 >= 0 && var11 < 128) {
                            int var15 = var1.getBlock(var13, var11, var14);
                            if (var15 != 0 && var15 != Block.LEAVES.id) {
                                var10 = false;
                            }
                        } else {
                            var10 = false;
                        }
                    }
                }
            }

            if (!var10) {
                return false;
            }

            int var18 = var1.getBlock(var3, var4 - 1, var5);
            if ((var18 == Block.GRASS.id || var18 == Block.DIRT.id) && var4 < 128 - var6 - 1) {
                this.setBlock(var1, var3, var4 - 1, var5, Block.DIRT.id);
                int var20 = 0;

                for (int var21 = var4 + var6; var21 >= var4 + var7; var21--) {
                    for (int var23 = var3 - var20; var23 <= var3 + var20; var23++) {
                        int var25 = var23 - var3;

                        for (int var16 = var5 - var20; var16 <= var5 + var20; var16++) {
                            int var17 = var16 - var5;
                            if ((Math.abs(var25) != var20 || Math.abs(var17) != var20 || var20 <= 0)
                                && !Block.IS_SOLID_RENDER[var1.getBlock(var23, var21, var16)]) {
                                this.setBlockWithMetadata(var1, var23, var21, var16, Block.LEAVES.id, 1);
                            }
                        }
                    }

                    if (var20 >= 1 && var21 == var4 + var7 + 1) {
                        var20--;
                    } else if (var20 < var9) {
                        var20++;
                    }
                }

                for (int var22 = 0; var22 < var6 - 1; var22++) {
                    int var24 = var1.getBlock(var3, var4 + var22, var5);
                    if (var24 == 0 || var24 == Block.LEAVES.id) {
                        this.setBlockWithMetadata(var1, var3, var4 + var22, var5, Block.LOG.id, 1);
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

