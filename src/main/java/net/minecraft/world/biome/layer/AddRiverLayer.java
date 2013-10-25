package net.minecraft.world.biome.layer;

import net.minecraft.util.collection.IntArrayCache;
import net.minecraft.world.biome.Biome;

public class AddRiverLayer extends Layer {
    public AddRiverLayer(long var1, Layer var3) {
        super(var1);
        super.field_172 = var3;
    }

    @Override
    public int[] method_143(int var1, int var2, int var3, int var4) {
        int var5 = var1 - 1;
        int var6 = var2 - 1;
        int var7 = var3 + 2;
        int var8 = var4 + 2;
        int[] var9 = this.field_172.method_143(var5, var6, var7, var8);
        int[] var10 = IntArrayCache.get(var3 * var4);

        for (int var11 = 0; var11 < var4; var11++) {
            for (int var12 = 0; var12 < var3; var12++) {
                int var13 = this.method_6601(var9[var12 + 0 + (var11 + 1) * var7]);
                int var14 = this.method_6601(var9[var12 + 2 + (var11 + 1) * var7]);
                int var15 = this.method_6601(var9[var12 + 1 + (var11 + 0) * var7]);
                int var16 = this.method_6601(var9[var12 + 1 + (var11 + 2) * var7]);
                int var17 = this.method_6601(var9[var12 + 1 + (var11 + 1) * var7]);
                if (var17 == var13 && var17 == var15 && var17 == var14 && var17 == var16) {
                    var10[var12 + var11 * var3] = -1;
                } else {
                    var10[var12 + var11 * var3] = Biome.RIVER.id;
                }
            }
        }

        return var10;
    }

    private int method_6601(int var1) {
        return var1 >= 2 ? 2 + (var1 & 1) : var1;
    }
}

