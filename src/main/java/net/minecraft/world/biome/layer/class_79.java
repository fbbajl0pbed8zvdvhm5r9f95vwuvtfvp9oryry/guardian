package net.minecraft.world.biome.layer;

import net.minecraft.util.collection.IntArrayCache;
import net.minecraft.world.biome.Biome;

public class class_79 extends Layer {
    private Layer field_176;
    private Layer field_177;

    public class_79(long var1, Layer var3, Layer var4) {
        super(var1);
        this.field_176 = var3;
        this.field_177 = var4;
    }

    @Override
    public void method_144(long var1) {
        this.field_176.method_144(var1);
        this.field_177.method_144(var1);
        super.method_144(var1);
    }

    @Override
    public int[] method_143(int var1, int var2, int var3, int var4) {
        int[] var5 = this.field_176.method_143(var1, var2, var3, var4);
        int[] var6 = this.field_177.method_143(var1, var2, var3, var4);
        int[] var7 = IntArrayCache.get(var3 * var4);

        for (int var8 = 0; var8 < var3 * var4; var8++) {
            if (var5[var8] == Biome.OCEAN.id || var5[var8] == Biome.DEEP_OCEAN.id) {
                var7[var8] = var5[var8];
            } else if (var6[var8] == Biome.RIVER.id) {
                if (var5[var8] == Biome.ICE_PLAINS.id) {
                    var7[var8] = Biome.FROZEN_RIVER.id;
                } else if (var5[var8] != Biome.MUSHROOM_ISLAND.id && var5[var8] != Biome.MUSHROOM_ISLAND_SHORE.id) {
                    var7[var8] = var6[var8] & 0xFF;
                } else {
                    var7[var8] = Biome.MUSHROOM_ISLAND_SHORE.id;
                }
            } else {
                var7[var8] = var5[var8];
            }
        }

        return var7;
    }
}

