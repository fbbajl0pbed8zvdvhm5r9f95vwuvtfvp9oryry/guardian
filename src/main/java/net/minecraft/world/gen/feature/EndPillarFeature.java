package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EnderCrystalEntity;
import net.minecraft.world.World;

public class EndPillarFeature extends Feature {
    private Block block;

    public EndPillarFeature(Block var1) {
        this.block = var1;
    }

    @Override
    public boolean place(World var1, Random var2, int var3, int var4, int var5) {
        if (var1.isAir(var3, var4, var5) && var1.getBlock(var3, var4 - 1, var5) == this.block) {
            int var6 = var2.nextInt(32) + 6;
            int var7 = var2.nextInt(4) + 1;

            for (int var8 = var3 - var7; var8 <= var3 + var7; var8++) {
                for (int var9 = var5 - var7; var9 <= var5 + var7; var9++) {
                    int var10 = var8 - var3;
                    int var11 = var9 - var5;
                    if (var10 * var10 + var11 * var11 <= var7 * var7 + 1 && var1.getBlock(var8, var4 - 1, var9) != this.block) {
                        return false;
                    }
                }
            }

            for (int var13 = var4; var13 < var4 + var6 && var13 < 256; var13++) {
                for (int var15 = var3 - var7; var15 <= var3 + var7; var15++) {
                    for (int var16 = var5 - var7; var16 <= var5 + var7; var16++) {
                        int var17 = var15 - var3;
                        int var12 = var16 - var5;
                        if (var17 * var17 + var12 * var12 <= var7 * var7 + 1) {
                            var1.setBlockWithMetadata(var15, var13, var16, Blocks.OBSIDIAN, 0, 2);
                        }
                    }
                }
            }

            EnderCrystalEntity var14 = new EnderCrystalEntity(var1);
            var14.setPositionAndAngles(var3 + 0.5F, var4 + var6, var5 + 0.5F, var2.nextFloat() * 360.0F, 0.0F);
            var1.addEntity(var14);
            var1.setBlockWithMetadata(var3, var4 + var6, var5, Blocks.BEDROCK, 0, 2);
            return true;
        } else {
            return false;
        }
    }
}

