package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.IntCache;

public class RiverLayer extends Layer {
    public RiverLayer(long l, Layer layer) {
        super(l);
        super.parent = layer;
    }

    @Override
    public int[] getArea(int i, int j, int k, int l) {
        int m = i - 1;
        int n = j - 1;
        int o = k + 2;
        int p = l + 2;
        int[] is = this.parent.getArea(m, n, o, p);
        int[] js = IntCache.push(k * l);

        for (int q = 0; q < l; q++) {
            for (int r = 0; r < k; r++) {
                int s = this.makeCurves(is[r + 0 + (q + 1) * o]);
                int t = this.makeCurves(is[r + 2 + (q + 1) * o]);
                int u = this.makeCurves(is[r + 1 + (q + 0) * o]);
                int v = this.makeCurves(is[r + 1 + (q + 2) * o]);
                int w = this.makeCurves(is[r + 1 + (q + 1) * o]);
                if (w == s && w == u && w == t && w == v) {
                    js[r + q * k] = -1;
                } else {
                    js[r + q * k] = Biome.getId(Biomes.RIVER);
                }
            }
        }

        return js;
    }

    private int makeCurves(int i) {
        return i >= 2 ? 2 + (i & 1) : i;
    }
}

