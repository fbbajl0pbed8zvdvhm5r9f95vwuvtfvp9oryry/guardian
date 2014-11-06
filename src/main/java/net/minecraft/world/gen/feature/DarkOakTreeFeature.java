package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.PlanksBlock__Variant;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos__Mutable;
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

                BlockPos__Mutable var8 = new BlockPos__Mutable();

                for (int var9 = var3.getX() - var7; var9 <= var3.getX() + var7 && var5; var9++) {
                    for (int var10 = var3.getZ() - var7; var10 <= var3.getZ() + var7 && var5; var10++) {
                        if (var6 < 0 || var6 >= 256) {
                            var5 = false;
                        } else if (!this.canReplace(var1.getBlockState(var8.set(var9, var6, var10)).getBlock())) {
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
                this.placeDirt(var1, var3.down());
                this.placeDirt(var1, var3.add(1, -1, 0));
                this.placeDirt(var1, var3.add(1, -1, 1));
                this.placeDirt(var1, var3.add(0, -1, 1));
                Direction var19 = Direction__Plane.HORIZONTAL.pick(var2);
                int var20 = var4 - var2.nextInt(4);
                int var21 = 2 - var2.nextInt(3);
                int var22 = var3.getX();
                int var11 = var3.getZ();
                int var12 = 0;

                for (int var13 = 0; var13 < var4; var13++) {
                    int var14 = var3.getY() + var13;
                    if (var13 >= var20 && var21 > 0) {
                        var22 += var19.getOffsetX();
                        var11 += var19.getOffsetZ();
                        var21--;
                    }

                    BlockPos var15 = new BlockPos(var22, var14, var11);
                    Material var16 = var1.getBlockState(var15).getBlock().getMaterial();
                    if (var16 == Material.AIR || var16 == Material.LEAVES) {
                        this.setBlockWithMetadata(var1, var15, Blocks.LOG2, PlanksBlock__Variant.DARK_OAK.getId() - 4);
                        this.setBlockWithMetadata(var1, var15.east(), Blocks.LOG2, PlanksBlock__Variant.DARK_OAK.getId() - 4);
                        this.setBlockWithMetadata(var1, var15.south(), Blocks.LOG2, PlanksBlock__Variant.DARK_OAK.getId() - 4);
                        this.setBlockWithMetadata(var1, var15.east().south(), Blocks.LOG2, PlanksBlock__Variant.DARK_OAK.getId() - 4);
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

                            for (int var32 = 0; var32 < var31; var32++) {
                                this.setBlockWithMetadata(
                                    var1,
                                    new BlockPos(var3.getX() + var25, var12 - var32 - 1, var3.getZ() + var28),
                                    Blocks.LOG2,
                                    PlanksBlock__Variant.DARK_OAK.getId() - 4
                                );
                            }

                            for (int var33 = -1; var33 <= 1; var33++) {
                                for (int var17 = -1; var17 <= 1; var17++) {
                                    this.placeLeaves(var1, var22 + var25 + var33, var12 - 0, var11 + var28 + var17);
                                }
                            }

                            for (int var34 = -2; var34 <= 2; var34++) {
                                for (int var35 = -2; var35 <= 2; var35++) {
                                    if (Math.abs(var34) != 2 || Math.abs(var35) != 2) {
                                        this.placeLeaves(var1, var22 + var25 + var34, var12 - 1, var11 + var28 + var35);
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

