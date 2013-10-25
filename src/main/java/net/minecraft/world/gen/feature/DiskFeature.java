package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

public class DiskFeature extends Feature {
    private Block block;
    private int radius;

    public DiskFeature(Block var1, int var2) {
        this.block = var1;
        this.radius = var2;
    }

    @Override
    public boolean method_4028(World var1, Random var2, int var3, int var4, int var5) {
        if (var1.getBlock(var3, var4, var5).getMaterial() != Material.WATER) {
            return false;
        }

        int var6 = var2.nextInt(this.radius - 2) + 2;
        byte var7 = 2;

        for (int var8 = var3 - var6; var8 <= var3 + var6; var8++) {
            for (int var9 = var5 - var6; var9 <= var5 + var6; var9++) {
                int var10 = var8 - var3;
                int var11 = var9 - var5;
                if (var10 * var10 + var11 * var11 <= var6 * var6) {
                    for (int var12 = var4 - var7; var12 <= var4 + var7; var12++) {
                        Block var13 = var1.getBlock(var8, var12, var9);
                        if (var13 == Blocks.DIRT || var13 == Blocks.GRASS) {
                            var1.setBlock(var8, var12, var9, this.block, 0, 2);
                        }
                    }
                }
            }
        }

        return true;
    }
}

