package net.minecraft.world.biome.layer.traits;

import net.minecraft.unmapped.C_09867131;
import net.minecraft.world.biome.area.Area;
import net.minecraft.world.biome.context.BigContext;
import net.minecraft.world.biome.context.Context;

public interface C1Transformer extends AreaTransformer1, C_09867131 {
    int run(Context context, int i);

    @Override
    default int applyPixel(BigContext<?> bigContext, Area area, int i, int j) {
        int k = area.get(this.m_60218338(i + 1), this.m_83533959(j + 1));
        return this.run(bigContext, k);
    }
}

