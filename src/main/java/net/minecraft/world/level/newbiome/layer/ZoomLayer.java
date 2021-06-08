package net.minecraft.world.level.newbiome.layer;

import net.minecraft.world.level.newbiome.area.Area;
import net.minecraft.world.level.newbiome.context.BigContext;
import net.minecraft.world.level.newbiome.layer.traits.AreaTransformer1;

public enum ZoomLayer implements AreaTransformer1 {
    NORMAL,
    FUZZY {
        @Override
        protected int modeOrRandom(BigContext<?> context, int first, int second, int third, int fourth) {
            return context.random(first, second, third, fourth);
        }
    };

    private static final int ZOOM_BITS = 1;
    private static final int ZOOM_MASK = 1;

    @Override
    public int getParentX(int x) {
        return x >> 1;
    }

    @Override
    public int getParentY(int z) {
        return z >> 1;
    }

    @Override
    public int applyPixel(BigContext<?> context, Area area, int x, int z) {
        int i = area.get(this.getParentX(x), this.getParentY(z));
        context.initRandom(x >> 1 << 1, z >> 1 << 1);
        int j = x & 1;
        int k = z & 1;
        if (j == 0 && k == 0) {
            return i;
        }

        int l = area.get(this.getParentX(x), this.getParentY(z + 1));
        int m = context.random(i, l);
        if (j == 0 && k == 1) {
            return m;
        }

        int n = area.get(this.getParentX(x + 1), this.getParentY(z));
        int o = context.random(i, n);
        if (j == 1 && k == 0) {
            return o;
        }

        int p = area.get(this.getParentX(x + 1), this.getParentY(z + 1));
        return this.modeOrRandom(context, i, n, l, p);
    }

    protected int modeOrRandom(BigContext<?> context, int first, int second, int third, int fourth) {
        if (second == third && third == fourth) {
            return second;
        } else if (first == second && first == third) {
            return first;
        } else if (first == second && first == fourth) {
            return first;
        } else if (first == third && first == fourth) {
            return first;
        } else if (first == second && third != fourth) {
            return first;
        } else if (first == third && second != fourth) {
            return first;
        } else if (first == fourth && second != third) {
            return first;
        } else if (second == third && first != fourth) {
            return second;
        } else if (second == fourth && first != third) {
            return second;
        } else {
            return third == fourth && first != second ? third : context.random(first, second, third, fourth);
        }
    }
}

