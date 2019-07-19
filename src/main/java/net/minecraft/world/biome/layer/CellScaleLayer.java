package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.layer.type.ParentedLayer;
import net.minecraft.world.biome.layer.util.LayerSampleContext;
import net.minecraft.world.biome.layer.util.LayerSampler;

public enum CellScaleLayer implements ParentedLayer {
    INSTANCE;

    @Override
    public int sample(LayerSampleContext<?> context, LayerSampler parent, int x, int z) {
        int i = x - 2;
        int j = z - 2;
        int k = i >> 2;
        int l = j >> 2;
        int m = k << 2;
        int n = l << 2;
        context.initSeed(m, n);
        double d = (context.nextInt(1024) / 1024.0 - 0.5) * 3.6;
        double e = (context.nextInt(1024) / 1024.0 - 0.5) * 3.6;
        context.initSeed(m + 4, n);
        double f = (context.nextInt(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
        double g = (context.nextInt(1024) / 1024.0 - 0.5) * 3.6;
        context.initSeed(m, n + 4);
        double h = (context.nextInt(1024) / 1024.0 - 0.5) * 3.6;
        double o = (context.nextInt(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
        context.initSeed(m + 4, n + 4);
        double p = (context.nextInt(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
        double q = (context.nextInt(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
        int r = i & 3;
        int s = j & 3;
        double t = (s - e) * (s - e) + (r - d) * (r - d);
        double u = (s - g) * (s - g) + (r - f) * (r - f);
        double v = (s - o) * (s - o) + (r - h) * (r - h);
        double w = (s - q) * (s - q) + (r - p) * (r - p);
        if (t < u && t < v && t < w) {
            return parent.sample(this.transformX(m), this.transformZ(n));
        } else if (u < t && u < v && u < w) {
            return parent.sample(this.transformX(m + 4), this.transformZ(n)) & 0xFF;
        } else {
            return v < t && v < u && v < w
                ? parent.sample(this.transformX(m), this.transformZ(n + 4))
                : parent.sample(this.transformX(m + 4), this.transformZ(n + 4)) & 0xFF;
        }
    }

    @Override
    public int transformX(int x) {
        return x >> 2;
    }

    @Override
    public int transformZ(int y) {
        return y >> 2;
    }
}

