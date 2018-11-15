package net.minecraft.world.biome.layer.traits;

import net.minecraft.world.biome.area.Area;
import net.minecraft.world.biome.area.AreaFactory;
import net.minecraft.world.biome.context.BigContext;
import net.minecraft.world.biome.context.Context;

public interface AreaTransformer0 {
    default <R extends Area> AreaFactory<R> run(BigContext<R> bigContext) {
        return () -> bigContext.createResult((i, j) -> {
            bigContext.initRandom(i, j);
            return this.applyPixel(bigContext, i, j);
        });
    }

    int applyPixel(Context context, int i, int j);
}

