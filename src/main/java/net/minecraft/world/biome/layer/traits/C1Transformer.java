package net.minecraft.world.biome.layer.traits;

import net.minecraft.unmapped.C_2598243;
import net.minecraft.world.biome.area.Area;
import net.minecraft.world.biome.context.BigContext;
import net.minecraft.world.biome.context.Context;

public interface C1Transformer extends AreaTransformer1, C_2598243 {
    int run(Context context, int i);

    @Override
    default int applyPixel(BigContext<?> bigContext, Area area, int i, int j) {
        int k = area.get(this.m_7957872(i + 1), this.m_3624568(j + 1));
        return this.run(bigContext, k);
    }
}

