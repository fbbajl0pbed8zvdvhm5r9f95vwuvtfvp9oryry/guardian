package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Facings;
import net.minecraft.world.World;

public class DarkOakTreeFeature extends AbstractTreeFeature {
    public DarkOakTreeFeature(boolean var1) {
        super(var1);
    }

    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        int var4 = var2.nextInt(3) + var2.nextInt(2) + 6;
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

            Block var18 = var1.getBlock(new BlockPos(var3.getX(), var3.getY() - 1, var3.getZ()));
            if ((var18 == Blocks.GRASS || var18 == Blocks.DIRT) && var3.getY() < 256 - var4 - 1) {
                this.setBlock(var1, new BlockPos(var3.getX(), var3.getY() - 1, var3.getZ()), Blocks.DIRT);
                this.setBlock(var1, new BlockPos(var3.getX() + 1, var3.getY() - 1, var3.getZ()), Blocks.DIRT);
                this.setBlock(var1, new BlockPos(var3.getX() + 1, var3.getY() - 1, var3.getZ() + 1), Blocks.DIRT);
                this.setBlock(var1, new BlockPos(var3.getX(), var3.getY() - 1, var3.getZ() + 1), Blocks.DIRT);
                int var19 = var2.nextInt(4);
                int var20 = var4 - var2.nextInt(4);
                int var21 = 2 - var2.nextInt(3);
                int var22 = var3.getX();
                int var11 = var3.getZ();
                int var12 = 0;

                for (int var13 = 0; var13 < var4; var13++) {
                    int var14 = var3.getY() + var13;
                    if (var13 >= var20 && var21 > 0) {
                        var22 += Facings.X_OFFSET[var19];
                        var11 += Facings.Z_OFFSET[var19];
                        var21--;
                    }

                    Block var15 = var1.getBlock(new BlockPos(var22, var14, var11));
                    if (var15.getMaterial() == Material.AIR || var15.getMaterial() == Material.LEAVES) {
                        this.setBlockWithMetadata(var1, new BlockPos(var22, var14, var11), Blocks.LOG2, 1);
                        this.setBlockWithMetadata(var1, new BlockPos(var22 + 1, var14, var11), Blocks.LOG2, 1);
                        this.setBlockWithMetadata(var1, new BlockPos(var22, var14, var11 + 1), Blocks.LOG2, 1);
                        this.setBlockWithMetadata(var1, new BlockPos(var22 + 1, var14, var11 + 1), Blocks.LOG2, 1);
                        var12 = var14;
                    }
                }

                for (int var23 = -2; var23 <= 0; var23++) {
                    for (int var26 = -2; var26 <= 0; var26++) {
                        byte var29 = -1;
                        this.placeLeaves(var1, var22 + var23, var12 + var29, var11 + var26);
                        this.placeLeaves(var1, 1 + var22 - var23, var12 + var29, var11 + var26);
                        this.placeLeaves(var1, var22 + var23, var12 + var29, 1 + var11 - var26);
                        this.placeLeaves(var1, 1 + var22 - var23, var12 + var29, 1 + var11 - var26);
                        if ((var23 > -2 || var26 > -1) && (var23 != -1 || var26 != -2)) {
                            var29 = 1;
                            this.placeLeaves(var1, var22 + var23, var12 + var29, var11 + var26);
                            this.placeLeaves(var1, 1 + var22 - var23, var12 + var29, var11 + var26);
                            this.placeLeaves(var1, var22 + var23, var12 + var29, 1 + var11 - var26);
                            this.placeLeaves(var1, 1 + var22 - var23, var12 + var29, 1 + var11 - var26);
                        }
                    }
                }

                if (var2.nextBoolean()) {
                    this.placeLeaves(var1, var22, var12 + 2, var11);
                    this.placeLeaves(var1, var22 + 1, var12 + 2, var11);
                    this.placeLeaves(var1, var22 + 1, var12 + 2, var11 + 1);
                    this.placeLeaves(var1, var22, var12 + 2, var11 + 1);
                }

                for (int var24 = -3; var24 <= 4; var24++) {
                    for (int var27 = -3; var27 <= 4; var27++) {
                        if ((var24 != -3 || var27 != -3)
                            && (var24 != -3 || var27 != 4)
                            && (var24 != 4 || var27 != -3)
                            && (var24 != 4 || var27 != 4)
                            && (Math.abs(var24) < 3 || Math.abs(var27) < 3)) {
                            this.placeLeaves(var1, var22 + var24, var12, var11 + var27);
                        }
                    }
                }

                for (int var25 = -1; var25 <= 2; var25++) {
                    for (int var28 = -1; var28 <= 2; var28++) {
                        if ((var25 < 0 || var25 > 1 || var28 < 0 || var28 > 1) && var2.nextInt(3) <= 0) {
                            int var31 = var2.nextInt(3) + 2;

                            for (int var16 = 0; var16 < var31; var16++) {
                                this.setBlockWithMetadata(var1, new BlockPos(var3.getX() + var25, var12 - var16 - 1, var3.getZ() + var28), Blocks.LOG2, 1);
                            }

                            for (int var32 = -1; var32 <= 1; var32++) {
                                for (int var17 = -1; var17 <= 1; var17++) {
                                    this.placeLeaves(var1, var22 + var25 + var32, var12 - 0, var11 + var28 + var17);
                                }
                            }

                            for (int var33 = -2; var33 <= 2; var33++) {
                                for (int var34 = -2; var34 <= 2; var34++) {
                                    if (Math.abs(var33) != 2 || Math.abs(var34) != 2) {
                                        this.placeLeaves(var1, var22 + var25 + var33, var12 - 1, var11 + var28 + var34);
                                    }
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
        if (var5.getMaterial() == Material.AIR) {
            this.setBlockWithMetadata(var1, new BlockPos(var2, var3, var4), Blocks.LEAVES2, 1);
        }
    }
}

