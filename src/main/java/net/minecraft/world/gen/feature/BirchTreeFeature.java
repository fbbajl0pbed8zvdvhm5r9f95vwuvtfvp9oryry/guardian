package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;

public class BirchTreeFeature extends Feature {
    public BirchTreeFeature(boolean var1) {
        super(var1);
    }

    @Override
    public boolean place(World var1, Random var2, int var3, int var4, int var5) {
        int var6 = var2.nextInt(3) + 5;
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
                            int var12 = var1.getBlock(var10, var8, var11);
                            if (var12 != 0 && var12 != Block.LEAVES.id) {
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

            int var17 = var1.getBlock(var3, var4 - 1, var5);
            if ((var17 == Block.GRASS.id || var17 == Block.DIRT.id) && var4 < 256 - var6 - 1) {
                this.setBlock(var1, var3, var4 - 1, var5, Block.DIRT.id);

                for (int var18 = var4 - 3 + var6; var18 <= var4 + var6; var18++) {
                    int var20 = var18 - (var4 + var6);
                    int var22 = 1 - var20 / 2;

                    for (int var23 = var3 - var22; var23 <= var3 + var22; var23++) {
                        int var13 = var23 - var3;

                        for (int var14 = var5 - var22; var14 <= var5 + var22; var14++) {
                            int var15 = var14 - var5;
                            if (Math.abs(var13) != var22 || Math.abs(var15) != var22 || var2.nextInt(2) != 0 && var20 != 0) {
                                int var16 = var1.getBlock(var23, var18, var14);
                                if (var16 == 0 || var16 == Block.LEAVES.id) {
                                    this.setBlockWithMetadata(var1, var23, var18, var14, Block.LEAVES.id, 2);
                                }
                            }
                        }
                    }
                }

                for (int var19 = 0; var19 < var6; var19++) {
                    int var21 = var1.getBlock(var3, var4 + var19, var5);
                    if (var21 == 0 || var21 == Block.LEAVES.id) {
                        this.setBlockWithMetadata(var1, var3, var4 + var19, var5, Block.LOG.id, 2);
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

