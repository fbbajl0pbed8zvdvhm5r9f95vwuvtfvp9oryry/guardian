package net.minecraft.world.biome.layer.traits;

import net.minecraft.unmapped.C_60788284;
import net.minecraft.world.biome.area.Area;
import net.minecraft.world.biome.area.AreaFactory;
import net.minecraft.world.biome.context.BigContext;
import net.minecraft.world.biome.context.Context;

public interface AreaTransformer2 extends C_60788284 {
    default <R extends Area> AreaFactory<R> run(BigContext<R> bigContext, AreaFactory<R> areaFactory, AreaFactory<R> areaFactory2) {
        return () -> {
            R area = areaFactory.make();
            R area2 = areaFactory2.make();
            return bigContext.createResult((i, j) -> {
                bigContext.initRandom(i, j);
                return this.applyPixel(bigContext, area, area2, i, j);
            }, area, area2);
        };
    }

    int applyPixel(Context context, Area area, Area area2, int i, int j);
}

