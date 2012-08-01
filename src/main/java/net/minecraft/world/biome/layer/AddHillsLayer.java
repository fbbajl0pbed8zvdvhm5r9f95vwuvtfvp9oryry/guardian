package net.minecraft.world.biome.layer;

import net.minecraft.util.collection.IntArrayCache;
import net.minecraft.world.biome.Biome;

public class AddHillsLayer extends Layer {
    public AddHillsLayer(long var1, Layer var3) {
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
                if (this.nextInt(3) == 0) {
                    int var10 = var9;
                    if (var9 == Biome.DESERT.id) {
                        var10 = Biome.DESERT_HILLS.id;
                    } else if (var9 == Biome.FOREST.id) {
                        var10 = Biome.FOREST_HILLS.id;
                    } else if (var9 == Biome.TAIGA.id) {
                        var10 = Biome.TAIGA_HILLS.id;
                    } else if (var9 == Biome.PLAINS.id) {
                        var10 = Biome.FOREST.id;
                    } else if (var9 == Biome.ICE_PLAINS.id) {
                        var10 = Biome.ICE_MOUNTAINS.id;
                    } else if (var9 == Biome.JUNGLE.id) {
                        var10 = Biome.JUNGLE_HILLS.id;
                    }

                    if (var10 == var9) {
                        var6[var8 + var7 * var3] = var9;
                    } else {
                        int var11 = var5[var8 + 1 + (var7 + 1 - 1) * (var3 + 2)];
                        int var12 = var5[var8 + 1 + 1 + (var7 + 1) * (var3 + 2)];
                        int var13 = var5[var8 + 1 - 1 + (var7 + 1) * (var3 + 2)];
                        int var14 = var5[var8 + 1 + (var7 + 1 + 1) * (var3 + 2)];
                        if (var11 == var9 && var12 == var9 && var13 == var9 && var14 == var9) {
                            var6[var8 + var7 * var3] = var10;
                        } else {
                            var6[var8 + var7 * var3] = var9;
                        }
                    }
                } else {
                    var6[var8 + var7 * var3] = var9;
                }
            }
        }

        return var6;
    }
}

