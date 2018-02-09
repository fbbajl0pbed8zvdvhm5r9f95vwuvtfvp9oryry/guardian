package net.minecraft.world.biome.context;

import net.minecraft.world.biome.area.Area;
import net.minecraft.world.biome.area.ParentArea;
import net.minecraft.world.biome.layer.traits.PixelTransformer;

public interface BigContext<R extends Area> extends Context {
    void initRandom(long l, long m);

    R createResult(ParentArea parentArea, PixelTransformer pixelTransformer);

    default R createResult(ParentArea parentArea, PixelTransformer pixelTransformer, R area) {
        return this.createResult(parentArea, pixelTransformer);
    }

    default R createResult(ParentArea parentArea, PixelTransformer pixelTransformer, R area, R area2) {
        return this.createResult(parentArea, pixelTransformer);
    }

    int pickInt(int... is);
}

