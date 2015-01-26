package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.IntCache;

public class RiverInitLayer extends Layer {
    public RiverInitLayer(long l, Layer layer) {
        super(l);
        this.parent = layer;
    }

    @Override
    public int[] getArea(int i, int j, int k, int l) {
        int[] is = this.parent.getArea(i, j, k, l);
        int[] js = IntCache.push(k * l);

        for (int m = 0; m < l; m++) {
            for (int n = 0; n < k; n++) {
                this.setChunkSeed(n + i, m + j);
                js[n + m * k] = is[n + m * k] > 0 ? this.nextInt(299999) + 2 : 0;
            }
        }

        return js;
    }
}

