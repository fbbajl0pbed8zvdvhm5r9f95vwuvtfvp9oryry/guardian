package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.VineBlock;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class GiantJungleTreeFeature extends AbstractGiantTreeFeature {
    public GiantJungleTreeFeature(boolean var1, int var2, int var3, int var4, int var5) {
        super(var1, var2, var3, var4, var5);
    }

    @Override
    public boolean generate(World var1, Random var2, BlockPos var3) {
        int var4 = this.calculateMaxHeight(var2);
        if (!this.canGenerate(var1, var2, var3, var4)) {
            return false;
        }

        this.generateJungleLeaves(var1, var3.up(var4), 2);

        for (int var5 = var3.getY() + var4 - 2 - var2.nextInt(4); var5 > var3.getY() + var4 / 2; var5 -= 2 + var2.nextInt(4)) {
            float var6 = var2.nextFloat() * (float) Math.PI * 2.0F;
            int var7 = var3.getX() + (int)(0.5F + MathHelper.cos(var6) * 4.0F);
            int var8 = var3.getZ() + (int)(0.5F + MathHelper.sin(var6) * 4.0F);

            for (int var9 = 0; var9 < 5; var9++) {
                var7 = var3.getX() + (int)(1.5F + MathHelper.cos(var6) * var9);
                var8 = var3.getZ() + (int)(1.5F + MathHelper.sin(var6) * var9);
                this.method_21822(var1, new BlockPos(var7, var5 - 3 + var9 / 2, var8), Blocks.LOG, this.field_22399);
            }

            int var16 = 1 + var2.nextInt(2);
            int var10 = var5;

            for (int var11 = var10 - var16; var11 <= var10; var11++) {
                int var12 = var11 - var10;
                this.generateLeaves(var1, new BlockPos(var7, var11, var8), 1 - var12);
            }
        }

        for (int var13 = 0; var13 < var4; var13++) {
            BlockPos var14 = var3.up(var13);
            if (this.method_21823(var1.getBlockState(var14).getBlock().getMaterial())) {
                this.method_21822(var1, var14, Blocks.LOG, this.field_22399);
                if (var13 > 0) {
                    this.method_9211(var1, var2, var14.west(), VineBlock.field_22394);
                    this.method_9211(var1, var2, var14.north(), VineBlock.field_22392);
                }
            }

            if (var13 < var4 - 1) {
                BlockPos var15 = var14.east();
                if (this.method_21823(var1.getBlockState(var15).getBlock().getMaterial())) {
                    this.method_21822(var1, var15, Blocks.LOG, this.field_22399);
                    if (var13 > 0) {
                        this.method_9211(var1, var2, var15.east(), VineBlock.field_22395);
                        this.method_9211(var1, var2, var15.north(), VineBlock.field_22392);
                    }
                }

                BlockPos var17 = var14.south().east();
                if (this.method_21823(var1.getBlockState(var17).getBlock().getMaterial())) {
                    this.method_21822(var1, var17, Blocks.LOG, this.field_22399);
                    if (var13 > 0) {
                        this.method_9211(var1, var2, var17.east(), VineBlock.field_22395);
                        this.method_9211(var1, var2, var17.south(), VineBlock.field_22393);
                    }
                }

                BlockPos var18 = var14.south();
                if (this.method_21823(var1.getBlockState(var18).getBlock().getMaterial())) {
                    this.method_21822(var1, var18, Blocks.LOG, this.field_22399);
                    if (var13 > 0) {
                        this.method_9211(var1, var2, var18.west(), VineBlock.field_22394);
                        this.method_9211(var1, var2, var18.south(), VineBlock.field_22393);
                    }
                }
            }
        }

        return true;
    }

    private boolean method_21823(Material var1) {
        return var1 == Material.AIR || var1 == Material.FOLIAGE;
    }

    private void method_9211(World var1, Random var2, BlockPos var3, int var4) {
        if (var2.nextInt(3) > 0 && var1.isAir(var3)) {
            this.method_21822(var1, var3, Blocks.VINE, var4);
        }
    }

    private void generateJungleLeaves(World var1, BlockPos var2, int var3) {
        byte var4 = 2;

        for (int var5 = -var4; var5 <= 0; var5++) {
            this.generateLeavesLimited(var1, var2.up(var5), var3 + 1 - var5);
        }
    }
}

