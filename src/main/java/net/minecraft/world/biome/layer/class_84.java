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
        int var7 = (var3 >> 1) + 3;
        int var8 = (var4 >> 1) + 3;
        int[] var9 = this.field_172.method_143(var5, var6, var7, var8);
        int[] var10 = IntArrayCache.get(var7 * 2 * var8 * 2);
        int var11 = var7 << 1;

        for (int var12 = 0; var12 < var8 - 1; var12++) {
            int var13 = var12 << 1;
            int var14 = var13 * var11;
            int var15 = var9[0 + (var12 + 0) * var7];
            int var16 = var9[0 + (var12 + 1) * var7];

            for (int var17 = 0; var17 < var7 - 1; var17++) {
                this.method_145(var17 + var5 << 1, var12 + var6 << 1);
                int var18 = var9[var17 + 1 + (var12 + 0) * var7];
                int var19 = var9[var17 + 1 + (var12 + 1) * var7];
                var10[var14] = var15;
                var10[var14++ + var11] = this.method_147(var15, var16);
                var10[var14] = this.method_147(var15, var18);
                var10[var14++ + var11] = this.method_149(var15, var18, var16, var19);
                var15 = var18;
                var16 = var19;
            }
        }

        int[] var20 = IntArrayCache.get(var3 * var4);

        for (int var21 = 0; var21 < var4; var21++) {
            System.arraycopy(var10, (var21 + (var2 & 1)) * (var7 << 1) + (var1 & 1), var20, var21 * var3, var3);
        }

        return var20;
    }

    protected int method_147(int var1, int var2) {
        return this.nextInt(2) == 0 ? var1 : var2;
    }

    protected int method_149(int var1, int var2, int var3, int var4) {
        if (var2 == var3 && var3 == var4) {
            return var2;
        } else if (var1 == var2 && var1 == var3) {
            return var1;
        } else if (var1 == var2 && var1 == var4) {
            return var1;
        } else if (var1 == var3 && var1 == var4) {
            return var1;
        } else if (var1 == var2 && var3 != var4) {
            return var1;
        } else if (var1 == var3 && var2 != var4) {
            return var1;
        } else if (var1 == var4 && var2 != var3) {
            return var1;
        } else if (var2 == var1 && var3 != var4) {
            return var2;
        } else if (var2 == var3 && var1 != var4) {
            return var2;
        } else if (var2 == var4 && var1 != var3) {
            return var2;
        } else if (var3 == var1 && var2 != var4) {
            return var3;
        } else if (var3 == var2 && var1 != var4) {
            return var3;
        } else if (var3 == var4 && var1 != var2) {
            return var3;
        } else if (var4 == var1 && var2 != var3) {
            return var3;
        } else if (var4 == var2 && var1 != var3) {
            return var3;
        } else if (var4 == var3 && var1 != var2) {
            return var3;
        } else {
            int var5 = this.nextInt(4);
            if (var5 == 0) {
                return var1;
            } else if (var5 == 1) {
                return var2;
            } else {
                return var5 == 2 ? var3 : var4;
            }
        }
    }

    public static Layer method_148(long var0, Layer var2, int var3) {
        Layer var4 = var2;

        for (int var5 = 0; var5 < var3; var5++) {
            var4 = new class_84(var0 + var5, var4);
        }

        return var4;
    }
}

