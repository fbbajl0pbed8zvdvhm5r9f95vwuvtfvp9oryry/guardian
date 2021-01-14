package net.minecraft.world.level.newbiome.layer.traits;

import net.minecraft.world.level.newbiome.area.Area;
import net.minecraft.world.level.newbiome.area.AreaFactory;
import net.minecraft.world.level.newbiome.context.BigContext;
import net.minecraft.world.level.newbiome.context.Context;

public interface AreaTransformer2 extends DimensionTransformer {
    default <R extends Area> AreaFactory<R> run(BigContext<R> context, AreaFactory<R> areaFactory, AreaFactory<R> areaFactoryConflicting) {
        return () -> {
            R area = areaFactory.make();
            R area2 = areaFactoryConflicting.make();
            return context.createResult((i, j) -> {
                context.initRandom(i, j);
                return this.applyPixel(context, area, area2, i, j);
            }, area, area2);
        };
    }

    int applyPixel(Context context, Area area, Area area2, int i, int j);
}

