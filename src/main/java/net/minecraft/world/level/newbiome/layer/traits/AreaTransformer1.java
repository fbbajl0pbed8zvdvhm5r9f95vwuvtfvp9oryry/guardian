package net.minecraft.world.level.newbiome.layer.traits;

import net.minecraft.world.level.newbiome.area.Area;
import net.minecraft.world.level.newbiome.area.AreaFactory;
import net.minecraft.world.level.newbiome.context.BigContext;

/**
 * A transformer which applies to a previous area and modifies it.
 */
public interface AreaTransformer1 extends DimensionTransformer {
    default <R extends Area> AreaFactory<R> run(BigContext<R> context, AreaFactory<R> area) {
        return () -> {
            R areax = area.make();
            return context.createResult((x, y) -> {
                context.initRandom(x, y);
                return this.applyPixel(context, areax, x, y);
            }, areax);
        };
    }

    int applyPixel(BigContext<?> context, Area area, int x, int y);
}

