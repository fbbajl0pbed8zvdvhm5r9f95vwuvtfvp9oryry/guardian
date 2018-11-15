package net.minecraft.world.biome.layer;

import net.minecraft.unmapped.C_44925771;
import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.traits.AreaTransformer0;

public enum OceanLayer implements AreaTransformer0 {
    INSTANCE;

    @Override
    public int applyPixel(Context context, int i, int j) {
        C_44925771 c_44925771 = context.getBiomeNoise();
        double d = c_44925771.m_68123058(i / 8.0, j / 8.0, 0.0, 0.0, 0.0);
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

