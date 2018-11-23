package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.area.Area;
import net.minecraft.world.biome.context.BigContext;
import net.minecraft.world.biome.layer.traits.AreaTransformer1;

public enum ZoomLayer implements AreaTransformer1 {
    NORMAL,
    FUZZY {
        @Override
        protected int getModeOrRandom(BigContext<?> bigContext, int i, int j, int k, int l) {
            return bigContext.m_65535023(i, j, k, l);
        }
    };

    ZoomLayer() {
    }

    @Override
    public int m_60218338(int i) {
        return i >> 1;
    }

    @Override
    public int m_83533959(int i) {
        return i >> 1;
    }

    @Override
    public int applyPixel(BigContext<?> bigContext, Area area, int i, int j) {
        int k = area.get(this.m_60218338(i), this.m_83533959(j));
        bigContext.initRandom(i >> 1 << 1, j >> 1 << 1);
        int l = i & 1;
        int m = j & 1;
        if (l == 0 && m == 0) {
            return k;
        }

        int n = area.get(this.m_60218338(i), this.m_83533959(j + 1));
        int o = bigContext.m_02535687(k, n);
        if (l == 0 && m == 1) {
            return o;
        }

        int p = area.get(this.m_60218338(i + 1), this.m_83533959(j));
        int q = bigContext.m_02535687(k, p);
        if (l == 1 && m == 0) {
            return q;
        }

        int r = area.get(this.m_60218338(i + 1), this.m_83533959(j + 1));
        return this.getModeOrRandom(bigContext, k, p, n, r);
    }

    protected int getModeOrRandom(BigContext<?> bigContext, int i, int j, int k, int l) {
        if (j == k && k == l) {
            return j;
        } else if (i == j && i == k) {
            return i;
        } else if (i == j && i == l) {
            return i;
        } else if (i == k && i == l) {
            return i;
        } else if (i == j && k != l) {
            return i;
        } else if (i == k && j != l) {
            return i;
        } else if (i == l && j != k) {
            return i;
        } else if (j == k && i != l) {
            return j;
        } else if (j == l && i != k) {
            return j;
        } else {
            return k == l && i != j ? k : bigContext.m_65535023(i, j, k, l);
        }
    }
}

