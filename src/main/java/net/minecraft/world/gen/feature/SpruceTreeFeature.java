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

public class SpruceTreeFeature extends AbstractTreeFeature {
    private static final BlockState LOG = Blocks.LOG.defaultState().set(LogBlock.VARIANT, PlanksBlock__Variant.SPRUCE);
    private static final BlockState LEAVES = Blocks.LEAVES.defaultState().set(LeavesBlock.VARIANT, PlanksBlock__Variant.SPRUCE);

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

                BlockPos__Mutable var11 = new BlockPos__Mutable();

                for (int var12 = var3.getX() - var10; var12 <= var3.getX() + var10 && var8; var12++) {
                    for (int var13 = var3.getZ() - var10; var13 <= var3.getZ() + var10 && var8; var13++) {
                        if (var9 >= 0 && var9 < 256) {
                            Block var14 = var1.getBlockState(var11.set(var12, var9, var13)).getBlock();
                            if (var14.getMaterial() != Material.AIR && var14.getMaterial() != Material.LEAVES) {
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

            Block var20 = var1.getBlockState(var3.down()).getBlock();
            if ((var20 == Blocks.GRASS || var20 == Blocks.DIRT || var20 == Blocks.FARMLAND) && var3.getY() < 256 - var4 - 1) {
                this.placeDirt(var1, var3.down());
                int var22 = var2.nextInt(2);
                int var23 = 1;
                byte var24 = 0;

                for (int var25 = 0; var25 <= var6; var25++) {
                    int var27 = var3.getY() + var4 - var25;

                    for (int var15 = var3.getX() - var22; var15 <= var3.getX() + var22; var15++) {
                        int var16 = var15 - var3.getX();

                        for (int var17 = var3.getZ() - var22; var17 <= var3.getZ() + var22; var17++) {
                            int var18 = var17 - var3.getZ();
                            if (Math.abs(var16) != var22 || Math.abs(var18) != var22 || var22 <= 0) {
                                BlockPos var19 = new BlockPos(var15, var27, var17);
                                if (!var1.getBlockState(var19).getBlock().isOpaque()) {
                                    this.setBlockState(var1, var19, LEAVES);
                                }
                            }
                        }
                    }

                    if (var22 >= var23) {
                        var22 = var24;
                        var24 = 1;
                        if (++var23 > var7) {
                            var23 = var7;
                        }
                    } else {
                        var22++;
                    }
                }

                int var26 = var2.nextInt(3);

                for (int var28 = 0; var28 < var4 - var26; var28++) {
                    Block var29 = var1.getBlockState(var3.up(var28)).getBlock();
                    if (var29.getMaterial() == Material.AIR || var29.getMaterial() == Material.LEAVES) {
                        this.setBlockState(var1, var3.up(var28), LOG);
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

