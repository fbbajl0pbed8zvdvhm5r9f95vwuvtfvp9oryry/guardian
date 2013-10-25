package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

public abstract class AbstractGiantTreeFeature extends FoliageFeature {
    protected final int baseHeight;
    protected final int field_4890;
    protected final int field_4891;
    protected int extraHeight;

    public AbstractGiantTreeFeature(boolean var1, int var2, int var3, int var4, int var5) {
        super(var1);
        this.baseHeight = var2;
        this.extraHeight = var3;
        this.field_4890 = var4;
        this.field_4891 = var5;
    }

    protected int calculateMaxHeight(Random var1) {
        int var2 = var1.nextInt(3) + this.baseHeight;
        if (this.extraHeight > 1) {
            var2 += var1.nextInt(this.extraHeight);
        }

        return var2;
    }

    private boolean method_6560(World var1, Random var2, int var3, int var4, int var5, int var6) {
        boolean var7 = true;
        if (var4 >= 1 && var4 + var6 + 1 <= 256) {
            for (int var8 = var4; var8 <= var4 + 1 + var6; var8++) {
                byte var9 = 2;
                if (var8 == var4) {
                    var9 = 1;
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

            return var7;
        } else {
            return false;
        }
    }

    private boolean method_6561(World var1, Random var2, int var3, int var4, int var5) {
        Block var6 = var1.getBlock(var3, var4 - 1, var5);
        if ((var6 == Blocks.GRASS || var6 == Blocks.DIRT) && var4 >= 2) {
            var1.setBlock(var3, var4 - 1, var5, Blocks.DIRT, 0, 2);
            var1.setBlock(var3 + 1, var4 - 1, var5, Blocks.DIRT, 0, 2);
            var1.setBlock(var3, var4 - 1, var5 + 1, Blocks.DIRT, 0, 2);
            var1.setBlock(var3 + 1, var4 - 1, var5 + 1, Blocks.DIRT, 0, 2);
            return true;
        } else {
            return false;
        }
    }

    protected boolean method_6557(World var1, Random var2, int var3, int var4, int var5, int var6) {
        return this.method_6560(var1, var2, var3, var4, var5, var6) && this.method_6561(var1, var2, var3, var4, var5);
    }

    protected void method_6556(World var1, int var2, int var3, int var4, int var5, Random var6) {
        int var7 = var5 * var5;

        for (int var8 = var2 - var5; var8 <= var2 + var5 + 1; var8++) {
            int var9 = var8 - var2;

            for (int var10 = var4 - var5; var10 <= var4 + var5 + 1; var10++) {
                int var11 = var10 - var4;
                int var12 = var9 - 1;
                int var13 = var11 - 1;
                if (var9 * var9 + var11 * var11 <= var7
                    || var12 * var12 + var13 * var13 <= var7
                    || var9 * var9 + var13 * var13 <= var7
                    || var12 * var12 + var11 * var11 <= var7) {
                    Block var14 = var1.getBlock(var8, var3, var10);
                    if (var14.getMaterial() == Material.AIR || var14.getMaterial() == Material.FOLIAGE) {
                        this.method_4027(var1, var8, var3, var10, Blocks.LEAVES, this.field_4891);
                    }
                }
            }
        }
    }

    protected void method_6559(World var1, int var2, int var3, int var4, int var5, Random var6) {
        int var7 = var5 * var5;

        for (int var8 = var2 - var5; var8 <= var2 + var5; var8++) {
            int var9 = var8 - var2;

            for (int var10 = var4 - var5; var10 <= var4 + var5; var10++) {
                int var11 = var10 - var4;
                if (var9 * var9 + var11 * var11 <= var7) {
                    Block var12 = var1.getBlock(var8, var3, var10);
                    if (var12.getMaterial() == Material.AIR || var12.getMaterial() == Material.FOLIAGE) {
                        this.method_4027(var1, var8, var3, var10, Blocks.LEAVES, this.field_4891);
                    }
                }
            }
        }
    }
}

