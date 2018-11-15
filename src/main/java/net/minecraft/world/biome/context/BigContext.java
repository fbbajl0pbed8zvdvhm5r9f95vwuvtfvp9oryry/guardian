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

    int pickInt(int... is);
}

