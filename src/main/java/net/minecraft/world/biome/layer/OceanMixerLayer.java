package net.minecraft.world.biome.layer;

import net.minecraft.unmapped.C_4535365;
import net.minecraft.world.biome.area.Area;
import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.traits.AreaTransformer2;

public enum OceanMixerLayer implements AreaTransformer2, C_4535365 {
    INSTANCE;

    @Override
    public int applyPixel(Context context, Area area, Area area2, int i, int j) {
        int k = area.get(this.m_7957872(i), this.m_3624568(j));
        int l = area2.get(this.m_7957872(i), this.m_3624568(j));
        if (!Layers.isOcean(k)) {
            return k;
        }

        int m = 8;
        int n = 4;

        for (int o = -8; o <= 8; o += 4) {
            for (int p = -8; p <= 8; p += 4) {
                int q = area.get(this.m_7957872(i + o), this.m_3624568(j + p));
                if (!Layers.isOcean(q)) {
                    if (l == Layers.WARM_OCEAN) {
                        return Layers.LUKEWARM_OCEAN;
                    }

                    if (l == Layers.FROZEN_OCEAN) {
                        return Layers.COLD_OCEAN;
                    }
                }
            }
        }

        if (k == Layers.DEEP_OCEAN) {
            if (l == Layers.LUKEWARM_OCEAN) {
                return Layers.DEEP_LUKEWARM_OCEAN;
            }

            if (l == Layers.OCEAN) {
                return Layers.DEEP_OCEAN;
            }

            if (l == Layers.COLD_OCEAN) {
                return Layers.DEEP_COLD_OCEAN;
            }

            if (l == Layers.FROZEN_OCEAN) {
                return Layers.DEEP_FROZEN_OCEAN;
            }
        }

        return l;
    }
}

