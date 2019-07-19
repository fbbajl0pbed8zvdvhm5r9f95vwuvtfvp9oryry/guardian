package net.minecraft.world.level.newbiome.layer;

import net.minecraft.world.level.newbiome.area.Area;
import net.minecraft.world.level.newbiome.context.BigContext;
import net.minecraft.world.level.newbiome.layer.traits.AreaTransformer1;

public enum VoronoiZoom implements AreaTransformer1 {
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
        double d = (bigContext.nextRandom(1024) / 1024.0 - 0.5) * 3.6;
        double e = (bigContext.nextRandom(1024) / 1024.0 - 0.5) * 3.6;
        bigContext.initRandom(o + 4, p);
        double f = (bigContext.nextRandom(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
        double g = (bigContext.nextRandom(1024) / 1024.0 - 0.5) * 3.6;
        bigContext.initRandom(o, p + 4);
        double h = (bigContext.nextRandom(1024) / 1024.0 - 0.5) * 3.6;
        double q = (bigContext.nextRandom(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
        bigContext.initRandom(o + 4, p + 4);
        double r = (bigContext.nextRandom(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
        double s = (bigContext.nextRandom(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
        int t = k & 3;
        int u = l & 3;
        double v = (u - e) * (u - e) + (t - d) * (t - d);
        double w = (u - g) * (u - g) + (t - f) * (t - f);
        double x = (u - q) * (u - q) + (t - h) * (t - h);
        double y = (u - s) * (u - s) + (t - r) * (t - r);
        if (v < w && v < x && v < y) {
            return area.get(this.getParentX(o), this.getParentY(p));
        } else if (w < v && w < x && w < y) {
            return area.get(this.getParentX(o + 4), this.getParentY(p)) & 0xFF;
        } else {
            return x < v && x < w && x < y
                ? area.get(this.getParentX(o), this.getParentY(p + 4))
                : area.get(this.getParentX(o + 4), this.getParentY(p + 4)) & 0xFF;
        }
    }

    @Override
    public int getParentX(int i) {
        return i >> 2;
    }

    @Override
    public int getParentY(int i) {
        return i >> 2;
    }
}

