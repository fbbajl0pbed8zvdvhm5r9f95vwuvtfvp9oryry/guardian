package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.IntCache;

public class OceanRiverMixerLayer extends Layer {
    private final Layer biomeLayer;
    private final Layer riverLayer;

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
            if (is[m] == Biome.getId(Biomes.OCEAN) || is[m] == Biome.getId(Biomes.DEEP_OCEAN)) {
                ks[m] = is[m];
            } else if (js[m] == Biome.getId(Biomes.RIVER)) {
                if (is[m] == Biome.getId(Biomes.ICE_FLATS)) {
                    ks[m] = Biome.getId(Biomes.FROZEN_RIVER);
                } else if (is[m] != Biome.getId(Biomes.MUSHROOM_ISLAND) && is[m] != Biome.getId(Biomes.MUSHROOM_ISLAND_SHORE)) {
                    ks[m] = js[m] & 0xFF;
                } else {
                    ks[m] = Biome.getId(Biomes.MUSHROOM_ISLAND_SHORE);
                }
            } else {
                ks[m] = is[m];
            }
        }

        return ks;
    }
}

