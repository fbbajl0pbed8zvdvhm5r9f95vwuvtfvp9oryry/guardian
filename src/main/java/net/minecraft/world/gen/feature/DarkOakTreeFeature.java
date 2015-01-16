package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.class_2202;
import net.minecraft.class_2553;
import net.minecraft.class_2560;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.Leaves2Block;
import net.minecraft.block.Log2Block;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class DarkOakTreeFeature extends FoliageFeature {
    private static final BlockState LOG = Blocks.LOG2.getDefaultState().with(Log2Block.VARIANT, class_2202.DARK_OAK);
    private static final BlockState LEAVES = Blocks.LEAVES2.getDefaultState().with(Leaves2Block.VARIANT, class_2202.DARK_OAK);

    public DarkOakTreeFeature(boolean var1) {
        super(var1);
    }

    @Override
    public boolean generate(World var1, Random var2, BlockPos var3) {
        int var4 = var2.nextInt(3) + var2.nextInt(2) + 6;
        int var5 = var3.getX();
        int var6 = var3.getY();
        int var7 = var3.getZ();
        if (var6 >= 1 && var6 + var4 + 1 < 256) {
            BlockPos var8 = var3.down();
            Block var9 = var1.getBlockState(var8).getBlock();
            if (var9 != Blocks.GRASS && var9 != Blocks.DIRT) {
                return false;
            }

            if (!this.isAreaAboveClear(var1, var3, var4)) {
                return false;
            }

            this.setDirt(var1, var8);
            this.setDirt(var1, var8.east());
            this.setDirt(var1, var8.south());
            this.setDirt(var1, var8.south().east());
            Direction var10 = class_2560.HORIZONTAL.method_10551(var2);
            int var11 = var4 - var2.nextInt(4);
            int var12 = 2 - var2.nextInt(3);
            int var13 = var5;
            int var14 = var7;
            int var15 = var6 + var4 - 1;

            for (int var16 = 0; var16 < var4; var16++) {
                if (var16 >= var11 && var12 > 0) {
                    var13 += var10.getOffsetX();
                    var14 += var10.getOffsetZ();
                    var12--;
                }

                int var17 = var6 + var16;
                BlockPos var18 = new BlockPos(var13, var17, var14);
                Material var19 = var1.getBlockState(var18).getBlock().getMaterial();
                if (var19 == Material.AIR || var19 == Material.FOLIAGE) {
                    this.setDarkOakLog(var1, var18);
                    this.setDarkOakLog(var1, var18.east());
                    this.setDarkOakLog(var1, var18.south());
                    this.setDarkOakLog(var1, var18.east().south());
                }
            }

            for (int var21 = -2; var21 <= 0; var21++) {
                for (int var24 = -2; var24 <= 0; var24++) {
                    byte var27 = -1;
                    this.setDarkOakLeaves(var1, var13 + var21, var15 + var27, var14 + var24);
                    this.setDarkOakLeaves(var1, 1 + var13 - var21, var15 + var27, var14 + var24);
                    this.setDarkOakLeaves(var1, var13 + var21, var15 + var27, 1 + var14 - var24);
                    this.setDarkOakLeaves(var1, 1 + var13 - var21, var15 + var27, 1 + var14 - var24);
                    if ((var21 > -2 || var24 > -1) && (var21 != -1 || var24 != -2)) {
                        var27 = 1;
                        this.setDarkOakLeaves(var1, var13 + var21, var15 + var27, var14 + var24);
                        this.setDarkOakLeaves(var1, 1 + var13 - var21, var15 + var27, var14 + var24);
                        this.setDarkOakLeaves(var1, var13 + var21, var15 + var27, 1 + var14 - var24);
                        this.setDarkOakLeaves(var1, 1 + var13 - var21, var15 + var27, 1 + var14 - var24);
                    }
                }
            }

            if (var2.nextBoolean()) {
                this.setDarkOakLeaves(var1, var13, var15 + 2, var14);
                this.setDarkOakLeaves(var1, var13 + 1, var15 + 2, var14);
                this.setDarkOakLeaves(var1, var13 + 1, var15 + 2, var14 + 1);
                this.setDarkOakLeaves(var1, var13, var15 + 2, var14 + 1);
            }

            for (int var22 = -3; var22 <= 4; var22++) {
                for (int var25 = -3; var25 <= 4; var25++) {
                    if ((var22 != -3 || var25 != -3)
                        && (var22 != -3 || var25 != 4)
                        && (var22 != 4 || var25 != -3)
                        && (var22 != 4 || var25 != 4)
                        && (Math.abs(var22) < 3 || Math.abs(var25) < 3)) {
                        this.setDarkOakLeaves(var1, var13 + var22, var15, var14 + var25);
                    }
                }
            }

            for (int var23 = -1; var23 <= 2; var23++) {
                for (int var26 = -1; var26 <= 2; var26++) {
                    if ((var23 < 0 || var23 > 1 || var26 < 0 || var26 > 1) && var2.nextInt(3) <= 0) {
                        int var29 = var2.nextInt(3) + 2;

                        for (int var30 = 0; var30 < var29; var30++) {
                            this.setDarkOakLog(var1, new BlockPos(var5 + var23, var15 - var30 - 1, var7 + var26));
                        }

                        for (int var31 = -1; var31 <= 1; var31++) {
                            for (int var20 = -1; var20 <= 1; var20++) {
                                this.setDarkOakLeaves(var1, var13 + var23 + var31, var15, var14 + var26 + var20);
                            }
                        }

                        for (int var32 = -2; var32 <= 2; var32++) {
                            for (int var33 = -2; var33 <= 2; var33++) {
                                if (Math.abs(var32) != 2 || Math.abs(var33) != 2) {
                                    this.setDarkOakLeaves(var1, var13 + var23 + var32, var15 - 1, var14 + var26 + var33);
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
    }

    private boolean isAreaAboveClear(World var1, BlockPos var2, int var3) {
        int var4 = var2.getX();
        int var5 = var2.getY();
        int var6 = var2.getZ();
        class_2553 var7 = new class_2553();

        for (int var8 = 0; var8 <= var3 + 1; var8++) {
            byte var9 = 1;
            if (var8 == 0) {
                var9 = 0;
            }

            if (var8 >= var3 - 1) {
                var9 = 2;
            }

            for (int var10 = -var9; var10 <= var9; var10++) {
                for (int var11 = -var9; var11 <= var9; var11++) {
                    if (!this.isBlockReplaceable(var1.getBlockState(var7.method_10512(var4 + var10, var5 + var8, var6 + var11)).getBlock())) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    private void setDarkOakLog(World var1, BlockPos var2) {
        if (this.isBlockReplaceable(var1.getBlockState(var2).getBlock())) {
            this.setBlockStateWithoutUpdatingNeighbors(var1, var2, LOG);
        }
    }

    private void setDarkOakLeaves(World var1, int var2, int var3, int var4) {
        BlockPos var5 = new BlockPos(var2, var3, var4);
        Block var6 = var1.getBlockState(var5).getBlock();
        if (var6.getMaterial() == Material.AIR) {
            this.setBlockStateWithoutUpdatingNeighbors(var1, var5, LEAVES);
        }
    }
}

