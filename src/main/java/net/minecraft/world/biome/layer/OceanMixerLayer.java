package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.area.Area;
import net.minecraft.world.biome.area.ParentArea;
import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.traits.AreaTransformer2;
import net.minecraft.world.biome.layer.traits.DimensionOffset0Transformer;

public enum OceanMixerLayer implements AreaTransformer2, DimensionOffset0Transformer {
    INSTANCE;

    @Override
    public int applyPixel(Context context, ParentArea parentArea, Area area, Area area2, int i, int j) {
        int k = area.get(i, j);
        int l = area2.get(i, j);
        if (Layers.isOcean(k) && Layers.isOcean(l)) {
            if (k == Layers.DEEP_OCEAN) {
                if (l == Layers.WARM_OCEAN) {
                    return Layers.DEEP_WARM_OCEAN;
                }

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
        } else {
            return k;
        }
    }
}

