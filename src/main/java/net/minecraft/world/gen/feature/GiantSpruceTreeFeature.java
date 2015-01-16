package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DirtBlock;
import net.minecraft.block.DirtBlock__Variant;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.LogBlock;
import net.minecraft.block.PlanksBlock__Variant;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class GiantSpruceTreeFeature extends GiantTreeFeature {
    private static final BlockState LOG = Blocks.LOG.defaultState().set(LogBlock.VARIANT, PlanksBlock__Variant.SPRUCE);
    private static final BlockState LEAVES = Blocks.LEAVES.defaultState().set(LeavesBlock.VARIANT, PlanksBlock__Variant.SPRUCE);
    private static final BlockState PODZOL = Blocks.DIRT.defaultState().set(DirtBlock.VARIANT, DirtBlock__Variant.PODZOL);
    private boolean sparseLeaves;

    public GiantSpruceTreeFeature(boolean var1, boolean var2) {
        super(var1, 13, 15, LOG, LEAVES);
        this.sparseLeaves = var2;
    }

    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        int var4 = this.getRandomHeight(var2);
        if (!this.canGrow(var1, var2, var3, var4)) {
            return false;
        }

        this.placeLeaves(var1, var3.getX(), var3.getZ(), var3.getY() + var4, 0, var2);

        for (int var5 = 0; var5 < var4; var5++) {
            Block var6 = var1.getBlockState(var3.up(var5)).getBlock();
            if (var6.getMaterial() == Material.AIR || var6.getMaterial() == Material.LEAVES) {
                this.setBlockState(var1, var3.up(var5), this.log);
            }

            if (var5 < var4 - 1) {
                var6 = var1.getBlockState(var3.add(1, var5, 0)).getBlock();
                if (var6.getMaterial() == Material.AIR || var6.getMaterial() == Material.LEAVES) {
                    this.setBlockState(var1, var3.add(1, var5, 0), this.log);
                }

                var6 = var1.getBlockState(var3.add(1, var5, 1)).getBlock();
                if (var6.getMaterial() == Material.AIR || var6.getMaterial() == Material.LEAVES) {
                    this.setBlockState(var1, var3.add(1, var5, 1), this.log);
                }

                var6 = var1.getBlockState(var3.add(0, var5, 1)).getBlock();
                if (var6.getMaterial() == Material.AIR || var6.getMaterial() == Material.LEAVES) {
                    this.setBlockState(var1, var3.add(0, var5, 1), this.log);
                }
            }
        }

        return true;
    }

    private void placeLeaves(World var1, int var2, int var3, int var4, int var5, Random var6) {
        int var7 = var6.nextInt(5) + (this.sparseLeaves ? this.baseHeight : 3);
        int var8 = 0;

        for (int var9 = var4 - var7; var9 <= var4; var9++) {
            int var10 = var4 - var9;
            int var11 = var5 + MathHelper.floor((float)var10 / var7 * 3.5F);
            this.placeLeavesRingStrict(var1, new BlockPos(var2, var9, var3), var11 + (var10 > 0 && var11 == var8 && (var9 & 1) == 0 ? 1 : 0));
            var8 = var11;
        }
    }

    @Override
    public void placeSoil(World var1, Random var2, BlockPos var3) {
        this.placePodzolPatch(var1, var3.west().north());
        this.placePodzolPatch(var1, var3.east(2).north());
        this.placePodzolPatch(var1, var3.west().south(2));
        this.placePodzolPatch(var1, var3.east(2).south(2));

        for (int var4 = 0; var4 < 5; var4++) {
            int var5 = var2.nextInt(64);
            int var6 = var5 % 8;
            int var7 = var5 / 8;
            if (var6 == 0 || var6 == 7 || var7 == 0 || var7 == 7) {
                this.placePodzolPatch(var1, var3.add(-3 + var6, 0, -3 + var7));
            }
        }
    }

    private void placePodzolPatch(World var1, BlockPos var2) {
        for (int var3 = -2; var3 <= 2; var3++) {
            for (int var4 = -2; var4 <= 2; var4++) {
                if (Math.abs(var3) != 2 || Math.abs(var4) != 2) {
                    this.placePodzol(var1, var2.add(var3, 0, var4));
                }
            }
        }
    }

    private void placePodzol(World var1, BlockPos var2) {
        for (int var3 = 2; var3 >= -3; var3--) {
            BlockPos var4 = var2.up(var3);
            Block var5 = var1.getBlockState(var4).getBlock();
            if (var5 == Blocks.GRASS || var5 == Blocks.DIRT) {
                this.setBlockState(var1, var4, PODZOL);
                break;
            }

            if (var5.getMaterial() != Material.AIR && var3 < 0) {
                break;
            }
        }
    }
}

