package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class PineTreeFeature extends AbstractTreeFeature {
    public PineTreeFeature() {
        super(false);
    }

    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        int var4 = var2.nextInt(5) + 7;
        int var5 = var4 - var2.nextInt(2) - 3;
        int var6 = var4 - var5;
        int var7 = 1 + var2.nextInt(var6 + 1);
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
                            if (!this.canReplace(var13)) {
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

            Block var16 = var1.getBlock(new BlockPos(var3.getX(), var3.getY() - 1, var3.getZ()));
            if ((var16 == Blocks.GRASS || var16 == Blocks.DIRT) && var3.getY() < 256 - var4 - 1) {
                this.setBlock(var1, new BlockPos(var3.getX(), var3.getY() - 1, var3.getZ()), Blocks.DIRT);
                int var18 = 0;

                for (int var19 = var3.getY() + var4; var19 >= var3.getY() + var5; var19--) {
                    for (int var21 = var3.getX() - var18; var21 <= var3.getX() + var18; var21++) {
                        int var23 = var21 - var3.getX();

                        for (int var14 = var3.getZ() - var18; var14 <= var3.getZ() + var18; var14++) {
                            int var15 = var14 - var3.getZ();
                            if ((Math.abs(var23) != var18 || Math.abs(var15) != var18 || var18 <= 0)
                                && !var1.getBlock(new BlockPos(var21, var19, var14)).isOpaque()) {
                                this.setBlockWithMetadata(var1, new BlockPos(var21, var19, var14), Blocks.LEAVES, 1);
                            }
                        }
                    }

                    if (var18 >= 1 && var19 == var3.getY() + var5 + 1) {
                        var18--;
                    } else if (var18 < var7) {
                        var18++;
                    }
                }

                for (int var20 = 0; var20 < var4 - 1; var20++) {
                    Block var22 = var1.getBlock(new BlockPos(var3.getX(), var3.getY() + var20, var3.getZ()));
                    if (var22.getMaterial() == Material.AIR || var22.getMaterial() == Material.LEAVES) {
                        this.setBlockWithMetadata(var1, new BlockPos(var3.getX(), var3.getY() + var20, var3.getZ()), Blocks.LOG, 1);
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

