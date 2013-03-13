package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

public class DiskFeature extends Feature {
    private int field_4894;
    private int radius;

    public DiskFeature(int var1, int var2) {
        this.field_4894 = var2;
        this.radius = var1;
    }

    @Override
    public boolean method_4028(World var1, Random var2, int var3, int var4, int var5) {
        if (var1.getMaterial(var3, var4, var5) != Material.WATER) {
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
                        int var13 = var1.getBlock(var8, var12, var9);
                        if (var13 == Block.DIRT.id || var13 == Block.GRASS_BLOCK.id) {
                            var1.method_4721(var8, var12, var9, this.field_4894, 0, 2);
                        }
                    }
                }
            }
        }

        return true;
    }
}

