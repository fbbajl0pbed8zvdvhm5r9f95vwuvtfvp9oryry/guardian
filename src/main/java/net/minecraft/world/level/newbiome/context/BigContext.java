package net.minecraft.world.level.newbiome.context;

import net.minecraft.world.level.newbiome.area.Area;
import net.minecraft.world.level.newbiome.layer.traits.PixelTransformer;

public interface BigContext<R extends Area> extends Context {
    void initRandom(long x, long z);

    R createResult(PixelTransformer transformer);

    default R createResult(PixelTransformer transformer, R area) {
        return this.createResult(transformer);
    }

    default R createResult(PixelTransformer transformer, R firstArea, R secondArea) {
        return this.createResult(transformer);
    }

    /**
     * Chooses randomly between {@code first} and {@code second}.
     */
    default int random(int first, int second) {
        return this.nextRandom(2) == 0 ? first : second;
    }

    /**
     * Chooses randomly between four choices.
     */
    default int random(int first, int second, int third, int fourth) {
        int i = this.nextRandom(4);
        if (i == 0) {
            return first;
        } else if (i == 1) {
            return second;
        } else {
            return i == 2 ? third : fourth;
        }
    }
}

