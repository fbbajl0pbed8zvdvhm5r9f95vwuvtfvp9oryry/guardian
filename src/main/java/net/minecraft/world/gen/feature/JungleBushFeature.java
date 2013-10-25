package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

public class JungleBushFeature extends JungleTreeFeature {
    private int field_4884;
    private int field_4885;

    public JungleBushFeature(int var1, int var2) {
        super(false);
        this.field_4885 = var1;
        this.field_4884 = var2;
    }

    @Override
    public boolean method_4028(World var1, Random var2, int var3, int var4, int var5) {
        Block var6;
        while (((var6 = var1.getBlock(var3, var4, var5)).getMaterial() == Material.AIR || var6.getMaterial() == Material.FOLIAGE) && var4 > 0) {
            var4--;
        }

        Block var7 = var1.getBlock(var3, var4, var5);
        if (var7 == Blocks.DIRT || var7 == Blocks.GRASS) {
            this.method_4027(var1, var3, ++var4, var5, Blocks.LOG, this.field_4885);

            for (int var8 = var4; var8 <= var4 + 2; var8++) {
                int var9 = var8 - var4;
                int var10 = 2 - var9;

                for (int var11 = var3 - var10; var11 <= var3 + var10; var11++) {
                    int var12 = var11 - var3;

                    for (int var13 = var5 - var10; var13 <= var5 + var10; var13++) {
                        int var14 = var13 - var5;
                        if ((Math.abs(var12) != var10 || Math.abs(var14) != var10 || var2.nextInt(2) != 0) && !var1.getBlock(var11, var8, var13).isFullBlock()) {
                            this.method_4027(var1, var11, var8, var13, Blocks.LEAVES, this.field_4884);
                        }
                    }
                }
            }
        }

        return true;
    }
}

