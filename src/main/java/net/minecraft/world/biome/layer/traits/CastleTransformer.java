package net.minecraft.world.biome.layer.traits;

import net.minecraft.world.biome.area.Area;
import net.minecraft.world.biome.area.ParentArea;
import net.minecraft.world.biome.context.BigContext;
import net.minecraft.world.biome.context.Context;

public interface CastleTransformer extends AreaTransformer1, DimensionOffset1Transformer {
    int apply(Context context, int i, int j, int k, int l, int m);

    @Override
    default int applyPixel(BigContext<?> bigContext, ParentArea parentArea, Area area, int i, int j) {
        return this.apply(bigContext, area.get(i + 1, j + 0), area.get(i + 2, j + 1), area.get(i + 1, j + 2), area.get(i + 0, j + 1), area.get(i + 1, j + 1));
    }
}

