package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;

public class PumpkinFeature extends Feature {
    @Override
    public boolean method_4028(World var1, Random var2, int var3, int var4, int var5) {
        for (int var6 = 0; var6 < 64; var6++) {
            int var7 = var3 + var2.nextInt(8) - var2.nextInt(8);
            int var8 = var4 + var2.nextInt(4) - var2.nextInt(4);
            int var9 = var5 + var2.nextInt(8) - var2.nextInt(8);
            if (var1.isAir(var7, var8, var9)
                && var1.getBlock(var7, var8 - 1, var9) == Block.GRASS_BLOCK.id
                && Block.PUMPKIN.canPlaceBlockAt(var1, var7, var8, var9)) {
                var1.method_4721(var7, var8, var9, Block.PUMPKIN.id, var2.nextInt(4), 2);
            }
        }

        return true;
    }
}

