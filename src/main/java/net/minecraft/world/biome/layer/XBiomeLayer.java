package net.minecraft.world.biome.layer;

import net.minecraft.util.collection.IntArrayCache;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.class_1743;

public class XBiomeLayer extends Layer {
    public XBiomeLayer(long var1, Layer var3) {
        super(var1);
        this.field_172 = var3;
    }

    @Override
    public int[] method_143(int var1, int var2, int var3, int var4) {
        int[] var5 = this.field_172.method_143(var1 - 1, var2 - 1, var3 + 2, var4 + 2);
        int[] var6 = IntArrayCache.get(var3 * var4);

        for (int var7 = 0; var7 < var4; var7++) {
            for (int var8 = 0; var8 < var3; var8++) {
                this.method_145(var8 + var1, var7 + var2);
                int var9 = var5[var8 + 1 + (var7 + 1) * (var3 + 2)];
                if (!this.method_6592(var5, var6, var8, var7, var3, var9, Biome.EXTREME_HILLS.id, Biome.EXTREME_HILLS_EDGE.id)
                    && !this.method_6594(var5, var6, var8, var7, var3, var9, Biome.MESA_PLATEAU_F.id, Biome.MESA.id)
                    && !this.method_6594(var5, var6, var8, var7, var3, var9, Biome.MESA_PLATEAU.id, Biome.MESA.id)
                    && !this.method_6594(var5, var6, var8, var7, var3, var9, Biome.MEGA_TAIGA.id, Biome.TAIGA.id)) {
                    if (var9 == Biome.DESERT.id) {
                        int var10 = var5[var8 + 1 + (var7 + 1 - 1) * (var3 + 2)];
                        int var11 = var5[var8 + 1 + 1 + (var7 + 1) * (var3 + 2)];
                        int var12 = var5[var8 + 1 - 1 + (var7 + 1) * (var3 + 2)];
                        int var13 = var5[var8 + 1 + (var7 + 1 + 1) * (var3 + 2)];
                        if (var10 != Biome.ICE_PLAINS.id && var11 != Biome.ICE_PLAINS.id && var12 != Biome.ICE_PLAINS.id && var13 != Biome.ICE_PLAINS.id) {
                            var6[var8 + var7 * var3] = var9;
                        } else {
                            var6[var8 + var7 * var3] = Biome.EXTREME_HILLS_PLUS.id;
                        }
                    } else if (var9 == Biome.SWAMPLAND.id) {
                        int var14 = var5[var8 + 1 + (var7 + 1 - 1) * (var3 + 2)];
                        int var15 = var5[var8 + 1 + 1 + (var7 + 1) * (var3 + 2)];
                        int var16 = var5[var8 + 1 - 1 + (var7 + 1) * (var3 + 2)];
                        int var17 = var5[var8 + 1 + (var7 + 1 + 1) * (var3 + 2)];
                        if (var14 == Biome.DESERT.id
                            || var15 == Biome.DESERT.id
                            || var16 == Biome.DESERT.id
                            || var17 == Biome.DESERT.id
                            || var14 == Biome.COLD_TAIGA.id
                            || var15 == Biome.COLD_TAIGA.id
                            || var16 == Biome.COLD_TAIGA.id
                            || var17 == Biome.COLD_TAIGA.id
                            || var14 == Biome.ICE_PLAINS.id
                            || var15 == Biome.ICE_PLAINS.id
                            || var16 == Biome.ICE_PLAINS.id
                            || var17 == Biome.ICE_PLAINS.id) {
                            var6[var8 + var7 * var3] = Biome.PLAINS.id;
                        } else if (var14 != Biome.JUNGLE.id && var17 != Biome.JUNGLE.id && var15 != Biome.JUNGLE.id && var16 != Biome.JUNGLE.id) {
                            var6[var8 + var7 * var3] = var9;
                        } else {
                            var6[var8 + var7 * var3] = Biome.JUNGLE_EDGE.id;
                        }
                    } else {
                        var6[var8 + var7 * var3] = var9;
                    }
                }
            }
        }

        return var6;
    }

    private boolean method_6592(int[] var1, int[] var2, int var3, int var4, int var5, int var6, int var7, int var8) {
        if (!compareBiomes(var6, var7)) {
            return false;
        }

        int var9 = var1[var3 + 1 + (var4 + 1 - 1) * (var5 + 2)];
        int var10 = var1[var3 + 1 + 1 + (var4 + 1) * (var5 + 2)];
        int var11 = var1[var3 + 1 - 1 + (var4 + 1) * (var5 + 2)];
        int var12 = var1[var3 + 1 + (var4 + 1 + 1) * (var5 + 2)];
        if (this.method_6593(var9, var7) && this.method_6593(var10, var7) && this.method_6593(var11, var7) && this.method_6593(var12, var7)) {
            var2[var3 + var4 * var5] = var6;
        } else {
            var2[var3 + var4 * var5] = var8;
        }

        return true;
    }

    private boolean method_6594(int[] var1, int[] var2, int var3, int var4, int var5, int var6, int var7, int var8) {
        if (var6 != var7) {
            return false;
        }

        int var9 = var1[var3 + 1 + (var4 + 1 - 1) * (var5 + 2)];
        int var10 = var1[var3 + 1 + 1 + (var4 + 1) * (var5 + 2)];
        int var11 = var1[var3 + 1 - 1 + (var4 + 1) * (var5 + 2)];
        int var12 = var1[var3 + 1 + (var4 + 1 + 1) * (var5 + 2)];
        if (compareBiomes(var9, var7) && compareBiomes(var10, var7) && compareBiomes(var11, var7) && compareBiomes(var12, var7)) {
            var2[var3 + var4 * var5] = var6;
        } else {
            var2[var3 + var4 * var5] = var8;
        }

        return true;
    }

    private boolean method_6593(int var1, int var2) {
        if (compareBiomes(var1, var2)) {
            return true;
        } else {
            Biome var3 = Biome.byId(var1);
            Biome var4 = Biome.byId(var2);
            if (var3 != null && var4 != null) {
                class_1743 var5 = var3.method_6432();
                class_1743 var6 = var4.method_6432();
                return var5 == var6 || var5 == class_1743.MEDIUM || var6 == class_1743.MEDIUM;
            } else {
                return false;
            }
        }
    }
}

