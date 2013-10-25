package net.minecraft.world.biome.layer;

import net.minecraft.util.collection.IntArrayCache;

public class class_84 extends Layer {
    public class_84(long var1, Layer var3) {
        super(var1);
        super.field_172 = var3;
    }

    @Override
    public int[] method_143(int var1, int var2, int var3, int var4) {
        int var5 = var1 >> 1;
        int var6 = var2 >> 1;
        int var7 = (var3 >> 1) + 2;
        int var8 = (var4 >> 1) + 2;
        int[] var9 = this.field_172.method_143(var5, var6, var7, var8);
        int var10 = var7 - 1 << 1;
        int var11 = var8 - 1 << 1;
        int[] var12 = IntArrayCache.get(var10 * var11);

        for (int var13 = 0; var13 < var8 - 1; var13++) {
            int var14 = (var13 << 1) * var10;
            int var15 = 0;
            int var16 = var9[var15 + 0 + (var13 + 0) * var7];
            int var17 = var9[var15 + 0 + (var13 + 1) * var7];

            while (var15 < var7 - 1) {
                this.method_145(var15 + var5 << 1, var13 + var6 << 1);
                int var18 = var9[var15 + 1 + (var13 + 0) * var7];
                int var19 = var9[var15 + 1 + (var13 + 1) * var7];
                var12[var14] = var16;
                var12[var14++ + var10] = this.getRandomBiome(var16, var17);
                var12[var14] = this.getRandomBiome(var16, var18);
                var12[var14++ + var10] = this.method_6598(var16, var18, var17, var19);
                var16 = var18;
                var17 = var19;
                var15++;
            }
        }

        int[] var20 = IntArrayCache.get(var3 * var4);

        for (int var22 = 0; var22 < var4; var22++) {
            System.arraycopy(var12, (var22 + (var2 & 1)) * var10 + (var1 & 1), var20, var22 * var3, var3);
        }

        return var20;
    }

    public static Layer method_148(long var0, Layer var2, int var3) {
        Layer var4 = var2;

        for (int var5 = 0; var5 < var3; var5++) {
            var4 = new class_84(var0 + var5, var4);
        }

        return var4;
    }
}

