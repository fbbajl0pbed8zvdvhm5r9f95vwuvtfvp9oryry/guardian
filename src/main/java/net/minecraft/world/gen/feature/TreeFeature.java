package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.util.math.Facings;
import net.minecraft.world.World;

public class TreeFeature extends Feature {
    private final int baseHeight;
    private final boolean placeVines;
    private final int logVariant;
    private final int leavesVariant;

    public TreeFeature(boolean var1) {
        this(var1, 4, 0, 0, false);
    }

    public TreeFeature(boolean var1, int var2, int var3, int var4, boolean var5) {
        super(var1);
        this.baseHeight = var2;
        this.logVariant = var3;
        this.leavesVariant = var4;
        this.placeVines = var5;
    }

    @Override
    public boolean place(World var1, Random var2, int var3, int var4, int var5) {
        int var6 = var2.nextInt(3) + this.baseHeight;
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
                            if (var12 != 0 && var12 != Block.LEAVES.id && var12 != Block.GRASS.id && var12 != Block.DIRT.id && var12 != Block.LOG.id) {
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

            int var18 = var1.getBlock(var3, var4 - 1, var5);
            if ((var18 == Block.GRASS.id || var18 == Block.DIRT.id) && var4 < 256 - var6 - 1) {
                this.setBlock(var1, var3, var4 - 1, var5, Block.DIRT.id);
                byte var19 = 3;
                byte var20 = 0;

                for (int var21 = var4 - var19 + var6; var21 <= var4 + var6; var21++) {
                    int var25 = var21 - (var4 + var6);
                    int var13 = var20 + 1 - var25 / 2;

                    for (int var14 = var3 - var13; var14 <= var3 + var13; var14++) {
                        int var15 = var14 - var3;

                        for (int var16 = var5 - var13; var16 <= var5 + var13; var16++) {
                            int var17 = var16 - var5;
                            if ((Math.abs(var15) != var13 || Math.abs(var17) != var13 || var2.nextInt(2) != 0 && var25 != 0) && var1.isAir(var14, var21, var16)
                                )
                             {
                                this.setBlockWithMetadata(var1, var14, var21, var16, Block.LEAVES.id, this.leavesVariant);
                            }
                        }
                    }
                }

                for (int var22 = 0; var22 < var6; var22++) {
                    int var26 = var1.getBlock(var3, var4 + var22, var5);
                    if (var26 == 0 || var26 == Block.LEAVES.id) {
                        this.setBlockWithMetadata(var1, var3, var4 + var22, var5, Block.LOG.id, this.logVariant);
                        if (this.placeVines && var22 > 0) {
                            if (var2.nextInt(3) > 0 && var1.isAir(var3 - 1, var4 + var22, var5)) {
                                this.setBlockWithMetadata(var1, var3 - 1, var4 + var22, var5, Block.VINE.id, 8);
                            }

                            if (var2.nextInt(3) > 0 && var1.isAir(var3 + 1, var4 + var22, var5)) {
                                this.setBlockWithMetadata(var1, var3 + 1, var4 + var22, var5, Block.VINE.id, 2);
                            }

                            if (var2.nextInt(3) > 0 && var1.isAir(var3, var4 + var22, var5 - 1)) {
                                this.setBlockWithMetadata(var1, var3, var4 + var22, var5 - 1, Block.VINE.id, 1);
                            }

                            if (var2.nextInt(3) > 0 && var1.isAir(var3, var4 + var22, var5 + 1)) {
                                this.setBlockWithMetadata(var1, var3, var4 + var22, var5 + 1, Block.VINE.id, 4);
                            }
                        }
                    }
                }

                if (this.placeVines) {
                    for (int var23 = var4 - 3 + var6; var23 <= var4 + var6; var23++) {
                        int var27 = var23 - (var4 + var6);
                        int var29 = 2 - var27 / 2;

                        for (int var31 = var3 - var29; var31 <= var3 + var29; var31++) {
                            for (int var32 = var5 - var29; var32 <= var5 + var29; var32++) {
                                if (var1.getBlock(var31, var23, var32) == Block.LEAVES.id) {
                                    if (var2.nextInt(4) == 0 && var1.getBlock(var31 - 1, var23, var32) == 0) {
                                        this.placeVines(var1, var31 - 1, var23, var32, 8);
                                    }

                                    if (var2.nextInt(4) == 0 && var1.getBlock(var31 + 1, var23, var32) == 0) {
                                        this.placeVines(var1, var31 + 1, var23, var32, 2);
                                    }

                                    if (var2.nextInt(4) == 0 && var1.getBlock(var31, var23, var32 - 1) == 0) {
                                        this.placeVines(var1, var31, var23, var32 - 1, 1);
                                    }

                                    if (var2.nextInt(4) == 0 && var1.getBlock(var31, var23, var32 + 1) == 0) {
                                        this.placeVines(var1, var31, var23, var32 + 1, 4);
                                    }
                                }
                            }
                        }
                    }

                    if (var2.nextInt(5) == 0 && var6 > 5) {
                        for (int var24 = 0; var24 < 2; var24++) {
                            for (int var28 = 0; var28 < 4; var28++) {
                                if (var2.nextInt(4 - var24) == 0) {
                                    int var30 = var2.nextInt(3);
                                    this.setBlockWithMetadata(
                                        var1,
                                        var3 + Facings.X_OFFSET[Facings.OPPOSITE[var28]],
                                        var4 + var6 - 5 + var24,
                                        var5 + Facings.Z_OFFSET[Facings.OPPOSITE[var28]],
                                        Block.COCOA.id,
                                        var30 << 2 | var28
                                    );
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

    private void placeVines(World var1, int var2, int var3, int var4, int var5) {
        this.setBlockWithMetadata(var1, var2, var3, var4, Block.VINE.id, var5);

        for (int var6 = 4; var1.getBlock(var2, --var3, var4) == 0 && var6 > 0; var6--) {
            this.setBlockWithMetadata(var1, var2, var3, var4, Block.VINE.id, var5);
        }
    }
}

