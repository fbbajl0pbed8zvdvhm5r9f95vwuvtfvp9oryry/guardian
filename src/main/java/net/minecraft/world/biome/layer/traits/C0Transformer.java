package net.minecraft.world.biome.layer.traits;

import net.minecraft.unmapped.C_4535365;
import net.minecraft.world.biome.area.Area;
import net.minecraft.world.biome.context.BigContext;
import net.minecraft.world.biome.context.Context;

public interface C0Transformer extends AreaTransformer1, C_4535365 {
    int run(Context context, int i);

    @Override
    default int applyPixel(BigContext<?> bigContext, Area area, int i, int j) {
        return this.run(bigContext, area.get(this.m_7957872(i), this.m_3624568(j)));
    }
}

