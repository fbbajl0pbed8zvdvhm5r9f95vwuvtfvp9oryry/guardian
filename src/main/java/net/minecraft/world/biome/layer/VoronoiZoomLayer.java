package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.area.Area;
import net.minecraft.world.biome.area.ParentArea;
import net.minecraft.world.biome.context.BigContext;
import net.minecraft.world.biome.layer.traits.AreaTransformer1;

public enum VoronoiZoomLayer implements AreaTransformer1 {
    INSTANCE;

    @Override
    public int applyPixel(BigContext<?> bigContext, ParentArea parentArea, Area area, int i, int j) {
        int k = i + parentArea.getX() - 2;
        int l = j + parentArea.getZ() - 2;
        int m = parentArea.getX() >> 2;
        int n = parentArea.getZ() >> 2;
        int o = (k >> 2) - m;
        int p = (l >> 2) - n;
        bigContext.initRandom(o + m << 2, p + n << 2);
        double d = (bigContext.nextInt(1024) / 1024.0 - 0.5) * 3.6;
        double e = (bigContext.nextInt(1024) / 1024.0 - 0.5) * 3.6;
        bigContext.initRandom(o + m + 1 << 2, p + n << 2);
        double f = (bigContext.nextInt(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
        double g = (bigContext.nextInt(1024) / 1024.0 - 0.5) * 3.6;
        bigContext.initRandom(o + m << 2, p + n + 1 << 2);
        double h = (bigContext.nextInt(1024) / 1024.0 - 0.5) * 3.6;
        double q = (bigContext.nextInt(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
        bigContext.initRandom(o + m + 1 << 2, p + n + 1 << 2);
        double r = (bigContext.nextInt(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
        double s = (bigContext.nextInt(1024) / 1024.0 - 0.5) * 3.6 + 4.0;
        int t = k & 3;
        int u = l & 3;
        double v = (u - e) * (u - e) + (t - d) * (t - d);
        double w = (u - g) * (u - g) + (t - f) * (t - f);
        double x = (u - q) * (u - q) + (t - h) * (t - h);
        double y = (u - s) * (u - s) + (t - r) * (t - r);
        if (v < w && v < x && v < y) {
            return area.get(o + 0, p + 0);
        } else if (w < v && w < x && w < y) {
            return area.get(o + 1, p + 0) & 0xFF;
        } else {
            return x < v && x < w && x < y ? area.get(o + 0, p + 1) : area.get(o + 1, p + 1) & 0xFF;
        }
    }

    @Override
    public ParentArea transformParentArea(ParentArea parentArea) {
        int i = parentArea.getX() >> 2;
        int j = parentArea.getZ() >> 2;
        int k = (parentArea.getSizeX() >> 2) + 2;
        int l = (parentArea.getSizeZ() >> 2) + 2;
        return new ParentArea(i, j, k, l);
    }
}

