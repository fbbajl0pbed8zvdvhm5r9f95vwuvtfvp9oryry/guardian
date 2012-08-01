package net.minecraft.world.biome.layer;

import net.minecraft.util.collection.IntArrayCache;
import net.minecraft.world.biome.Biome;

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
                if (var9 == Biome.MUSHROOM_ISLAND.id) {
                    int var10 = var5[var8 + 1 + (var7 + 1 - 1) * (var3 + 2)];
                    int var11 = var5[var8 + 1 + 1 + (var7 + 1) * (var3 + 2)];
                    int var12 = var5[var8 + 1 - 1 + (var7 + 1) * (var3 + 2)];
                    int var13 = var5[var8 + 1 + (var7 + 1 + 1) * (var3 + 2)];
                    if (var10 != Biome.OCEAN.id && var11 != Biome.OCEAN.id && var12 != Biome.OCEAN.id && var13 != Biome.OCEAN.id) {
                        var6[var8 + var7 * var3] = var9;
                    } else {
                        var6[var8 + var7 * var3] = Biome.MUSHROOM_ISLAND_SHORE.id;
                    }
                } else if (var9 != Biome.OCEAN.id && var9 != Biome.RIVER.id && var9 != Biome.SWAMPLAND.id && var9 != Biome.EXTREME_HILLS.id) {
                    int var15 = var5[var8 + 1 + (var7 + 1 - 1) * (var3 + 2)];
                    int var17 = var5[var8 + 1 + 1 + (var7 + 1) * (var3 + 2)];
                    int var19 = var5[var8 + 1 - 1 + (var7 + 1) * (var3 + 2)];
                    int var21 = var5[var8 + 1 + (var7 + 1 + 1) * (var3 + 2)];
                    if (var15 != Biome.OCEAN.id && var17 != Biome.OCEAN.id && var19 != Biome.OCEAN.id && var21 != Biome.OCEAN.id) {
                        var6[var8 + var7 * var3] = var9;
                    } else {
                        var6[var8 + var7 * var3] = Biome.BEACH.id;
                    }
                } else if (var9 == Biome.EXTREME_HILLS.id) {
                    int var14 = var5[var8 + 1 + (var7 + 1 - 1) * (var3 + 2)];
                    int var16 = var5[var8 + 1 + 1 + (var7 + 1) * (var3 + 2)];
                    int var18 = var5[var8 + 1 - 1 + (var7 + 1) * (var3 + 2)];
                    int var20 = var5[var8 + 1 + (var7 + 1 + 1) * (var3 + 2)];
                    if (var14 == Biome.EXTREME_HILLS.id
                        && var16 == Biome.EXTREME_HILLS.id
                        && var18 == Biome.EXTREME_HILLS.id
                        && var20 == Biome.EXTREME_HILLS.id) {
                        var6[var8 + var7 * var3] = var9;
                    } else {
                        var6[var8 + var7 * var3] = Biome.EXTREME_HILLS_EDGE.id;
                    }
                } else {
                    var6[var8 + var7 * var3] = var9;
                }
            }
        }

        return var6;
    }
}

