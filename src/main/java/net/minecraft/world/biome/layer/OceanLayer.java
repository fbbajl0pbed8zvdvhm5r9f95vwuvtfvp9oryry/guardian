package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.traits.C1Transformer;

public enum OceanLayer implements C1Transformer {
    INSTANCE;

    @Override
    public int run(Context context, int i) {
        int j = context.nextInt(100);
        float f = j / 100.0F;
        if (f < 0.05F) {
            return Layers.WARM_OCEAN;
        } else if (f < 0.4F) {
            return Layers.LUKEWARM_OCEAN;
        } else if (f < 0.675F) {
            return Layers.OCEAN;
        } else if (f < 0.95F) {
            return Layers.COLD_OCEAN;
        } else {
            return f < 1.0F ? Layers.FROZEN_OCEAN : Layers.OCEAN;
        }
    }
}

