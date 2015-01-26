package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.IntCache;

public class OceanRiverMixerLayer extends Layer {
    private Layer biomeLayer;
    private Layer riverLayer;

    public OceanRiverMixerLayer(long l, Layer layer, Layer layer2) {
        super(l);
        this.biomeLayer = layer;
        this.riverLayer = layer2;
    }

    @Override
    public void setLocalWorldSeed(long l) {
        this.biomeLayer.setLocalWorldSeed(l);
        this.riverLayer.setLocalWorldSeed(l);
        super.setLocalWorldSeed(l);
    }

    @Override
    public int[] getArea(int i, int j, int k, int l) {
        int[] is = this.biomeLayer.getArea(i, j, k, l);
        int[] js = this.riverLayer.getArea(i, j, k, l);
        int[] ks = IntCache.push(k * l);

        for (int m = 0; m < k * l; m++) {
            if (is[m] == Biome.OCEAN.id || is[m] == Biome.DEEP_OCEAN.id) {
                ks[m] = is[m];
            } else if (js[m] == Biome.RIVER.id) {
                if (is[m] == Biome.ICE_PLAINS.id) {
                    ks[m] = Biome.FROZEN_RIVER.id;
                } else if (is[m] != Biome.MUSHROOM_ISLAND.id && is[m] != Biome.MUSHROOM_ISLAND_SHORE.id) {
                    ks[m] = js[m] & 0xFF;
                } else {
                    ks[m] = Biome.MUSHROOM_ISLAND_SHORE.id;
                }
            } else {
                ks[m] = is[m];
            }
        }

        return ks;
    }
}

