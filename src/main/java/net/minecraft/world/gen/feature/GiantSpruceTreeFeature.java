package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class GiantSpruceTreeFeature extends AbstractGiantTreeFeature {
    private boolean useBaseHeight;

    public GiantSpruceTreeFeature(boolean var1, boolean var2) {
        super(var1, 13, 15, 1, 1);
        this.useBaseHeight = var2;
    }

    @Override
    public boolean method_4028(World var1, Random var2, int var3, int var4, int var5) {
        int var6 = this.calculateMaxHeight(var2);
        if (!this.method_6557(var1, var2, var3, var4, var5, var6)) {
            return false;
        }

        this.generateTopLeaves(var1, var3, var5, var4 + var6, 0, var2);

        for (int var7 = 0; var7 < var6; var7++) {
            Block var8 = var1.getBlock(var3, var4 + var7, var5);
            if (var8.getMaterial() == Material.AIR || var8.getMaterial() == Material.FOLIAGE) {
                this.method_4027(var1, var3, var4 + var7, var5, Blocks.LOG, this.field_4890);
            }

            if (var7 < var6 - 1) {
                var8 = var1.getBlock(var3 + 1, var4 + var7, var5);
                if (var8.getMaterial() == Material.AIR || var8.getMaterial() == Material.FOLIAGE) {
                    this.method_4027(var1, var3 + 1, var4 + var7, var5, Blocks.LOG, this.field_4890);
                }

                var8 = var1.getBlock(var3 + 1, var4 + var7, var5 + 1);
                if (var8.getMaterial() == Material.AIR || var8.getMaterial() == Material.FOLIAGE) {
                    this.method_4027(var1, var3 + 1, var4 + var7, var5 + 1, Blocks.LOG, this.field_4890);
                }

                var8 = var1.getBlock(var3, var4 + var7, var5 + 1);
                if (var8.getMaterial() == Material.AIR || var8.getMaterial() == Material.FOLIAGE) {
                    this.method_4027(var1, var3, var4 + var7, var5 + 1, Blocks.LOG, this.field_4890);
                }
            }
        }

        return true;
    }

    private void generateTopLeaves(World var1, int var2, int var3, int var4, int var5, Random var6) {
        int var7 = var6.nextInt(5);
        if (this.useBaseHeight) {
            var7 += this.baseHeight;
        } else {
            var7 += 3;
        }

        int var8 = 0;

        for (int var9 = var4 - var7; var9 <= var4; var9++) {
            int var10 = var4 - var9;
            int var11 = var5 + MathHelper.floor((float)var10 / var7 * 3.5F);
            this.method_6556(var1, var2, var9, var3, var11 + (var10 > 0 && var11 == var8 && (var9 & 1) == 0 ? 1 : 0), var6);
            var8 = var11;
        }
    }

    @Override
    public void method_6549(World var1, Random var2, int var3, int var4, int var5) {
        this.method_6555(var1, var2, var3 - 1, var4, var5 - 1);
        this.method_6555(var1, var2, var3 + 2, var4, var5 - 1);
        this.method_6555(var1, var2, var3 - 1, var4, var5 + 2);
        this.method_6555(var1, var2, var3 + 2, var4, var5 + 2);

        for (int var6 = 0; var6 < 5; var6++) {
            int var7 = var2.nextInt(64);
            int var8 = var7 % 8;
            int var9 = var7 / 8;
            if (var8 == 0 || var8 == 7 || var9 == 0 || var9 == 7) {
                this.method_6555(var1, var2, var3 - 3 + var8, var4, var5 - 3 + var9);
            }
        }
    }

    private void method_6555(World var1, Random var2, int var3, int var4, int var5) {
        for (int var6 = -2; var6 <= 2; var6++) {
            for (int var7 = -2; var7 <= 2; var7++) {
                if (Math.abs(var6) != 2 || Math.abs(var7) != 2) {
                    this.method_6553(var1, var3 + var6, var4, var5 + var7);
                }
            }
        }
    }

    private void method_6553(World var1, int var2, int var3, int var4) {
        for (int var5 = var3 + 2; var5 >= var3 - 3; var5--) {
            Block var6 = var1.getBlock(var2, var5, var4);
            if (var6 == Blocks.GRASS || var6 == Blocks.DIRT) {
                this.method_4027(var1, var2, var5, var4, Blocks.DIRT, 2);
                break;
            }

            if (var6.getMaterial() != Material.AIR && var5 < var3) {
                break;
            }
        }
    }
}

