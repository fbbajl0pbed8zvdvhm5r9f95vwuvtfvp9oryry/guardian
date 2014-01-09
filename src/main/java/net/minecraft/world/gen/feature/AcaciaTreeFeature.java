package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Facings;
import net.minecraft.world.World;

public class AcaciaTreeFeature extends AbstractTreeFeature {
    public AcaciaTreeFeature(boolean var1) {
        super(var1);
    }

    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        int var4 = var2.nextInt(3) + var2.nextInt(3) + 5;
        boolean var5 = true;
        if (var3.getY() >= 1 && var3.getY() + var4 + 1 <= 256) {
            for (int var6 = var3.getY(); var6 <= var3.getY() + 1 + var4; var6++) {
                byte var7 = 1;
                if (var6 == var3.getY()) {
                    var7 = 0;
                }

                if (var6 >= var3.getY() + 1 + var4 - 2) {
                    var7 = 2;
                }

                for (int var8 = var3.getX() - var7; var8 <= var3.getX() + var7 && var5; var8++) {
                    for (int var9 = var3.getZ() - var7; var9 <= var3.getZ() + var7 && var5; var9++) {
                        if (var6 >= 0 && var6 < 256) {
                            Block var10 = var1.getBlock(new BlockPos(var8, var6, var9));
                            if (!this.canReplace(var10)) {
                                var5 = false;
                            }
                        } else {
                            var5 = false;
                        }
                    }
                }
            }

            if (!var5) {
                return false;
            }

            Block var19 = var1.getBlock(new BlockPos(var3.getX(), var3.getY() - 1, var3.getZ()));
            if ((var19 == Blocks.GRASS || var19 == Blocks.DIRT) && var3.getY() < 256 - var4 - 1) {
                this.setBlock(var1, new BlockPos(var3.getX(), var3.getY() - 1, var3.getZ()), Blocks.DIRT);
                int var20 = var2.nextInt(4);
                int var21 = var4 - var2.nextInt(4) - 1;
                int var22 = 3 - var2.nextInt(3);
                int var23 = var3.getX();
                int var11 = var3.getZ();
                int var12 = 0;

                for (int var13 = 0; var13 < var4; var13++) {
                    int var14 = var3.getY() + var13;
                    if (var13 >= var21 && var22 > 0) {
                        var23 += Facings.X_OFFSET[var20];
                        var11 += Facings.Z_OFFSET[var20];
                        var22--;
                    }

                    Block var15 = var1.getBlock(new BlockPos(var23, var14, var11));
                    if (var15.getMaterial() == Material.AIR || var15.getMaterial() == Material.LEAVES) {
                        this.setBlockWithMetadata(var1, new BlockPos(var23, var14, var11), Blocks.LOG2, 0);
                        var12 = var14;
                    }
                }

                for (int var27 = -1; var27 <= 1; var27++) {
                    for (int var30 = -1; var30 <= 1; var30++) {
                        this.placeLeaves(var1, var23 + var27, var12 + 1, var11 + var30);
                    }
                }

                this.placeLeaves(var1, var23 + 2, var12 + 1, var11);
                this.placeLeaves(var1, var23 - 2, var12 + 1, var11);
                this.placeLeaves(var1, var23, var12 + 1, var11 + 2);
                this.placeLeaves(var1, var23, var12 + 1, var11 - 2);

                for (int var28 = -3; var28 <= 3; var28++) {
                    for (int var31 = -3; var31 <= 3; var31++) {
                        if (Math.abs(var28) != 3 || Math.abs(var31) != 3) {
                            this.placeLeaves(var1, var23 + var28, var12, var11 + var31);
                        }
                    }
                }

                var23 = var3.getX();
                var11 = var3.getZ();
                int var29 = var2.nextInt(4);
                if (var29 != var20) {
                    int var32 = var21 - var2.nextInt(2) - 1;
                    int var33 = 1 + var2.nextInt(3);
                    var12 = 0;

                    for (int var16 = var32; var16 < var4 && var33 > 0; var33--) {
                        if (var16 >= 1) {
                            int var17 = var3.getY() + var16;
                            var23 += Facings.X_OFFSET[var29];
                            var11 += Facings.Z_OFFSET[var29];
                            Block var18 = var1.getBlock(new BlockPos(var23, var17, var11));
                            if (var18.getMaterial() == Material.AIR || var18.getMaterial() == Material.LEAVES) {
                                this.setBlockWithMetadata(var1, new BlockPos(var23, var17, var11), Blocks.LOG2, 0);
                                var12 = var17;
                            }
                        }

                        var16++;
                    }

                    if (var12 > 0) {
                        for (int var34 = -1; var34 <= 1; var34++) {
                            for (int var36 = -1; var36 <= 1; var36++) {
                                this.placeLeaves(var1, var23 + var34, var12 + 1, var11 + var36);
                            }
                        }

                        for (int var35 = -2; var35 <= 2; var35++) {
                            for (int var37 = -2; var37 <= 2; var37++) {
                                if (Math.abs(var35) != 2 || Math.abs(var37) != 2) {
                                    this.placeLeaves(var1, var23 + var35, var12, var11 + var37);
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
        Block var5 = var1.getBlock(new BlockPos(var2, var3, var4));
        if (var5.getMaterial() == Material.AIR || var5.getMaterial() == Material.LEAVES) {
            this.setBlockWithMetadata(var1, new BlockPos(var2, var3, var4), Blocks.LEAVES2, 0);
        }
    }
}

