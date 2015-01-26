package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.IntCache;

public class AddSnowLayer extends Layer {
    public AddSnowLayer(long l, Layer layer) {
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
                int s = is[r + 1 + (q + 1) * o];
                this.setChunkSeed(r + i, q + j);
                if (s == 0) {
                    js[r + q * k] = 0;
                } else {
                    int t = this.nextInt(6);
                    byte var15;
                    if (t == 0) {
                        var15 = 4;
                    } else if (t <= 1) {
                        var15 = 3;
                    } else {
                        var15 = 1;
                    }

                    js[r + q * k] = var15;
                }
            }
        }

        return js;
    }
}

