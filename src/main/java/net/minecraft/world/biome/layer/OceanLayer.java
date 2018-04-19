package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.area.ParentArea;
import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.traits.AreaTransformer0;
import net.minecraft.world.gen.noise.ImprovedNoise;

public enum OceanLayer implements AreaTransformer0 {
    INSTANCE;

    @Override
    public int applyPixel(Context context, ParentArea parentArea, int i, int j) {
        ImprovedNoise improvedNoise = context.getBiomeNoise();
        double d = improvedNoise.noise((i + parentArea.getX()) / 8.0, (j + parentArea.getZ()) / 8.0);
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

