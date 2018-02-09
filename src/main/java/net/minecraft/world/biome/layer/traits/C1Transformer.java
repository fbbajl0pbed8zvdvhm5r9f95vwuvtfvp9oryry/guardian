package net.minecraft.world.biome.layer.traits;

import net.minecraft.world.biome.area.Area;
import net.minecraft.world.biome.area.ParentArea;
import net.minecraft.world.biome.context.BigContext;
import net.minecraft.world.biome.context.Context;

public interface C1Transformer extends AreaTransformer1, DimensionOffset1Transformer {
    int run(Context context, int i);

    @Override
    default int applyPixel(BigContext<?> bigContext, ParentArea parentArea, Area area, int i, int j) {
        int k = area.get(i + 1, j + 1);
        return this.run(bigContext, k);
    }
}

