package net.minecraft.world.biome.layer;

public enum CellScaleLayer implements ParentedLayer {
    field_16200;

    @Override
    public int sample(LayerSampleContext<?> layerSampleContext, LayerSampler layerSampler, int i, int j) {
        int k = i - 2;
        int l = j - 2;
        int m = k >> 2;
        int n = l >> 2;
        int o = m << 2;
        int p = n << 2;
        layerSampleContext.initSeed(o, p);
        double d = (layerSampleContext.nextInt(1024) / 1024.0 - 0.5) * 3.6;
        double e = (layerSampleContext.nextInt(1024) / 1024.0 - 0.5) * 3.6;
        layerSampleContext.initSeed(o + 4, p);
        double f = (layerSampleContext.nextInt(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
        double g = (layerSampleContext.nextInt(1024) / 1024.0 - 0.5) * 3.6;
        layerSampleContext.initSeed(o, p + 4);
        double h = (layerSampleContext.nextInt(1024) / 1024.0 - 0.5) * 3.6;
        double q = (layerSampleContext.nextInt(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
        layerSampleContext.initSeed(o + 4, p + 4);
        double r = (layerSampleContext.nextInt(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
        double s = (layerSampleContext.nextInt(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
        int t = k & 3;
        int u = l & 3;
        double v = (u - e) * (u - e) + (t - d) * (t - d);
        double w = (u - g) * (u - g) + (t - f) * (t - f);
        double x = (u - q) * (u - q) + (t - h) * (t - h);
        double y = (u - s) * (u - s) + (t - r) * (t - r);
        if (v < w && v < x && v < y) {
            return layerSampler.sample(this.transformX(o), this.transformZ(p));
        } else if (w < v && w < x && w < y) {
            return layerSampler.sample(this.transformX(o + 4), this.transformZ(p)) & 0xFF;
        } else {
            return x < v && x < w && x < y
                ? layerSampler.sample(this.transformX(o), this.transformZ(p + 4))
                : layerSampler.sample(this.transformX(o + 4), this.transformZ(p + 4)) & 0xFF;
        }
    }

    @Override
    public int transformX(int i) {
        return i >> 2;
    }

    @Override
    public int transformZ(int i) {
        return i >> 2;
    }
}

