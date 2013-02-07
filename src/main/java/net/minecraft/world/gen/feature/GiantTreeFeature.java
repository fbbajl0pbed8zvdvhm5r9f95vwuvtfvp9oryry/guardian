package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class GiantTreeFeature extends Feature {
    private final int size;
    private final int logVariant;
    private final int leavesVariant;

    public GiantTreeFeature(boolean var1, int var2, int var3, int var4) {
        super(var1);
        this.size = var2;
        this.logVariant = var3;
        this.leavesVariant = var4;
    }

    @Override
    public boolean place(World var1, Random var2, int var3, int var4, int var5) {
        int var6 = var2.nextInt(3) + this.size;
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
                            int var12 = var1.getBlock(var10, var8, var11);
                            if (var12 != 0
                                && var12 != Block.LEAVES.id
                                && var12 != Block.GRASS.id
                                && var12 != Block.DIRT.id
                                && var12 != Block.LOG.id
                                && var12 != Block.SAPLING.id) {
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

            int var14 = var1.getBlock(var3, var4 - 1, var5);
            if ((var14 == Block.GRASS.id || var14 == Block.DIRT.id) && var4 < 256 - var6 - 1) {
                var1.setBlockWithMetadata(var3, var4 - 1, var5, Block.DIRT.id, 0, 2);
                var1.setBlockWithMetadata(var3 + 1, var4 - 1, var5, Block.DIRT.id, 0, 2);
                var1.setBlockWithMetadata(var3, var4 - 1, var5 + 1, Block.DIRT.id, 0, 2);
                var1.setBlockWithMetadata(var3 + 1, var4 - 1, var5 + 1, Block.DIRT.id, 0, 2);
                this.placeLeavesRing(var1, var3, var5, var4 + var6, 2, var2);

                for (int var15 = var4 + var6 - 2 - var2.nextInt(4); var15 > var4 + var6 / 2; var15 -= 2 + var2.nextInt(4)) {
                    float var16 = var2.nextFloat() * (float) Math.PI * 2.0F;
                    int var18 = var3 + (int)(0.5F + MathHelper.cos(var16) * 4.0F);
                    int var24 = var5 + (int)(0.5F + MathHelper.sin(var16) * 4.0F);
                    this.placeLeavesRing(var1, var18, var24, var15, 0, var2);

                    for (int var13 = 0; var13 < 5; var13++) {
                        var18 = var3 + (int)(1.5F + MathHelper.cos(var16) * var13);
                        var24 = var5 + (int)(1.5F + MathHelper.sin(var16) * var13);
                        this.setBlockWithMetadata(var1, var18, var15 - 3 + var13 / 2, var24, Block.LOG.id, this.logVariant);
                    }
                }

                for (int var17 = 0; var17 < var6; var17++) {
                    int var20 = var1.getBlock(var3, var4 + var17, var5);
                    if (var20 == 0 || var20 == Block.LEAVES.id) {
                        this.setBlockWithMetadata(var1, var3, var4 + var17, var5, Block.LOG.id, this.logVariant);
                        if (var17 > 0) {
                            if (var2.nextInt(3) > 0 && var1.isAir(var3 - 1, var4 + var17, var5)) {
                                this.setBlockWithMetadata(var1, var3 - 1, var4 + var17, var5, Block.VINE.id, 8);
                            }

                            if (var2.nextInt(3) > 0 && var1.isAir(var3, var4 + var17, var5 - 1)) {
                                this.setBlockWithMetadata(var1, var3, var4 + var17, var5 - 1, Block.VINE.id, 1);
                            }
                        }
                    }

                    if (var17 < var6 - 1) {
                        var20 = var1.getBlock(var3 + 1, var4 + var17, var5);
                        if (var20 == 0 || var20 == Block.LEAVES.id) {
                            this.setBlockWithMetadata(var1, var3 + 1, var4 + var17, var5, Block.LOG.id, this.logVariant);
                            if (var17 > 0) {
                                if (var2.nextInt(3) > 0 && var1.isAir(var3 + 2, var4 + var17, var5)) {
                                    this.setBlockWithMetadata(var1, var3 + 2, var4 + var17, var5, Block.VINE.id, 2);
                                }

                                if (var2.nextInt(3) > 0 && var1.isAir(var3 + 1, var4 + var17, var5 - 1)) {
                                    this.setBlockWithMetadata(var1, var3 + 1, var4 + var17, var5 - 1, Block.VINE.id, 1);
                                }
                            }
                        }

                        var20 = var1.getBlock(var3 + 1, var4 + var17, var5 + 1);
                        if (var20 == 0 || var20 == Block.LEAVES.id) {
                            this.setBlockWithMetadata(var1, var3 + 1, var4 + var17, var5 + 1, Block.LOG.id, this.logVariant);
                            if (var17 > 0) {
                                if (var2.nextInt(3) > 0 && var1.isAir(var3 + 2, var4 + var17, var5 + 1)) {
                                    this.setBlockWithMetadata(var1, var3 + 2, var4 + var17, var5 + 1, Block.VINE.id, 2);
                                }

                                if (var2.nextInt(3) > 0 && var1.isAir(var3 + 1, var4 + var17, var5 + 2)) {
                                    this.setBlockWithMetadata(var1, var3 + 1, var4 + var17, var5 + 2, Block.VINE.id, 4);
                                }
                            }
                        }

                        var20 = var1.getBlock(var3, var4 + var17, var5 + 1);
                        if (var20 == 0 || var20 == Block.LEAVES.id) {
                            this.setBlockWithMetadata(var1, var3, var4 + var17, var5 + 1, Block.LOG.id, this.logVariant);
                            if (var17 > 0) {
                                if (var2.nextInt(3) > 0 && var1.isAir(var3 - 1, var4 + var17, var5 + 1)) {
                                    this.setBlockWithMetadata(var1, var3 - 1, var4 + var17, var5 + 1, Block.VINE.id, 8);
                                }

                                if (var2.nextInt(3) > 0 && var1.isAir(var3, var4 + var17, var5 + 2)) {
                                    this.setBlockWithMetadata(var1, var3, var4 + var17, var5 + 2, Block.VINE.id, 4);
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

    private void placeLeavesRing(World var1, int var2, int var3, int var4, int var5, Random var6) {
        byte var7 = 2;

        for (int var8 = var4 - var7; var8 <= var4; var8++) {
            int var9 = var8 - var4;
            int var10 = var5 + 1 - var9;

            for (int var11 = var2 - var10; var11 <= var2 + var10 + 1; var11++) {
                int var12 = var11 - var2;

                for (int var13 = var3 - var10; var13 <= var3 + var10 + 1; var13++) {
                    int var14 = var13 - var3;
                    if ((var12 >= 0 || var14 >= 0 || var12 * var12 + var14 * var14 <= var10 * var10)
                        && (var12 <= 0 && var14 <= 0 || var12 * var12 + var14 * var14 <= (var10 + 1) * (var10 + 1))
                        && (var6.nextInt(4) != 0 || var12 * var12 + var14 * var14 <= (var10 - 1) * (var10 - 1))) {
                        int var15 = var1.getBlock(var11, var8, var13);
                        if (var15 == 0 || var15 == Block.LEAVES.id) {
                            this.setBlockWithMetadata(var1, var11, var8, var13, Block.LEAVES.id, this.leavesVariant);
                        }
                    }
                }
            }
        }
    }
}

