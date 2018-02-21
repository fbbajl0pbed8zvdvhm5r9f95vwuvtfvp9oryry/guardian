package net.minecraft.unmapped;

import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.Layers;
import net.minecraft.world.biome.layer.traits.CastleTransformer;

public enum C_5114521 implements CastleTransformer {
    f_8304536;

    @Override
    public int apply(Context context, int i, int j, int k, int l, int m) {
        if (m != Layers.WARM_OCEAN || i != Layers.FROZEN_OCEAN && j != Layers.FROZEN_OCEAN && l != Layers.FROZEN_OCEAN && k != Layers.FROZEN_OCEAN) {
            return m != Layers.FROZEN_OCEAN || i != Layers.WARM_OCEAN && j != Layers.WARM_OCEAN && l != Layers.WARM_OCEAN && k != Layers.WARM_OCEAN
                ? m
                : Layers.OCEAN;
        } else {
            return Layers.OCEAN;
        }
    }
}

