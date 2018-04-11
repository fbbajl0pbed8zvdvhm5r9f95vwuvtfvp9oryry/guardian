package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.traits.C1Transformer;

public enum OceanLayer implements C1Transformer {
    INSTANCE;

    @Override
    public int run(Context context, int i) {
        int j = context.nextInt(100);
        float f = j / 100.0F;
        if (f < 0.15F) {
            return Layers.WARM_OCEAN;
        } else {
            return f >= 0.9F ? Layers.FROZEN_OCEAN : Layers.OCEAN;
        }
    }
}

