package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.area.Area;
import net.minecraft.world.biome.context.BigContext;
import net.minecraft.world.biome.layer.traits.AreaTransformer1;

public enum VoronoiZoomLayer implements AreaTransformer1 {
    INSTANCE;

    @Override
    public int applyPixel(BigContext<?> bigContext, Area area, int i, int j) {
        int k = i - 2;
        int l = j - 2;
        int m = k >> 2;
        int n = l >> 2;
        int o = m << 2;
        int p = n << 2;
        bigContext.initRandom(o, p);
        double d = (bigContext.nextInt(1024) / 1024.0 - 0.5) * 3.6;
        double e = (bigContext.nextInt(1024) / 1024.0 - 0.5) * 3.6;
        bigContext.initRandom(o + 4, p);
        double f = (bigContext.nextInt(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
        double g = (bigContext.nextInt(1024) / 1024.0 - 0.5) * 3.6;
        bigContext.initRandom(o, p + 4);
        double h = (bigContext.nextInt(1024) / 1024.0 - 0.5) * 3.6;
        double q = (bigContext.nextInt(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
        bigContext.initRandom(o + 4, p + 4);
        double r = (bigContext.nextInt(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
        double s = (bigContext.nextInt(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
        int t = k & 3;
        int u = l & 3;
        double v = (u - e) * (u - e) + (t - d) * (t - d);
        double w = (u - g) * (u - g) + (t - f) * (t - f);
        double x = (u - q) * (u - q) + (t - h) * (t - h);
        double y = (u - s) * (u - s) + (t - r) * (t - r);
        if (v < w && v < x && v < y) {
            return area.get(this.m_60218338(o), this.m_83533959(p));
        } else if (w < v && w < x && w < y) {
            return area.get(this.m_60218338(o + 4), this.m_83533959(p)) & 0xFF;
        } else {
            return x < v && x < w && x < y
                ? area.get(this.m_60218338(o), this.m_83533959(p + 4))
                : area.get(this.m_60218338(o + 4), this.m_83533959(p + 4)) & 0xFF;
        }
    }

    @Override
    public int m_60218338(int i) {
        return i >> 2;
    }

    @Override
    public int m_83533959(int i) {
        return i >> 2;
    }
}

