package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

public class UpsideDownGlowstoneClusterFeature extends Feature {
    @Override
    public boolean place(World var1, Random var2, int var3, int var4, int var5) {
        if (!var1.isAir(var3, var4, var5)) {
            return false;
        }

        if (var1.getBlock(var3, var4 + 1, var5) != Blocks.NETHERRACK) {
            return false;
        }

        var1.setBlockWithMetadata(var3, var4, var5, Blocks.GLOWSTONE, 0, 2);

        for (int var6 = 0; var6 < 1500; var6++) {
            int var7 = var3 + var2.nextInt(8) - var2.nextInt(8);
            int var8 = var4 - var2.nextInt(12);
            int var9 = var5 + var2.nextInt(8) - var2.nextInt(8);
            if (var1.getBlock(var7, var8, var9).getMaterial() == Material.AIR) {
                int var10 = 0;

                for (int var11 = 0; var11 < 6; var11++) {
                    Block var12 = null;
                    if (var11 == 0) {
                        var12 = var1.getBlock(var7 - 1, var8, var9);
                    }

                    if (var11 == 1) {
                        var12 = var1.getBlock(var7 + 1, var8, var9);
                    }

                    if (var11 == 2) {
                        var12 = var1.getBlock(var7, var8 - 1, var9);
                    }

                    if (var11 == 3) {
                        var12 = var1.getBlock(var7, var8 + 1, var9);
                    }

                    if (var11 == 4) {
                        var12 = var1.getBlock(var7, var8, var9 - 1);
                    }

                    if (var11 == 5) {
                        var12 = var1.getBlock(var7, var8, var9 + 1);
                    }

                    if (var12 == Blocks.GLOWSTONE) {
                        var10++;
                    }
                }

                if (var10 == 1) {
                    var1.setBlockWithMetadata(var7, var8, var9, Blocks.GLOWSTONE, 0, 2);
                }
            }
        }

        return true;
    }
}

