package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.VineBlock;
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

        while (var1.getBlockState(var3.down()).getBlock().getMaterial() == Material.WATER) {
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
                            Block var10 = var1.getBlockState(new BlockPos(var8, var6, var9)).getBlock();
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

            Block var17 = var1.getBlockState(var3.down()).getBlock();
            if ((var17 == Blocks.GRASS || var17 == Blocks.DIRT) && var3.getY() < 256 - var4 - 1) {
                this.setBlock(var1, var3.down(), Blocks.DIRT);

                for (int var18 = var3.getY() - 3 + var4; var18 <= var3.getY() + var4; var18++) {
                    int var21 = var18 - (var3.getY() + var4);
                    int var24 = 2 - var21 / 2;

                    for (int var26 = var3.getX() - var24; var26 <= var3.getX() + var24; var26++) {
                        int var11 = var26 - var3.getX();

                        for (int var12 = var3.getZ() - var24; var12 <= var3.getZ() + var24; var12++) {
                            int var13 = var12 - var3.getZ();
                            if (Math.abs(var11) != var24 || Math.abs(var13) != var24 || var2.nextInt(2) != 0 && var21 != 0) {
                                BlockPos var14 = new BlockPos(var26, var18, var12);
                                if (!var1.getBlockState(var14).getBlock().isOpaque()) {
                                    this.setBlock(var1, var14, Blocks.LEAVES);
                                }
                            }
                        }
                    }
                }

                for (int var19 = 0; var19 < var4; var19++) {
                    Block var22 = var1.getBlockState(var3.up(var19)).getBlock();
                    if (var22.getMaterial() == Material.AIR || var22.getMaterial() == Material.LEAVES || var22 == Blocks.FLOWING_WATER || var22 == Blocks.WATER
                        )
                     {
                        this.setBlock(var1, var3.up(var19), Blocks.LOG);
                    }
                }

                for (int var20 = var3.getY() - 3 + var4; var20 <= var3.getY() + var4; var20++) {
                    int var23 = var20 - (var3.getY() + var4);
                    int var25 = 2 - var23 / 2;

                    for (int var27 = var3.getX() - var25; var27 <= var3.getX() + var25; var27++) {
                        for (int var28 = var3.getZ() - var25; var28 <= var3.getZ() + var25; var28++) {
                            BlockPos var29 = new BlockPos(var27, var20, var28);
                            if (var1.getBlockState(var29).getBlock().getMaterial() == Material.LEAVES) {
                                BlockPos var30 = var29.west();
                                BlockPos var31 = var29.east();
                                BlockPos var15 = var29.north();
                                BlockPos var16 = var29.south();
                                if (var2.nextInt(4) == 0 && var1.getBlockState(var30).getBlock().getMaterial() == Material.AIR) {
                                    this.placeVines(var1, var30, VineBlock.EAST_METADATA);
                                }

                                if (var2.nextInt(4) == 0 && var1.getBlockState(var31).getBlock().getMaterial() == Material.AIR) {
                                    this.placeVines(var1, var31, VineBlock.WEST_METADATA);
                                }

                                if (var2.nextInt(4) == 0 && var1.getBlockState(var15).getBlock().getMaterial() == Material.AIR) {
                                    this.placeVines(var1, var15, VineBlock.SOUTH_METADATA);
                                }

                                if (var2.nextInt(4) == 0 && var1.getBlockState(var16).getBlock().getMaterial() == Material.AIR) {
                                    this.placeVines(var1, var16, VineBlock.NORTH_METADATA);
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

    private void placeVines(World var1, BlockPos var2, int var3) {
        this.setBlockWithMetadata(var1, var2, Blocks.VINE, var3);
        int var4 = 4;

        for (BlockPos var5 = var2.down(); var1.getBlockState(var5).getBlock().getMaterial() == Material.AIR && var4 > 0; var4--) {
            this.setBlockWithMetadata(var1, var5, Blocks.VINE, var3);
            var5 = var5.down();
        }
    }
}

