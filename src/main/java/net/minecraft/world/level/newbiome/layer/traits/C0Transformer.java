package net.minecraft.world.level.newbiome.layer.traits;

import net.minecraft.world.level.newbiome.area.Area;
import net.minecraft.world.level.newbiome.context.BigContext;
import net.minecraft.world.level.newbiome.context.Context;

/**
 * A transformer which applies to the single pixel of the previous layer.
 */
public interface C0Transformer extends AreaTransformer1, DimensionOffset0Transformer {
    int apply(Context context, int value);

    @Override
    default int applyPixel(BigContext<?> context, Area area, int x, int z) {
        return this.apply(context, area.get(this.getParentX(x), this.getParentY(z)));
    }
}

