package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.Facings;
import net.minecraft.world.World;

public class AcaciaTreeFeature extends AbstractTreeFeature {
    public AcaciaTreeFeature(boolean var1) {
        super(var1);
    }

    @Override
    public boolean place(World var1, Random var2, int var3, int var4, int var5) {
        int var6 = var2.nextInt(3) + var2.nextInt(3) + 5;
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

            Block var21 = var1.getBlock(var3, var4 - 1, var5);
            if ((var21 == Blocks.GRASS || var21 == Blocks.DIRT) && var4 < 256 - var6 - 1) {
                this.setBlock(var1, var3, var4 - 1, var5, Blocks.DIRT);
                int var22 = var2.nextInt(4);
                int var23 = var6 - var2.nextInt(4) - 1;
                int var24 = 3 - var2.nextInt(3);
                int var25 = var3;
                int var13 = var5;
                int var14 = 0;

                for (int var15 = 0; var15 < var6; var15++) {
                    int var16 = var4 + var15;
                    if (var15 >= var23 && var24 > 0) {
                        var25 += Facings.X_OFFSET[var22];
                        var13 += Facings.Z_OFFSET[var22];
                        var24--;
                    }

                    Block var17 = var1.getBlock(var25, var16, var13);
                    if (var17.getMaterial() == Material.AIR || var17.getMaterial() == Material.LEAVES) {
                        this.setBlockWithMetadata(var1, var25, var16, var13, Blocks.LOG2, 0);
                        var14 = var16;
                    }
                }

                for (int var29 = -1; var29 <= 1; var29++) {
                    for (int var32 = -1; var32 <= 1; var32++) {
                        this.placeLeaves(var1, var25 + var29, var14 + 1, var13 + var32);
                    }
                }

                this.placeLeaves(var1, var25 + 2, var14 + 1, var13);
                this.placeLeaves(var1, var25 - 2, var14 + 1, var13);
                this.placeLeaves(var1, var25, var14 + 1, var13 + 2);
                this.placeLeaves(var1, var25, var14 + 1, var13 - 2);

                for (int var30 = -3; var30 <= 3; var30++) {
                    for (int var33 = -3; var33 <= 3; var33++) {
                        if (Math.abs(var30) != 3 || Math.abs(var33) != 3) {
                            this.placeLeaves(var1, var25 + var30, var14, var13 + var33);
                        }
                    }
                }

                var25 = var3;
                var13 = var5;
                int var31 = var2.nextInt(4);
                if (var31 != var22) {
                    int var34 = var23 - var2.nextInt(2) - 1;
                    int var35 = 1 + var2.nextInt(3);
                    var14 = 0;

                    for (int var18 = var34; var18 < var6 && var35 > 0; var35--) {
                        if (var18 >= 1) {
                            int var19 = var4 + var18;
                            var25 += Facings.X_OFFSET[var31];
                            var13 += Facings.Z_OFFSET[var31];
                            Block var20 = var1.getBlock(var25, var19, var13);
                            if (var20.getMaterial() == Material.AIR || var20.getMaterial() == Material.LEAVES) {
                                this.setBlockWithMetadata(var1, var25, var19, var13, Blocks.LOG2, 0);
                                var14 = var19;
                            }
                        }

                        var18++;
                    }

                    if (var14 > 0) {
                        for (int var36 = -1; var36 <= 1; var36++) {
                            for (int var38 = -1; var38 <= 1; var38++) {
                                this.placeLeaves(var1, var25 + var36, var14 + 1, var13 + var38);
                            }
                        }

                        for (int var37 = -2; var37 <= 2; var37++) {
                            for (int var39 = -2; var39 <= 2; var39++) {
                                if (Math.abs(var37) != 2 || Math.abs(var39) != 2) {
                                    this.placeLeaves(var1, var25 + var37, var14, var13 + var39);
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

    private void placeLeaves(World var1, int var2, int var3, int var4) {
        Block var5 = var1.getBlock(var2, var3, var4);
        if (var5.getMaterial() == Material.AIR || var5.getMaterial() == Material.LEAVES) {
            this.setBlockWithMetadata(var1, var2, var3, var4, Blocks.LEAVES2, 0);
        }
    }
}

