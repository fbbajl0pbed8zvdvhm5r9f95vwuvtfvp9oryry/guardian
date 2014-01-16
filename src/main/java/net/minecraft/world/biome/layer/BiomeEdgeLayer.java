package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biome__TemperatureCategory;
import net.minecraft.world.biome.IntCache;

public class BiomeEdgeLayer extends Layer {
    public BiomeEdgeLayer(long var1, Layer var3) {
        super(var1);
        this.parent = var3;
    }

    @Override
    public int[] getArea(int var1, int var2, int var3, int var4) {
        int[] var5 = this.parent.getArea(var1 - 1, var2 - 1, var3 + 2, var4 + 2);
        int[] var6 = IntCache.push(var3 * var4);

        for (int var7 = 0; var7 < var4; var7++) {
            for (int var8 = 0; var8 < var3; var8++) {
                this.setChunkSeed(var8 + var1, var7 + var2);
                int var9 = var5[var8 + 1 + (var7 + 1) * (var3 + 2)];
                if (!this.checkEdge(var5, var6, var8, var7, var3, var9, Biome.EXTREME_HILLS.id, Biome.EXTREME_HILLS_EDGE.id)
                    && !this.checkEdgeStrict(var5, var6, var8, var7, var3, var9, Biome.MESA_PLATEAU_F.id, Biome.MESA.id)
                    && !this.checkEdgeStrict(var5, var6, var8, var7, var3, var9, Biome.MESA_PLATEAU.id, Biome.MESA.id)
                    && !this.checkEdgeStrict(var5, var6, var8, var7, var3, var9, Biome.MEGA_TAIGA.id, Biome.TAIGA.id)) {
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

    private boolean checkEdge(int[] var1, int[] var2, int var3, int var4, int var5, int var6, int var7, int var8) {
        if (!isSame(var6, var7)) {
            return false;
        }

        int var9 = var1[var3 + 1 + (var4 + 1 - 1) * (var5 + 2)];
        int var10 = var1[var3 + 1 + 1 + (var4 + 1) * (var5 + 2)];
        int var11 = var1[var3 + 1 - 1 + (var4 + 1) * (var5 + 2)];
        int var12 = var1[var3 + 1 + (var4 + 1 + 1) * (var5 + 2)];
        if (this.isValidTemperatureEdge(var9, var7)
            && this.isValidTemperatureEdge(var10, var7)
            && this.isValidTemperatureEdge(var11, var7)
            && this.isValidTemperatureEdge(var12, var7)) {
            var2[var3 + var4 * var5] = var6;
        } else {
            var2[var3 + var4 * var5] = var8;
        }

        return true;
    }

    private boolean checkEdgeStrict(int[] var1, int[] var2, int var3, int var4, int var5, int var6, int var7, int var8) {
        if (var6 != var7) {
            return false;
        }

        int var9 = var1[var3 + 1 + (var4 + 1 - 1) * (var5 + 2)];
        int var10 = var1[var3 + 1 + 1 + (var4 + 1) * (var5 + 2)];
        int var11 = var1[var3 + 1 - 1 + (var4 + 1) * (var5 + 2)];
        int var12 = var1[var3 + 1 + (var4 + 1 + 1) * (var5 + 2)];
        if (isSame(var9, var7) && isSame(var10, var7) && isSame(var11, var7) && isSame(var12, var7)) {
            var2[var3 + var4 * var5] = var6;
        } else {
            var2[var3 + var4 * var5] = var8;
        }

        return true;
    }

    private boolean isValidTemperatureEdge(int var1, int var2) {
        if (isSame(var1, var2)) {
            return true;
        } else {
            Biome var3 = Biome.byId(var1);
            Biome var4 = Biome.byId(var2);
            if (var3 != null && var4 != null) {
                Biome__TemperatureCategory var5 = var3.getTemperatureCategory();
                Biome__TemperatureCategory var6 = var4.getTemperatureCategory();
                return var5 == var6 || var5 == Biome__TemperatureCategory.MEDIUM || var6 == Biome__TemperatureCategory.MEDIUM;
            } else {
                return false;
            }
        }
    }
}

