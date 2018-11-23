package net.minecraft.world.biome.context;

import net.minecraft.world.biome.area.Area;
import net.minecraft.world.biome.layer.traits.PixelTransformer;

public interface BigContext<R extends Area> extends Context {
    void initRandom(long l, long m);

    R createResult(PixelTransformer pixelTransformer);

    default R createResult(PixelTransformer pixelTransformer, R area) {
        return this.createResult(pixelTransformer);
    }

    default R createResult(PixelTransformer pixelTransformer, R area, R area2) {
        return this.createResult(pixelTransformer);
    }

    default int m_02535687(int i, int j) {
        return this.nextInt(2) == 0 ? i : j;
    }

    default int m_65535023(int i, int j, int k, int l) {
        int m = this.nextInt(4);
        if (m == 0) {
            return i;
        } else if (m == 1) {
            return j;
        } else {
            return m == 2 ? k : l;
        }
    }
}

