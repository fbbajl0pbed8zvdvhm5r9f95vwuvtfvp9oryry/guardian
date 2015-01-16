package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.LogBlock;
import net.minecraft.block.PlanksBlock__Variant;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos__Mutable;
import net.minecraft.world.World;

public class PineTreeFeature extends AbstractTreeFeature {
    private static final BlockState LOG = Blocks.LOG.defaultState().set(LogBlock.VARIANT, PlanksBlock__Variant.SPRUCE);
    private static final BlockState LEAVES = Blocks.LEAVES.defaultState().set(LeavesBlock.VARIANT, PlanksBlock__Variant.SPRUCE);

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

                BlockPos__Mutable var11 = new BlockPos__Mutable();

                for (int var12 = var3.getX() - var10; var12 <= var3.getX() + var10 && var8; var12++) {
                    for (int var13 = var3.getZ() - var10; var13 <= var3.getZ() + var10 && var8; var13++) {
                        if (var9 < 0 || var9 >= 256) {
                            var8 = false;
                        } else if (!this.canReplace(var1.getBlockState(var11.set(var12, var9, var13)).getBlock())) {
                            var8 = false;
                        }
                    }
                }
            }

            if (!var8) {
                return false;
            }

            Block var17 = var1.getBlockState(var3.down()).getBlock();
            if ((var17 == Blocks.GRASS || var17 == Blocks.DIRT) && var3.getY() < 256 - var4 - 1) {
                this.placeDirt(var1, var3.down());
                int var19 = 0;

                for (int var20 = var3.getY() + var4; var20 >= var3.getY() + var5; var20--) {
                    for (int var22 = var3.getX() - var19; var22 <= var3.getX() + var19; var22++) {
                        int var24 = var22 - var3.getX();

                        for (int var14 = var3.getZ() - var19; var14 <= var3.getZ() + var19; var14++) {
                            int var15 = var14 - var3.getZ();
                            if (Math.abs(var24) != var19 || Math.abs(var15) != var19 || var19 <= 0) {
                                BlockPos var16 = new BlockPos(var22, var20, var14);
                                if (!var1.getBlockState(var16).getBlock().isOpaque()) {
                                    this.setBlockState(var1, var16, LEAVES);
                                }
                            }
                        }
                    }

                    if (var19 >= 1 && var20 == var3.getY() + var5 + 1) {
                        var19--;
                    } else if (var19 < var7) {
                        var19++;
                    }
                }

                for (int var21 = 0; var21 < var4 - 1; var21++) {
                    Block var23 = var1.getBlockState(var3.up(var21)).getBlock();
                    if (var23.getMaterial() == Material.AIR || var23.getMaterial() == Material.LEAVES) {
                        this.setBlockState(var1, var3.up(var21), LOG);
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

