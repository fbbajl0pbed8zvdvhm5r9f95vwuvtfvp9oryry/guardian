package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SpruceTreeFeature extends AbstractTreeFeature {
    public SpruceTreeFeature(boolean var1) {
        super(var1);
    }

    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        int var4 = var2.nextInt(4) + 6;
        int var5 = 1 + var2.nextInt(2);
        int var6 = var4 - var5;
        int var7 = 2 + var2.nextInt(2);
        boolean var8 = true;
        if (var3.getY() >= 1 && var3.getY() + var4 + 1 <= 256) {
            for (int var9 = var3.getY(); var9 <= var3.getY() + 1 + var4 && var8; var9++) {
                int var10 = 1;
                if (var9 - var3.getY() < var5) {
                    var10 = 0;
                } else {
                    var10 = var7;
                }

                for (int var11 = var3.getX() - var10; var11 <= var3.getX() + var10 && var8; var11++) {
                    for (int var12 = var3.getZ() - var10; var12 <= var3.getZ() + var10 && var8; var12++) {
                        if (var9 >= 0 && var9 < 256) {
                            Block var13 = var1.getBlock(new BlockPos(var11, var9, var12));
                            if (var13.getMaterial() != Material.AIR && var13.getMaterial() != Material.LEAVES) {
                                var8 = false;
                            }
                        } else {
                            var8 = false;
                        }
                    }
                }
            }

            if (!var8) {
                return false;
            }

            Block var19 = var1.getBlock(new BlockPos(var3.getX(), var3.getY() - 1, var3.getZ()));
            if ((var19 == Blocks.GRASS || var19 == Blocks.DIRT || var19 == Blocks.FARMLAND) && var3.getY() < 256 - var4 - 1) {
                this.setBlock(var1, new BlockPos(var3.getX(), var3.getY() - 1, var3.getZ()), Blocks.DIRT);
                int var21 = var2.nextInt(2);
                int var22 = 1;
                byte var23 = 0;

                for (int var24 = 0; var24 <= var6; var24++) {
                    int var14 = var3.getY() + var4 - var24;

                    for (int var15 = var3.getX() - var21; var15 <= var3.getX() + var21; var15++) {
                        int var16 = var15 - var3.getX();

                        for (int var17 = var3.getZ() - var21; var17 <= var3.getZ() + var21; var17++) {
                            int var18 = var17 - var3.getZ();
                            if ((Math.abs(var16) != var21 || Math.abs(var18) != var21 || var21 <= 0)
                                && !var1.getBlock(new BlockPos(var15, var14, var17)).isOpaque()) {
                                this.setBlockWithMetadata(var1, new BlockPos(var15, var14, var17), Blocks.LEAVES, 1);
                            }
                        }
                    }

                    if (var21 >= var22) {
                        var21 = var23;
                        var23 = 1;
                        if (++var22 > var7) {
                            var22 = var7;
                        }
                    } else {
                        var21++;
                    }
                }

                int var25 = var2.nextInt(3);

                for (int var26 = 0; var26 < var4 - var25; var26++) {
                    Block var27 = var1.getBlock(new BlockPos(var3.getX(), var3.getY() + var26, var3.getZ()));
                    if (var27.getMaterial() == Material.AIR || var27.getMaterial() == Material.LEAVES) {
                        this.setBlockWithMetadata(var1, new BlockPos(var3.getX(), var3.getY() + var26, var3.getZ()), Blocks.LOG, 1);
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
}

