package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.world.World;

public class IcePatchFeature extends Feature {
    private Block ice = Blocks.PACKED_ICE;
    private int size;

    public IcePatchFeature(int var1) {
        this.size = var1;
    }

    @Override
    public boolean place(World var1, Random var2, int var3, int var4, int var5) {
        while (var1.isAir(var3, var4, var5) && var4 > 2) {
            var4--;
        }

        if (var1.getBlock(var3, var4, var5) != Blocks.SNOW) {
            return false;
        }

        int var6 = var2.nextInt(this.size - 2) + 2;
        byte var7 = 1;

        for (int var8 = var3 - var6; var8 <= var3 + var6; var8++) {
            for (int var9 = var5 - var6; var9 <= var5 + var6; var9++) {
                int var10 = var8 - var3;
                int var11 = var9 - var5;
                if (var10 * var10 + var11 * var11 <= var6 * var6) {
                    for (int var12 = var4 - var7; var12 <= var4 + var7; var12++) {
                        Block var13 = var1.getBlock(var8, var12, var9);
                        if (var13 == Blocks.DIRT || var13 == Blocks.SNOW || var13 == Blocks.ICE) {
                            var1.setBlockWithMetadata(var8, var12, var9, this.ice, 0, 2);
                        }
                    }
                }
            }
        }

        return true;
    }
}

