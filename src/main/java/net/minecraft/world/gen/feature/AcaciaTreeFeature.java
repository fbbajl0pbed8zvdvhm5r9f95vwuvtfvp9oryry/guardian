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

public class AcaciaTreeFeature extends FoliageFeature {
    private static final BlockState LOG = Blocks.LOG2.getDefaultState().with(Log2Block.VARIANT, class_2202.ACACIA);
    private static final BlockState LEAVES = Blocks.LEAVES2.getDefaultState().with(Leaves2Block.VARIANT, class_2202.ACACIA);

    public AcaciaTreeFeature(boolean var1) {
        super(var1);
    }

    @Override
    public boolean generate(World var1, Random var2, BlockPos var3) {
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

                class_2553 var8 = new class_2553();

                for (int var9 = var3.getX() - var7; var9 <= var3.getX() + var7 && var5; var9++) {
                    for (int var10 = var3.getZ() - var7; var10 <= var3.getZ() + var7 && var5; var10++) {
                        if (var6 < 0 || var6 >= 256) {
                            var5 = false;
                        } else if (!this.isBlockReplaceable(var1.getBlockState(var8.method_10512(var9, var6, var10)).getBlock())) {
                            var5 = false;
                        }
                    }
                }
            }

            if (!var5) {
                return false;
            }

            Block var20 = var1.getBlockState(var3.down()).getBlock();
            if ((var20 == Blocks.GRASS || var20 == Blocks.DIRT) && var3.getY() < 256 - var4 - 1) {
                this.setDirt(var1, var3.down());
                Direction var21 = class_2560.HORIZONTAL.method_10551(var2);
                int var22 = var4 - var2.nextInt(4) - 1;
                int var23 = 3 - var2.nextInt(3);
                int var24 = var3.getX();
                int var11 = var3.getZ();
                int var12 = 0;

                for (int var13 = 0; var13 < var4; var13++) {
                    int var14 = var3.getY() + var13;
                    if (var13 >= var22 && var23 > 0) {
                        var24 += var21.getOffsetX();
                        var11 += var21.getOffsetZ();
                        var23--;
                    }

                    BlockPos var15 = new BlockPos(var24, var14, var11);
                    Material var16 = var1.getBlockState(var15).getBlock().getMaterial();
                    if (var16 == Material.AIR || var16 == Material.FOLIAGE) {
                        this.setAcaciaLog(var1, var15);
                        var12 = var14;
                    }
                }

                BlockPos var28 = new BlockPos(var24, var12, var11);

                for (int var31 = -3; var31 <= 3; var31++) {
                    for (int var34 = -3; var34 <= 3; var34++) {
                        if (Math.abs(var31) != 3 || Math.abs(var34) != 3) {
                            this.setAcaciaLeaves(var1, var28.add(var31, 0, var34));
                        }
                    }
                }

                var28 = var28.up();

                for (int var32 = -1; var32 <= 1; var32++) {
                    for (int var35 = -1; var35 <= 1; var35++) {
                        this.setAcaciaLeaves(var1, var28.add(var32, 0, var35));
                    }
                }

                this.setAcaciaLeaves(var1, var28.east(2));
                this.setAcaciaLeaves(var1, var28.west(2));
                this.setAcaciaLeaves(var1, var28.south(2));
                this.setAcaciaLeaves(var1, var28.north(2));
                var24 = var3.getX();
                var11 = var3.getZ();
                Direction var30 = class_2560.HORIZONTAL.method_10551(var2);
                if (var30 != var21) {
                    int var33 = var22 - var2.nextInt(2) - 1;
                    int var36 = 1 + var2.nextInt(3);
                    var12 = 0;

                    for (int var37 = var33; var37 < var4 && var36 > 0; var36--) {
                        if (var37 >= 1) {
                            int var17 = var3.getY() + var37;
                            var24 += var30.getOffsetX();
                            var11 += var30.getOffsetZ();
                            BlockPos var18 = new BlockPos(var24, var17, var11);
                            Material var19 = var1.getBlockState(var18).getBlock().getMaterial();
                            if (var19 == Material.AIR || var19 == Material.FOLIAGE) {
                                this.setAcaciaLog(var1, var18);
                                var12 = var17;
                            }
                        }

                        var37++;
                    }

                    if (var12 > 0) {
                        BlockPos var38 = new BlockPos(var24, var12, var11);

                        for (int var40 = -2; var40 <= 2; var40++) {
                            for (int var42 = -2; var42 <= 2; var42++) {
                                if (Math.abs(var40) != 2 || Math.abs(var42) != 2) {
                                    this.setAcaciaLeaves(var1, var38.add(var40, 0, var42));
                                }
                            }
                        }

                        var38 = var38.up();

                        for (int var41 = -1; var41 <= 1; var41++) {
                            for (int var43 = -1; var43 <= 1; var43++) {
                                this.setAcaciaLeaves(var1, var38.add(var41, 0, var43));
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

    private void setAcaciaLog(World var1, BlockPos var2) {
        this.setBlockStateWithoutUpdatingNeighbors(var1, var2, LOG);
    }

    private void setAcaciaLeaves(World var1, BlockPos var2) {
        Material var3 = var1.getBlockState(var2).getBlock().getMaterial();
        if (var3 == Material.AIR || var3 == Material.FOLIAGE) {
            this.setBlockStateWithoutUpdatingNeighbors(var1, var2, LEAVES);
        }
    }
}

