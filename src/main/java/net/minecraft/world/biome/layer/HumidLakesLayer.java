package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.IntCache;

public class HumidLakesLayer extends Layer {
    public HumidLakesLayer(long var1, Layer var3) {
        super(var1);
        this.parent = var3;
    }

    @Override
    public int[] getArea(int var1, int var2, int var3, int var4) {
        int[] var5 = this.parent.getArea(var1 - 1, var2 - 1, var3 + 2, var4 + 2);
        int[] var6 = IntCache.get(var3 * var4);

        for (int var7 = 0; var7 < var4; var7++) {
            for (int var8 = 0; var8 < var3; var8++) {
                this.setChunkSeed(var8 + var1, var7 + var2);
                int var9 = var5[var8 + 1 + (var7 + 1) * (var3 + 2)];
                if ((var9 != Biome.SWAMPLAND.id || this.nextInt(6) != 0) && (var9 != Biome.JUNGLE.id && var9 != Biome.JUNGLE_HILLS.id || this.nextInt(8) != 0)) {
                    var6[var8 + var7 * var3] = var9;
                } else {
                    var6[var8 + var7 * var3] = Biome.RIVER.id;
                }
            }
        }

        return var6;
    }
}

