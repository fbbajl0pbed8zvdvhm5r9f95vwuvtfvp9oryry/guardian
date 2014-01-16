package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.IntCache;

public class OceanRiverMixerLayer extends Layer {
    private Layer biomeLayer;
    private Layer riverLayer;

    public OceanRiverMixerLayer(long var1, Layer var3, Layer var4) {
        super(var1);
        this.biomeLayer = var3;
        this.riverLayer = var4;
    }

    @Override
    public void setLocalWorldSeed(long var1) {
        this.biomeLayer.setLocalWorldSeed(var1);
        this.riverLayer.setLocalWorldSeed(var1);
        super.setLocalWorldSeed(var1);
    }

    @Override
    public int[] getArea(int var1, int var2, int var3, int var4) {
        int[] var5 = this.biomeLayer.getArea(var1, var2, var3, var4);
        int[] var6 = this.riverLayer.getArea(var1, var2, var3, var4);
        int[] var7 = IntCache.push(var3 * var4);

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

