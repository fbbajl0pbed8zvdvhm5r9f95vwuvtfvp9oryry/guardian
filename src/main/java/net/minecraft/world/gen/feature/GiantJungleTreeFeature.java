package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class GiantJungleTreeFeature extends GiantTreeFeature {
    public GiantJungleTreeFeature(boolean var1, int var2, int var3, int var4, int var5) {
        super(var1, var2, var3, var4, var5);
    }

    @Override
    public boolean place(World var1, Random var2, int var3, int var4, int var5) {
        int var6 = this.getRandomHeight(var2);
        if (!this.canGrow(var1, var2, var3, var4, var5, var6)) {
            return false;
        }

        this.placeLeaves(var1, var3, var5, var4 + var6, 2, var2);

        for (int var7 = var4 + var6 - 2 - var2.nextInt(4); var7 > var4 + var6 / 2; var7 -= 2 + var2.nextInt(4)) {
            float var8 = var2.nextFloat() * (float) Math.PI * 2.0F;
            int var9 = var3 + (int)(0.5F + MathHelper.cos(var8) * 4.0F);
            int var10 = var5 + (int)(0.5F + MathHelper.sin(var8) * 4.0F);

            for (int var11 = 0; var11 < 5; var11++) {
                var9 = var3 + (int)(1.5F + MathHelper.cos(var8) * var11);
                var10 = var5 + (int)(1.5F + MathHelper.sin(var8) * var11);
                this.setBlockWithMetadata(var1, var9, var7 - 3 + var11 / 2, var10, Blocks.LOG, this.logVariant);
            }

            int var20 = 1 + var2.nextInt(2);
            int var12 = var7;

            for (int var13 = var12 - var20; var13 <= var12; var13++) {
                int var14 = var13 - var12;
                this.placeLeavesRing(var1, var9, var13, var10, 1 - var14, var2);
            }
        }

        for (int var15 = 0; var15 < var6; var15++) {
            Block var16 = var1.getBlock(var3, var4 + var15, var5);
            if (var16.getMaterial() == Material.AIR || var16.getMaterial() == Material.LEAVES) {
                this.setBlockWithMetadata(var1, var3, var4 + var15, var5, Blocks.LOG, this.logVariant);
                if (var15 > 0) {
                    if (var2.nextInt(3) > 0 && var1.isAir(var3 - 1, var4 + var15, var5)) {
                        this.setBlockWithMetadata(var1, var3 - 1, var4 + var15, var5, Blocks.VINE, 8);
                    }

                    if (var2.nextInt(3) > 0 && var1.isAir(var3, var4 + var15, var5 - 1)) {
                        this.setBlockWithMetadata(var1, var3, var4 + var15, var5 - 1, Blocks.VINE, 1);
                    }
                }
            }

            if (var15 < var6 - 1) {
                var16 = var1.getBlock(var3 + 1, var4 + var15, var5);
                if (var16.getMaterial() == Material.AIR || var16.getMaterial() == Material.LEAVES) {
                    this.setBlockWithMetadata(var1, var3 + 1, var4 + var15, var5, Blocks.LOG, this.logVariant);
                    if (var15 > 0) {
                        if (var2.nextInt(3) > 0 && var1.isAir(var3 + 2, var4 + var15, var5)) {
                            this.setBlockWithMetadata(var1, var3 + 2, var4 + var15, var5, Blocks.VINE, 2);
                        }

                        if (var2.nextInt(3) > 0 && var1.isAir(var3 + 1, var4 + var15, var5 - 1)) {
                            this.setBlockWithMetadata(var1, var3 + 1, var4 + var15, var5 - 1, Blocks.VINE, 1);
                        }
                    }
                }

                var16 = var1.getBlock(var3 + 1, var4 + var15, var5 + 1);
                if (var16.getMaterial() == Material.AIR || var16.getMaterial() == Material.LEAVES) {
                    this.setBlockWithMetadata(var1, var3 + 1, var4 + var15, var5 + 1, Blocks.LOG, this.logVariant);
                    if (var15 > 0) {
                        if (var2.nextInt(3) > 0 && var1.isAir(var3 + 2, var4 + var15, var5 + 1)) {
                            this.setBlockWithMetadata(var1, var3 + 2, var4 + var15, var5 + 1, Blocks.VINE, 2);
                        }

                        if (var2.nextInt(3) > 0 && var1.isAir(var3 + 1, var4 + var15, var5 + 2)) {
                            this.setBlockWithMetadata(var1, var3 + 1, var4 + var15, var5 + 2, Blocks.VINE, 4);
                        }
                    }
                }

                var16 = var1.getBlock(var3, var4 + var15, var5 + 1);
                if (var16.getMaterial() == Material.AIR || var16.getMaterial() == Material.LEAVES) {
                    this.setBlockWithMetadata(var1, var3, var4 + var15, var5 + 1, Blocks.LOG, this.logVariant);
                    if (var15 > 0) {
                        if (var2.nextInt(3) > 0 && var1.isAir(var3 - 1, var4 + var15, var5 + 1)) {
                            this.setBlockWithMetadata(var1, var3 - 1, var4 + var15, var5 + 1, Blocks.VINE, 8);
                        }

                        if (var2.nextInt(3) > 0 && var1.isAir(var3, var4 + var15, var5 + 2)) {
                            this.setBlockWithMetadata(var1, var3, var4 + var15, var5 + 2, Blocks.VINE, 4);
                        }
                    }
                }
            }
        }

        return true;
    }

    private void placeLeaves(World var1, int var2, int var3, int var4, int var5, Random var6) {
        byte var7 = 2;

        for (int var8 = var4 - var7; var8 <= var4; var8++) {
            int var9 = var8 - var4;
            this.placeLeavesRingStrict(var1, var2, var8, var3, var5 + 1 - var9, var6);
        }
    }
}

