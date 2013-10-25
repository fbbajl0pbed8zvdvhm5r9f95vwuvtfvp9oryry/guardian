package net.minecraft.world.biome.layer;

import net.minecraft.util.collection.IntArrayCache;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.JungleBiome;
import net.minecraft.world.biome.MesaBiome;

public class class_80 extends Layer {
    public class_80(long var1, Layer var3) {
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
                Biome var10 = Biome.byId(var9);
                if (var9 == Biome.MUSHROOM_ISLAND.id) {
                    int var11 = var5[var8 + 1 + (var7 + 1 - 1) * (var3 + 2)];
                    int var12 = var5[var8 + 1 + 1 + (var7 + 1) * (var3 + 2)];
                    int var13 = var5[var8 + 1 - 1 + (var7 + 1) * (var3 + 2)];
                    int var14 = var5[var8 + 1 + (var7 + 1 + 1) * (var3 + 2)];
                    if (var11 != Biome.OCEAN.id && var12 != Biome.OCEAN.id && var13 != Biome.OCEAN.id && var14 != Biome.OCEAN.id) {
                        var6[var8 + var7 * var3] = var9;
                    } else {
                        var6[var8 + var7 * var3] = Biome.MUSHROOM_ISLAND_SHORE.id;
                    }
                } else if (var10 != null && var10.asClass() == JungleBiome.class) {
                    int var17 = var5[var8 + 1 + (var7 + 1 - 1) * (var3 + 2)];
                    int var20 = var5[var8 + 1 + 1 + (var7 + 1) * (var3 + 2)];
                    int var23 = var5[var8 + 1 - 1 + (var7 + 1) * (var3 + 2)];
                    int var26 = var5[var8 + 1 + (var7 + 1 + 1) * (var3 + 2)];
                    if (!this.method_6603(var17) || !this.method_6603(var20) || !this.method_6603(var23) || !this.method_6603(var26)) {
                        var6[var8 + var7 * var3] = Biome.JUNGLE_EDGE.id;
                    } else if (!isOcean(var17) && !isOcean(var20) && !isOcean(var23) && !isOcean(var26)) {
                        var6[var8 + var7 * var3] = var9;
                    } else {
                        var6[var8 + var7 * var3] = Biome.BEACH.id;
                    }
                } else if (var9 == Biome.EXTREME_HILLS.id || var9 == Biome.EXTREME_HILLS_PLUS.id || var9 == Biome.EXTREME_HILLS_EDGE.id) {
                    this.method_6602(var5, var6, var8, var7, var3, var9, Biome.STONE_BEACH.id);
                } else if (var10 != null && var10.isMutatedBiome()) {
                    this.method_6602(var5, var6, var8, var7, var3, var9, Biome.COLD_BEACH.id);
                } else if (var9 == Biome.MESA.id || var9 == Biome.MESA_PLATEAU_F.id) {
                    int var16 = var5[var8 + 1 + (var7 + 1 - 1) * (var3 + 2)];
                    int var19 = var5[var8 + 1 + 1 + (var7 + 1) * (var3 + 2)];
                    int var22 = var5[var8 + 1 - 1 + (var7 + 1) * (var3 + 2)];
                    int var25 = var5[var8 + 1 + (var7 + 1 + 1) * (var3 + 2)];
                    if (isOcean(var16) || isOcean(var19) || isOcean(var22) || isOcean(var25)) {
                        var6[var8 + var7 * var3] = var9;
                    } else if (this.method_6604(var16) && this.method_6604(var19) && this.method_6604(var22) && this.method_6604(var25)) {
                        var6[var8 + var7 * var3] = var9;
                    } else {
                        var6[var8 + var7 * var3] = Biome.DESERT.id;
                    }
                } else if (var9 != Biome.OCEAN.id && var9 != Biome.DEEP_OCEAN.id && var9 != Biome.RIVER.id && var9 != Biome.SWAMPLAND.id) {
                    int var15 = var5[var8 + 1 + (var7 + 1 - 1) * (var3 + 2)];
                    int var18 = var5[var8 + 1 + 1 + (var7 + 1) * (var3 + 2)];
                    int var21 = var5[var8 + 1 - 1 + (var7 + 1) * (var3 + 2)];
                    int var24 = var5[var8 + 1 + (var7 + 1 + 1) * (var3 + 2)];
                    if (!isOcean(var15) && !isOcean(var18) && !isOcean(var21) && !isOcean(var24)) {
                        var6[var8 + var7 * var3] = var9;
                    } else {
                        var6[var8 + var7 * var3] = Biome.BEACH.id;
                    }
                } else {
                    var6[var8 + var7 * var3] = var9;
                }
            }
        }

        return var6;
    }

    private void method_6602(int[] var1, int[] var2, int var3, int var4, int var5, int var6, int var7) {
        if (isOcean(var6)) {
            var2[var3 + var4 * var5] = var6;
        } else {
            int var8 = var1[var3 + 1 + (var4 + 1 - 1) * (var5 + 2)];
            int var9 = var1[var3 + 1 + 1 + (var4 + 1) * (var5 + 2)];
            int var10 = var1[var3 + 1 - 1 + (var4 + 1) * (var5 + 2)];
            int var11 = var1[var3 + 1 + (var4 + 1 + 1) * (var5 + 2)];
            if (!isOcean(var8) && !isOcean(var9) && !isOcean(var10) && !isOcean(var11)) {
                var2[var3 + var4 * var5] = var6;
            } else {
                var2[var3 + var4 * var5] = var7;
            }
        }
    }

    private boolean method_6603(int var1) {
        return Biome.byId(var1) != null && Biome.byId(var1).asClass() == JungleBiome.class
            ? true
            : var1 == Biome.JUNGLE_EDGE.id
                || var1 == Biome.JUNGLE.id
                || var1 == Biome.JUNGLE_HILLS.id
                || var1 == Biome.FOREST.id
                || var1 == Biome.TAIGA.id
                || isOcean(var1);
    }

    private boolean method_6604(int var1) {
        return Biome.byId(var1) != null && Biome.byId(var1) instanceof MesaBiome;
    }
}

