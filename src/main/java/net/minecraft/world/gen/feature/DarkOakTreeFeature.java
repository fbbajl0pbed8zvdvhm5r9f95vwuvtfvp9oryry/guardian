package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.PlanksBlock__Variant;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Plane;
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
                            if (!this.canReplace(var1.getBlockState(new BlockPos(var8, var6, var9)).getBlock())) {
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

            Block var18 = var1.getBlockState(var3.down()).getBlock();
            if ((var18 == Blocks.GRASS || var18 == Blocks.DIRT) && var3.getY() < 256 - var4 - 1) {
                this.setBlock(var1, var3.down(), Blocks.DIRT);
                this.setBlock(var1, var3.add(1, -1, 0), Blocks.DIRT);
                this.setBlock(var1, var3.add(1, -1, 1), Blocks.DIRT);
                this.setBlock(var1, var3.add(0, -1, 1), Blocks.DIRT);
                Direction var19 = Direction__Plane.HORIZONTAL.pick(var2);
                int var20 = var4 - var2.nextInt(4);
                int var21 = 2 - var2.nextInt(3);
                int var10 = var3.getX();
                int var11 = var3.getZ();
                int var12 = 0;

                for (int var13 = 0; var13 < var4; var13++) {
                    int var14 = var3.getY() + var13;
                    if (var13 >= var20 && var21 > 0) {
                        var10 += var19.getOffsetX();
                        var11 += var19.getOffsetZ();
                        var21--;
                    }

                    BlockPos var15 = new BlockPos(var10, var14, var11);
                    Material var16 = var1.getBlockState(var15).getBlock().getMaterial();
                    if (var16 == Material.AIR || var16 == Material.LEAVES) {
                        this.setBlockWithMetadata(var1, var15, Blocks.LOG2, PlanksBlock__Variant.DARK_OAK.getId() - 4);
                        this.setBlockWithMetadata(var1, var15.east(), Blocks.LOG2, PlanksBlock__Variant.DARK_OAK.getId() - 4);
                        this.setBlockWithMetadata(var1, var15.south(), Blocks.LOG2, PlanksBlock__Variant.DARK_OAK.getId() - 4);
                        this.setBlockWithMetadata(var1, var15.east().south(), Blocks.LOG2, PlanksBlock__Variant.DARK_OAK.getId() - 4);
                        var12 = var14;
                    }
                }

                for (int var22 = -2; var22 <= 0; var22++) {
                    for (int var25 = -2; var25 <= 0; var25++) {
                        byte var28 = -1;
                        this.placeLeaves(var1, var10 + var22, var12 + var28, var11 + var25);
                        this.placeLeaves(var1, 1 + var10 - var22, var12 + var28, var11 + var25);
                        this.placeLeaves(var1, var10 + var22, var12 + var28, 1 + var11 - var25);
                        this.placeLeaves(var1, 1 + var10 - var22, var12 + var28, 1 + var11 - var25);
                        if ((var22 > -2 || var25 > -1) && (var22 != -1 || var25 != -2)) {
                            var28 = 1;
                            this.placeLeaves(var1, var10 + var22, var12 + var28, var11 + var25);
                            this.placeLeaves(var1, 1 + var10 - var22, var12 + var28, var11 + var25);
                            this.placeLeaves(var1, var10 + var22, var12 + var28, 1 + var11 - var25);
                            this.placeLeaves(var1, 1 + var10 - var22, var12 + var28, 1 + var11 - var25);
                        }
                    }
                }

                if (var2.nextBoolean()) {
                    this.placeLeaves(var1, var10, var12 + 2, var11);
                    this.placeLeaves(var1, var10 + 1, var12 + 2, var11);
                    this.placeLeaves(var1, var10 + 1, var12 + 2, var11 + 1);
                    this.placeLeaves(var1, var10, var12 + 2, var11 + 1);
                }

                for (int var23 = -3; var23 <= 4; var23++) {
                    for (int var26 = -3; var26 <= 4; var26++) {
                        if ((var23 != -3 || var26 != -3)
                            && (var23 != -3 || var26 != 4)
                            && (var23 != 4 || var26 != -3)
                            && (var23 != 4 || var26 != 4)
                            && (Math.abs(var23) < 3 || Math.abs(var26) < 3)) {
                            this.placeLeaves(var1, var10 + var23, var12, var11 + var26);
                        }
                    }
                }

                for (int var24 = -1; var24 <= 2; var24++) {
                    for (int var27 = -1; var27 <= 2; var27++) {
                        if ((var24 < 0 || var24 > 1 || var27 < 0 || var27 > 1) && var2.nextInt(3) <= 0) {
                            int var30 = var2.nextInt(3) + 2;

                            for (int var31 = 0; var31 < var30; var31++) {
                                this.setBlockWithMetadata(
                                    var1,
                                    new BlockPos(var3.getX() + var24, var12 - var31 - 1, var3.getZ() + var27),
                                    Blocks.LOG2,
                                    PlanksBlock__Variant.DARK_OAK.getId() - 4
                                );
                            }

                            for (int var32 = -1; var32 <= 1; var32++) {
                                for (int var17 = -1; var17 <= 1; var17++) {
                                    this.placeLeaves(var1, var10 + var24 + var32, var12 - 0, var11 + var27 + var17);
                                }
                            }

                            for (int var33 = -2; var33 <= 2; var33++) {
                                for (int var34 = -2; var34 <= 2; var34++) {
                                    if (Math.abs(var33) != 2 || Math.abs(var34) != 2) {
                                        this.placeLeaves(var1, var10 + var24 + var33, var12 - 1, var11 + var27 + var34);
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
        Block var5 = var1.getBlockState(new BlockPos(var2, var3, var4)).getBlock();
        if (var5.getMaterial() == Material.AIR) {
            this.setBlockWithMetadata(var1, new BlockPos(var2, var3, var4), Blocks.LEAVES2, 1);
        }
    }
}

