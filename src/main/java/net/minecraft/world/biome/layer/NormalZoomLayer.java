package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.IntCache;

public class NormalZoomLayer extends Layer {
    public NormalZoomLayer(long l, Layer layer) {
        super(l);
        super.parent = layer;
    }

    @Override
    public int[] getArea(int i, int j, int k, int l) {
        int m = i >> 1;
        int n = j >> 1;
        int o = (k >> 1) + 2;
        int p = (l >> 1) + 2;
        int[] is = this.parent.getArea(m, n, o, p);
        int q = o - 1 << 1;
        int r = p - 1 << 1;
        int[] js = IntCache.push(q * r);

        for (int s = 0; s < p - 1; s++) {
            int t = (s << 1) * q;
            int u = 0;
            int v = is[u + 0 + (s + 0) * o];
            int w = is[u + 0 + (s + 1) * o];

            while (u < o - 1) {
                this.setChunkSeed(u + m << 1, s + n << 1);
                int x = is[u + 1 + (s + 0) * o];
                int y = is[u + 1 + (s + 1) * o];
                js[t] = v;
                js[t++ + q] = this.pickInt(v, w);
                js[t] = this.pickInt(v, x);
                js[t++ + q] = this.getModeOrRandom(v, x, w, y);
                v = x;
                w = y;
                u++;
            }
        }

        int[] ks = IntCache.push(k * l);

        for (int z = 0; z < l; z++) {
            System.arraycopy(js, (z + (j & 1)) * q + (i & 1), ks, z * k, k);
        }

        return ks;
    }

    public static Layer zoom(long l, Layer layer, int i) {
        Layer layer2 = layer;

        for (int j = 0; j < i; j++) {
            layer2 = new NormalZoomLayer(l + j, layer2);
        }

        return layer2;
    }
}

