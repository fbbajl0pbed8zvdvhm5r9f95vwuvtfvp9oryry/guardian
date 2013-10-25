package net.minecraft.world.biome.layer;

import net.minecraft.util.collection.IntArrayCache;

public class class_77 extends Layer {
    public class_77(long var1, Layer var3) {
        super(var1);
        this.field_172 = var3;
    }

    @Override
    public int[] method_143(int var1, int var2, int var3, int var4) {
        int[] var5 = this.field_172.method_143(var1, var2, var3, var4);
        int[] var6 = IntArrayCache.get(var3 * var4);

        for (int var7 = 0; var7 < var4; var7++) {
            for (int var8 = 0; var8 < var3; var8++) {
                this.method_145(var8 + var1, var7 + var2);
                var6[var8 + var7 * var3] = var5[var8 + var7 * var3] > 0 ? this.nextInt(299999) + 2 : 0;
            }
        }

        return var6;
    }
}

