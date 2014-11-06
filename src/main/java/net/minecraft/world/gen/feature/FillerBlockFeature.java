package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.class_2553;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EndCrystalEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class FillerBlockFeature extends Feature {
    private Block block;

    public FillerBlockFeature(Block var1) {
        this.block = var1;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockPos var3) {
        if (var1.isAir(var3) && var1.getBlockState(var3.down()).getBlock() == this.block) {
            int var4 = var2.nextInt(32) + 6;
            int var5 = var2.nextInt(4) + 1;
            class_2553 var6 = new class_2553();

            for (int var7 = var3.getX() - var5; var7 <= var3.getX() + var5; var7++) {
                for (int var8 = var3.getZ() - var5; var8 <= var3.getZ() + var5; var8++) {
                    int var9 = var7 - var3.getX();
                    int var10 = var8 - var3.getZ();
                    if (var9 * var9 + var10 * var10 <= var5 * var5 + 1
                        && var1.getBlockState(var6.method_10512(var7, var3.getY() - 1, var8)).getBlock() != this.block) {
                        return false;
                    }
                }
            }

            for (int var12 = var3.getY(); var12 < var3.getY() + var4 && var12 < 256; var12++) {
                for (int var14 = var3.getX() - var5; var14 <= var3.getX() + var5; var14++) {
                    for (int var15 = var3.getZ() - var5; var15 <= var3.getZ() + var5; var15++) {
                        int var16 = var14 - var3.getX();
                        int var11 = var15 - var3.getZ();
                        if (var16 * var16 + var11 * var11 <= var5 * var5 + 1) {
                            var1.setBlockState(new BlockPos(var14, var12, var15), Blocks.OBSIDIAN.getDefaultState(), 2);
                        }
                    }
                }
            }

            EndCrystalEntity var13 = new EndCrystalEntity(var1);
            var13.refreshPositionAndAngles(var3.getX() + 0.5F, var3.getY() + var4, var3.getZ() + 0.5F, var2.nextFloat() * 360.0F, 0.0F);
            var1.spawnEntity(var13);
            var1.setBlockState(var3.up(var4), Blocks.BEDROCK.getDefaultState(), 2);
            return true;
        } else {
            return false;
        }
    }
}

