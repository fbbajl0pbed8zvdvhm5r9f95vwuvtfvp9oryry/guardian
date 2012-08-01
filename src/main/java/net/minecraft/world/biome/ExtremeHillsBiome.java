package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;

public class ExtremeHillsBiome extends Biome {
    protected ExtremeHillsBiome(int var1) {
        super(var1);
    }

    @Override
    public void decorate(World var1, Random var2, int var3, int var4) {
        super.decorate(var1, var2, var3, var4);
        int var5 = 3 + var2.nextInt(6);

        for (int var6 = 0; var6 < var5; var6++) {
            int var7 = var3 + var2.nextInt(16);
            int var8 = var2.nextInt(28) + 4;
            int var9 = var4 + var2.nextInt(16);
            int var10 = var1.getBlock(var7, var8, var9);
            if (var10 == Block.STONE_BLOCK.id) {
                var1.method_3652(var7, var8, var9, Block.EMERALD_ORE.id);
            }
        }
    }
}

