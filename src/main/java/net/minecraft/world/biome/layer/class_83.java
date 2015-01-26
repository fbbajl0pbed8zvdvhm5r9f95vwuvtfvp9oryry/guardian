package net.minecraft.world.biome.layer;

import net.minecraft.util.collection.IntArrayCache;

public class class_83 extends Layer {
    public class_83(long l, Layer layer) {
        super(l);
        super.field_172 = layer;
    }

    @Override
    public int[] method_143(int i, int j, int k, int l) {
        i -= 2;
        j -= 2;
        int m = i >> 2;
        int n = j >> 2;
        int o = (k >> 2) + 2;
        int p = (l >> 2) + 2;
        int[] is = this.field_172.method_143(m, n, o, p);
        int q = o - 1 << 2;
        int r = p - 1 << 2;
        int[] js = IntArrayCache.get(q * r);

        for (int s = 0; s < p - 1; s++) {
            int t = 0;
            int u = is[t + 0 + (s + 0) * o];
            int v = is[t + 0 + (s + 1) * o];

            while (t < o - 1) {
                double d = 3.6;
                this.method_145(t + m << 2, s + n << 2);
                double e = (this.nextInt(1024) / 1024.0 - 0.5) * 3.6;
                double f = (this.nextInt(1024) / 1024.0 - 0.5) * 3.6;
                this.method_145(t + m + 1 << 2, s + n << 2);
                double g = (this.nextInt(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
                double h = (this.nextInt(1024) / 1024.0 - 0.5) * 3.6;
                this.method_145(t + m << 2, s + n + 1 << 2);
                double w = (this.nextInt(1024) / 1024.0 - 0.5) * 3.6;
                double x = (this.nextInt(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
                this.method_145(t + m + 1 << 2, s + n + 1 << 2);
                double y = (this.nextInt(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
                double z = (this.nextInt(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
                int ab = is[t + 1 + (s + 0) * o] & 0xFF;
                int bb = is[t + 1 + (s + 1) * o] & 0xFF;

                for (int cb = 0; cb < 4; cb++) {
                    int db = ((s << 2) + cb) * q + (t << 2);

                    for (int eb = 0; eb < 4; eb++) {
                        double fb = (cb - f) * (cb - f) + (eb - e) * (eb - e);
                        double gb = (cb - h) * (cb - h) + (eb - g) * (eb - g);
                        double hb = (cb - x) * (cb - x) + (eb - w) * (eb - w);
                        double ib = (cb - z) * (cb - z) + (eb - y) * (eb - y);
                        if (fb < gb && fb < hb && fb < ib) {
                            js[db++] = u;
                        } else if (gb < fb && gb < hb && gb < ib) {
                            js[db++] = ab;
                        } else if (hb < fb && hb < gb && hb < ib) {
                            js[db++] = v;
                        } else {
                            js[db++] = bb;
                        }
                    }
                }

                u = ab;
                v = bb;
                t++;
            }
        }

        int[] ks = IntArrayCache.get(k * l);

        for (int jb = 0; jb < l; jb++) {
            System.arraycopy(js, (jb + (j & 3)) * q + (i & 3), ks, jb * k, k);
        }

        return ks;
    }
}

