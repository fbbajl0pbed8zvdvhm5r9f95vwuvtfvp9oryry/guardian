package net.minecraft.world.biome.layer.traits;

import net.minecraft.unmapped.C_60788284;
import net.minecraft.world.biome.area.Area;
import net.minecraft.world.biome.area.AreaFactory;
import net.minecraft.world.biome.context.BigContext;

public interface AreaTransformer1 extends C_60788284 {
    default <R extends Area> AreaFactory<R> run(BigContext<R> bigContext, AreaFactory<R> areaFactory) {
        return () -> {
            R area = areaFactory.make();
            return bigContext.createResult((i, j) -> {
                bigContext.initRandom(i, j);
                return this.applyPixel(bigContext, area, i, j);
            }, area);
        };
    }

    int applyPixel(BigContext<?> bigContext, Area area, int i, int j);
}

