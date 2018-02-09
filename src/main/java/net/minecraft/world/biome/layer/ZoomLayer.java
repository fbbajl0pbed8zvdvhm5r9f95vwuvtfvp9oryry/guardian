package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.area.Area;
import net.minecraft.world.biome.area.ParentArea;
import net.minecraft.world.biome.context.BigContext;
import net.minecraft.world.biome.layer.traits.AreaTransformer1;

public enum ZoomLayer implements AreaTransformer1 {
    NORMAL,
    FUZZY;

    @Override
    public ParentArea transformParentArea(ParentArea parentArea) {
        int i = parentArea.getX() >> 1;
        int j = parentArea.getZ() >> 1;
        int k = (parentArea.getSizeX() >> 1) + 3;
        int l = (parentArea.getSizeZ() >> 1) + 3;
        return new ParentArea(i, j, k, l);
    }

    @Override
    public int applyPixel(BigContext<?> bigContext, ParentArea parentArea, Area area, int i, int j) {
        int k = parentArea.getX() >> 1;
        int l = parentArea.getZ() >> 1;
        int m = i + parentArea.getX();
        int n = j + parentArea.getZ();
        int o = (m >> 1) - k;
        int p = o + 1;
        int q = (n >> 1) - l;
        int r = q + 1;
        int s = area.get(o, q);
        bigContext.initRandom(m >> 1 << 1, n >> 1 << 1);
        int t = m & 1;
        int u = n & 1;
        if (t == 0 && u == 0) {
            return s;
        }

        int v = area.get(o, r);
        int w = bigContext.pickInt(s, v);
        if (t == 0 && u == 1) {
            return w;
        }

        int x = area.get(p, q);
        int y = bigContext.pickInt(s, x);
        if (t == 1 && u == 0) {
            return y;
        }

        int z = area.get(p, r);
        return this.getModeOrRandom(bigContext, s, x, v, z);
    }

    private int getModeOrRandom(BigContext<?> bigContext, int i, int j, int k, int l) {
        if (this == NORMAL) {
            if (j == k && k == l) {
                return j;
            }

            if (i == j && i == k) {
                return i;
            }

            if (i == j && i == l) {
                return i;
            }

            if (i == k && i == l) {
                return i;
            }

            if (i == j && k != l) {
                return i;
            }

            if (i == k && j != l) {
                return i;
            }

            if (i == l && j != k) {
                return i;
            }

            if (j == k && i != l) {
                return j;
            }

            if (j == l && i != k) {
                return j;
            }

            if (k == l && i != j) {
                return k;
            }
        }

        return bigContext.pickInt(i, j, k, l);
    }
}

