package net.minecraft.world.level.newbiome.context;

import net.minecraft.world.level.newbiome.area.Area;
import net.minecraft.world.level.newbiome.layer.traits.PixelTransformer;

public interface BigContext<R extends Area> extends Context {
    void initRandom(long x, long z);

    R createResult(PixelTransformer pixelTransformer);

    default R createResult(PixelTransformer pixelTransformer, R area) {
        return this.createResult(pixelTransformer);
    }

    default R createResult(PixelTransformer pixelTransformer, R firstArea, R secondArea) {
        return this.createResult(pixelTransformer);
    }

    default int random(int i, int j) {
        return this.nextRandom(2) == 0 ? i : j;
    }

    default int random(int i, int j, int k, int l) {
        int m = this.nextRandom(4);
        if (m == 0) {
            return i;
        } else if (m == 1) {
            return j;
        } else {
            return m == 2 ? k : l;
        }
    }
}

