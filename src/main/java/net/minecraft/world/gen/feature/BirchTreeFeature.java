package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BirchTreeFeature extends AbstractTreeFeature {
    private boolean tall;

    public BirchTreeFeature(boolean var1, boolean var2) {
        super(var1);
        this.tall = var2;
    }

    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        int var4 = var2.nextInt(3) + 5;
        if (this.tall) {
            var4 += var2.nextInt(7);
        }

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

            Block var15 = var1.getBlock(new BlockPos(var3.getX(), var3.getY() - 1, var3.getZ()));
            if ((var15 == Blocks.GRASS || var15 == Blocks.DIRT || var15 == Blocks.FARMLAND) && var3.getY() < 256 - var4 - 1) {
                this.setBlock(var1, new BlockPos(var3.getX(), var3.getY() - 1, var3.getZ()), Blocks.DIRT);

                for (int var16 = var3.getY() - 3 + var4; var16 <= var3.getY() + var4; var16++) {
                    int var18 = var16 - (var3.getY() + var4);
                    int var20 = 1 - var18 / 2;

                    for (int var21 = var3.getX() - var20; var21 <= var3.getX() + var20; var21++) {
                        int var11 = var21 - var3.getX();

                        for (int var12 = var3.getZ() - var20; var12 <= var3.getZ() + var20; var12++) {
                            int var13 = var12 - var3.getZ();
                            if (Math.abs(var11) != var20 || Math.abs(var13) != var20 || var2.nextInt(2) != 0 && var18 != 0) {
                                Block var14 = var1.getBlock(new BlockPos(var21, var16, var12));
                                if (var14.getMaterial() == Material.AIR || var14.getMaterial() == Material.LEAVES) {
                                    this.setBlockWithMetadata(var1, new BlockPos(var21, var16, var12), Blocks.LEAVES, 2);
                                }
                            }
                        }
                    }
                }

                for (int var17 = 0; var17 < var4; var17++) {
                    Block var19 = var1.getBlock(new BlockPos(var3.getX(), var3.getY() + var17, var3.getZ()));
                    if (var19.getMaterial() == Material.AIR || var19.getMaterial() == Material.LEAVES) {
                        this.setBlockWithMetadata(var1, new BlockPos(var3.getX(), var3.getY() + var17, var3.getZ()), Blocks.LOG, 2);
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

