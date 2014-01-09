package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SwampTreeFeature extends AbstractTreeFeature {
    public SwampTreeFeature() {
        super(false);
    }

    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        int var4 = var2.nextInt(4) + 5;

        while (var1.getBlock(new BlockPos(var3.getX(), var3.getY() - 1, var3.getZ())).getMaterial() == Material.WATER) {
            var3 = var3.down();
        }

        boolean var5 = true;
        if (var3.getY() >= 1 && var3.getY() + var4 + 1 <= 256) {
            for (int var6 = var3.getY(); var6 <= var3.getY() + 1 + var4; var6++) {
                byte var7 = 1;
                if (var6 == var3.getY()) {
                    var7 = 0;
                }

                if (var6 >= var3.getY() + 1 + var4 - 2) {
                    var7 = 3;
                }

                for (int var8 = var3.getX() - var7; var8 <= var3.getX() + var7 && var5; var8++) {
                    for (int var9 = var3.getZ() - var7; var9 <= var3.getZ() + var7 && var5; var9++) {
                        if (var6 >= 0 && var6 < 256) {
                            Block var10 = var1.getBlock(new BlockPos(var8, var6, var9));
                            if (var10.getMaterial() != Material.AIR && var10.getMaterial() != Material.LEAVES) {
                                if (var10 != Blocks.WATER && var10 != Blocks.FLOWING_WATER) {
                                    var5 = false;
                                } else if (var6 > var3.getY()) {
                                    var5 = false;
                                }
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

            Block var14 = var1.getBlock(new BlockPos(var3.getX(), var3.getY() - 1, var3.getZ()));
            if ((var14 == Blocks.GRASS || var14 == Blocks.DIRT) && var3.getY() < 256 - var4 - 1) {
                this.setBlock(var1, new BlockPos(var3.getX(), var3.getY() - 1, var3.getZ()), Blocks.DIRT);

                for (int var15 = var3.getY() - 3 + var4; var15 <= var3.getY() + var4; var15++) {
                    int var18 = var15 - (var3.getY() + var4);
                    int var21 = 2 - var18 / 2;

                    for (int var23 = var3.getX() - var21; var23 <= var3.getX() + var21; var23++) {
                        int var11 = var23 - var3.getX();

                        for (int var12 = var3.getZ() - var21; var12 <= var3.getZ() + var21; var12++) {
                            int var13 = var12 - var3.getZ();
                            if ((Math.abs(var11) != var21 || Math.abs(var13) != var21 || var2.nextInt(2) != 0 && var18 != 0)
                                && !var1.getBlock(new BlockPos(var23, var15, var12)).isOpaque()) {
                                this.setBlock(var1, new BlockPos(var23, var15, var12), Blocks.LEAVES);
                            }
                        }
                    }
                }

                for (int var16 = 0; var16 < var4; var16++) {
                    Block var19 = var1.getBlock(new BlockPos(var3.getX(), var3.getY() + var16, var3.getZ()));
                    if (var19.getMaterial() == Material.AIR || var19.getMaterial() == Material.LEAVES || var19 == Blocks.FLOWING_WATER || var19 == Blocks.WATER
                        )
                     {
                        this.setBlock(var1, new BlockPos(var3.getX(), var3.getY() + var16, var3.getZ()), Blocks.LOG);
                    }
                }

                for (int var17 = var3.getY() - 3 + var4; var17 <= var3.getY() + var4; var17++) {
                    int var20 = var17 - (var3.getY() + var4);
                    int var22 = 2 - var20 / 2;

                    for (int var24 = var3.getX() - var22; var24 <= var3.getX() + var22; var24++) {
                        for (int var25 = var3.getZ() - var22; var25 <= var3.getZ() + var22; var25++) {
                            if (var1.getBlock(new BlockPos(var24, var17, var25)).getMaterial() == Material.LEAVES) {
                                if (var2.nextInt(4) == 0 && var1.getBlock(new BlockPos(var24 - 1, var17, var25)).getMaterial() == Material.AIR) {
                                    this.placeVines(var1, var24 - 1, var17, var25, 8);
                                }

                                if (var2.nextInt(4) == 0 && var1.getBlock(new BlockPos(var24 + 1, var17, var25)).getMaterial() == Material.AIR) {
                                    this.placeVines(var1, var24 + 1, var17, var25, 2);
                                }

                                if (var2.nextInt(4) == 0 && var1.getBlock(new BlockPos(var24, var17, var25 - 1)).getMaterial() == Material.AIR) {
                                    this.placeVines(var1, var24, var17, var25 - 1, 1);
                                }

                                if (var2.nextInt(4) == 0 && var1.getBlock(new BlockPos(var24, var17, var25 + 1)).getMaterial() == Material.AIR) {
                                    this.placeVines(var1, var24, var17, var25 + 1, 4);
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
        this.setBlockWithMetadata(var1, new BlockPos(var2, var3, var4), Blocks.VINE, var5);

        for (int var6 = 4; var1.getBlock(new BlockPos(var2, --var3, var4)).getMaterial() == Material.AIR && var6 > 0; var6--) {
            this.setBlockWithMetadata(var1, new BlockPos(var2, var3, var4), Blocks.VINE, var5);
        }
    }
}

