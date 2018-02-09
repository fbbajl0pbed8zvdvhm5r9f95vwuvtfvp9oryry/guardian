package net.minecraft.world.biome.layer.traits;

import net.minecraft.world.biome.area.Area;
import net.minecraft.world.biome.area.ParentArea;
import net.minecraft.world.biome.context.BigContext;
import net.minecraft.world.biome.context.Context;

public interface C0Transformer extends AreaTransformer1, DimensionOffset0Transformer {
    int run(Context context, int i);

    @Override
    default int applyPixel(BigContext<?> bigContext, ParentArea parentArea, Area area, int i, int j) {
        return this.run(bigContext, area.get(i, j));
    }
}

