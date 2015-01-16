package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.class_2202;
import net.minecraft.class_2553;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.Leaves1Block;
import net.minecraft.block.Log1Block;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class PineTreeFeature extends FoliageFeature {
    private static final BlockState LOG = Blocks.LOG.getDefaultState().with(Log1Block.VARIANT, class_2202.SPRUCE);
    private static final BlockState LEAVES = Blocks.LEAVES.getDefaultState().with(Leaves1Block.VARIANT, class_2202.SPRUCE);

    public PineTreeFeature() {
        super(false);
    }

    @Override
    public boolean generate(World var1, Random var2, BlockPos var3) {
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

                class_2553 var11 = new class_2553();

                for (int var12 = var3.getX() - var10; var12 <= var3.getX() + var10 && var8; var12++) {
                    for (int var13 = var3.getZ() - var10; var13 <= var3.getZ() + var10 && var8; var13++) {
                        if (var9 < 0 || var9 >= 256) {
                            var8 = false;
                        } else if (!this.isBlockReplaceable(var1.getBlockState(var11.method_10512(var12, var9, var13)).getBlock())) {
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
                this.setDirt(var1, var3.down());
                int var19 = 0;

                for (int var20 = var3.getY() + var4; var20 >= var3.getY() + var5; var20--) {
                    for (int var22 = var3.getX() - var19; var22 <= var3.getX() + var19; var22++) {
                        int var24 = var22 - var3.getX();

                        for (int var14 = var3.getZ() - var19; var14 <= var3.getZ() + var19; var14++) {
                            int var15 = var14 - var3.getZ();
                            if (Math.abs(var24) != var19 || Math.abs(var15) != var19 || var19 <= 0) {
                                BlockPos var16 = new BlockPos(var22, var20, var14);
                                if (!var1.getBlockState(var16).getBlock().isFullBlock()) {
                                    this.setBlockStateWithoutUpdatingNeighbors(var1, var16, LEAVES);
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
                    if (var23.getMaterial() == Material.AIR || var23.getMaterial() == Material.FOLIAGE) {
                        this.setBlockStateWithoutUpdatingNeighbors(var1, var3.up(var21), LOG);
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

