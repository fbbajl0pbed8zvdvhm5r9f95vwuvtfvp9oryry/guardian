package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.Facings;
import net.minecraft.world.World;

public class TreeFeature extends AbstractTreeFeature {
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
                            Block var12 = var1.getBlock(var10, var8, var11);
                            if (!this.canReplace(var12)) {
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

            Block var19 = var1.getBlock(var3, var4 - 1, var5);
            if ((var19 == Blocks.GRASS || var19 == Blocks.DIRT || var19 == Blocks.FARMLAND) && var4 < 256 - var6 - 1) {
                this.setBlock(var1, var3, var4 - 1, var5, Blocks.DIRT);
                byte var20 = 3;
                byte var21 = 0;

                for (int var22 = var4 - var20 + var6; var22 <= var4 + var6; var22++) {
                    int var26 = var22 - (var4 + var6);
                    int var13 = var21 + 1 - var26 / 2;

                    for (int var14 = var3 - var13; var14 <= var3 + var13; var14++) {
                        int var15 = var14 - var3;

                        for (int var16 = var5 - var13; var16 <= var5 + var13; var16++) {
                            int var17 = var16 - var5;
                            if (Math.abs(var15) != var13 || Math.abs(var17) != var13 || var2.nextInt(2) != 0 && var26 != 0) {
                                Block var18 = var1.getBlock(var14, var22, var16);
                                if (var18.getMaterial() == Material.AIR || var18.getMaterial() == Material.LEAVES) {
                                    this.setBlockWithMetadata(var1, var14, var22, var16, Blocks.LEAVES, this.leavesVariant);
                                }
                            }
                        }
                    }
                }

                for (int var23 = 0; var23 < var6; var23++) {
                    Block var27 = var1.getBlock(var3, var4 + var23, var5);
                    if (var27.getMaterial() == Material.AIR || var27.getMaterial() == Material.LEAVES) {
                        this.setBlockWithMetadata(var1, var3, var4 + var23, var5, Blocks.LOG, this.logVariant);
                        if (this.placeVines && var23 > 0) {
                            if (var2.nextInt(3) > 0 && var1.isAir(var3 - 1, var4 + var23, var5)) {
                                this.setBlockWithMetadata(var1, var3 - 1, var4 + var23, var5, Blocks.VINE, 8);
                            }

                            if (var2.nextInt(3) > 0 && var1.isAir(var3 + 1, var4 + var23, var5)) {
                                this.setBlockWithMetadata(var1, var3 + 1, var4 + var23, var5, Blocks.VINE, 2);
                            }

                            if (var2.nextInt(3) > 0 && var1.isAir(var3, var4 + var23, var5 - 1)) {
                                this.setBlockWithMetadata(var1, var3, var4 + var23, var5 - 1, Blocks.VINE, 1);
                            }

                            if (var2.nextInt(3) > 0 && var1.isAir(var3, var4 + var23, var5 + 1)) {
                                this.setBlockWithMetadata(var1, var3, var4 + var23, var5 + 1, Blocks.VINE, 4);
                            }
                        }
                    }
                }

                if (this.placeVines) {
                    for (int var24 = var4 - 3 + var6; var24 <= var4 + var6; var24++) {
                        int var28 = var24 - (var4 + var6);
                        int var30 = 2 - var28 / 2;

                        for (int var32 = var3 - var30; var32 <= var3 + var30; var32++) {
                            for (int var33 = var5 - var30; var33 <= var5 + var30; var33++) {
                                if (var1.getBlock(var32, var24, var33).getMaterial() == Material.LEAVES) {
                                    if (var2.nextInt(4) == 0 && var1.getBlock(var32 - 1, var24, var33).getMaterial() == Material.AIR) {
                                        this.placeVines(var1, var32 - 1, var24, var33, 8);
                                    }

                                    if (var2.nextInt(4) == 0 && var1.getBlock(var32 + 1, var24, var33).getMaterial() == Material.AIR) {
                                        this.placeVines(var1, var32 + 1, var24, var33, 2);
                                    }

                                    if (var2.nextInt(4) == 0 && var1.getBlock(var32, var24, var33 - 1).getMaterial() == Material.AIR) {
                                        this.placeVines(var1, var32, var24, var33 - 1, 1);
                                    }

                                    if (var2.nextInt(4) == 0 && var1.getBlock(var32, var24, var33 + 1).getMaterial() == Material.AIR) {
                                        this.placeVines(var1, var32, var24, var33 + 1, 4);
                                    }
                                }
                            }
                        }
                    }

                    if (var2.nextInt(5) == 0 && var6 > 5) {
                        for (int var25 = 0; var25 < 2; var25++) {
                            for (int var29 = 0; var29 < 4; var29++) {
                                if (var2.nextInt(4 - var25) == 0) {
                                    int var31 = var2.nextInt(3);
                                    this.setBlockWithMetadata(
                                        var1,
                                        var3 + Facings.X_OFFSET[Facings.OPPOSITE[var29]],
                                        var4 + var6 - 5 + var25,
                                        var5 + Facings.Z_OFFSET[Facings.OPPOSITE[var29]],
                                        Blocks.COCOA,
                                        var31 << 2 | var29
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
        this.setBlockWithMetadata(var1, var2, var3, var4, Blocks.VINE, var5);

        for (int var6 = 4; var1.getBlock(var2, --var3, var4).getMaterial() == Material.AIR && var6 > 0; var6--) {
            this.setBlockWithMetadata(var1, var2, var3, var4, Blocks.VINE, var5);
        }
    }
}

