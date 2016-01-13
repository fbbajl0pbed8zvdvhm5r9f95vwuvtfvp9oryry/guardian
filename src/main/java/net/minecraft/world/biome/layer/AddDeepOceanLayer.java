package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.IntCache;

public class AddDeepOceanLayer extends Layer {
    public AddDeepOceanLayer(long l, Layer layer) {
        super(l);
        this.parent = layer;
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
                int s = is[r + 1 + (q + 1 - 1) * (k + 2)];
                int t = is[r + 1 + 1 + (q + 1) * (k + 2)];
                int u = is[r + 1 - 1 + (q + 1) * (k + 2)];
                int v = is[r + 1 + (q + 1 + 1) * (k + 2)];
                int w = is[r + 1 + (q + 1) * o];
                int x = 0;
                if (s == 0) {
                    x++;
                }

                if (t == 0) {
                    x++;
                }

                if (u == 0) {
                    x++;
                }

                if (v == 0) {
                    x++;
                }

                if (w == 0 && x > 3) {
                    js[r + q * k] = Biome.getId(Biomes.DEEP_OCEAN);
                } else {
                    js[r + q * k] = w;
                }
            }
        }

        return js;
    }
}

