package net.minecraft.world.biome.layer;

import net.minecraft.unmapped.C_5077341;
import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.traits.AreaTransformer0;

public enum OceanLayer implements AreaTransformer0 {
    INSTANCE;

    @Override
    public int applyPixel(Context context, int i, int j) {
        C_5077341 c_5077341 = context.getBiomeNoise();
        double d = c_5077341.m_1370863(i / 8.0, j / 8.0, 0.0, 0.0, 0.0);
        if (d > 0.4) {
            return Layers.WARM_OCEAN;
        } else if (d > 0.2) {
            return Layers.LUKEWARM_OCEAN;
        } else if (d < -0.4) {
            return Layers.FROZEN_OCEAN;
        } else {
            return d < -0.2 ? Layers.COLD_OCEAN : Layers.OCEAN;
        }
    }
}

