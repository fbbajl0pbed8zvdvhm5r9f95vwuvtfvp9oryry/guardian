package net.minecraft.world.biome.layer.traits;

import net.minecraft.unmapped.C_2598243;
import net.minecraft.world.biome.area.Area;
import net.minecraft.world.biome.context.BigContext;
import net.minecraft.world.biome.context.Context;

public interface BishopTransformer extends AreaTransformer1, C_2598243 {
    int apply(Context context, int i, int j, int k, int l, int m);

    @Override
    default int applyPixel(BigContext<?> bigContext, Area area, int i, int j) {
        return this.apply(
            bigContext,
            area.get(this.m_7957872(i + 0), this.m_3624568(j + 2)),
            area.get(this.m_7957872(i + 2), this.m_3624568(j + 2)),
            area.get(this.m_7957872(i + 2), this.m_3624568(j + 0)),
            area.get(this.m_7957872(i + 0), this.m_3624568(j + 0)),
            area.get(this.m_7957872(i + 1), this.m_3624568(j + 1))
        );
    }
}

