package net.minecraft.world.level.newbiome.layer.traits;

import net.minecraft.world.level.newbiome.area.Area;
import net.minecraft.world.level.newbiome.area.AreaFactory;
import net.minecraft.world.level.newbiome.context.BigContext;

public interface AreaTransformer1 extends DimensionTransformer {
    default <R extends Area> AreaFactory<R> run(BigContext<R> context, AreaFactory<R> areaFactory) {
        return () -> {
            R area = areaFactory.make();
            return context.createResult((i, j) -> {
                context.initRandom(i, j);
                return this.applyPixel(context, area, i, j);
            }, area);
        };
    }

    int applyPixel(BigContext<?> context, Area area, int x, int z);
}

