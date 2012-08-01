package net.minecraft.world.biome.layer;

import net.minecraft.util.collection.IntArrayCache;

public class class_81 extends Layer {
    public class_81(long var1, Layer var3) {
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
                int var13 = var9[var12 + 0 + (var11 + 1) * var7];
                int var14 = var9[var12 + 2 + (var11 + 1) * var7];
                int var15 = var9[var12 + 1 + (var11 + 0) * var7];
                int var16 = var9[var12 + 1 + (var11 + 2) * var7];
                int var17 = var9[var12 + 1 + (var11 + 1) * var7];
                if (var13 == var14 && var15 == var16) {
                    this.method_145(var12 + var1, var11 + var2);
                    if (this.nextInt(2) == 0) {
                        var17 = var13;
                    } else {
                        var17 = var15;
                    }
                } else {
                    if (var13 == var14) {
                        var17 = var13;
                    }

                    if (var15 == var16) {
                        var17 = var15;
                    }
                }

                var10[var12 + var11 * var3] = var17;
            }
        }

        return var10;
    }
}

