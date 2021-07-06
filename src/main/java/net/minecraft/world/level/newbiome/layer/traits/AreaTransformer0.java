package net.minecraft.world.level.newbiome.layer.traits;

import net.minecraft.world.level.newbiome.area.Area;
import net.minecraft.world.level.newbiome.area.AreaFactory;
import net.minecraft.world.level.newbiome.context.BigContext;
import net.minecraft.world.level.newbiome.context.Context;

/**
 * A transformer which initializes an area just from coordinate values.
 */
public interface AreaTransformer0 {
    default <R extends Area> AreaFactory<R> run(BigContext<R> context) {
        return () -> context.createResult((x, y) -> {
            context.initRandom(x, y);
            return this.applyPixel(context, x, y);
        });
    }

    int applyPixel(Context context, int x, int y);
}

