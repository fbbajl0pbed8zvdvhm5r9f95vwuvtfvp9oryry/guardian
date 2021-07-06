package net.minecraft.world.level.newbiome.layer.traits;

import net.minecraft.world.level.newbiome.area.Area;
import net.minecraft.world.level.newbiome.area.AreaFactory;
import net.minecraft.world.level.newbiome.context.BigContext;
import net.minecraft.world.level.newbiome.context.Context;

/**
 * A transformer which merges two different areas.
 */
public interface AreaTransformer2 extends DimensionTransformer {
    default <R extends Area> AreaFactory<R> run(BigContext<R> context, AreaFactory<R> firstArea, AreaFactory<R> secondArea) {
        return () -> {
            R area = firstArea.make();
            R area2 = secondArea.make();
            return context.createResult((x, y) -> {
                context.initRandom(x, y);
                return this.applyPixel(context, area, area2, x, y);
            }, area, area2);
        };
    }

    int applyPixel(Context context, Area firstArea, Area secondArea, int x, int y);
}

