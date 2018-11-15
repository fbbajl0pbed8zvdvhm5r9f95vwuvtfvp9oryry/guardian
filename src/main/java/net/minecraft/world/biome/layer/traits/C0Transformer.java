package net.minecraft.world.biome.layer.traits;

import net.minecraft.unmapped.C_19070582;
import net.minecraft.world.biome.area.Area;
import net.minecraft.world.biome.context.BigContext;
import net.minecraft.world.biome.context.Context;

public interface C0Transformer extends AreaTransformer1, C_19070582 {
    int run(Context context, int i);

    @Override
    default int applyPixel(BigContext<?> bigContext, Area area, int i, int j) {
        return this.run(bigContext, area.get(this.m_60218338(i), this.m_83533959(j)));
    }
}

