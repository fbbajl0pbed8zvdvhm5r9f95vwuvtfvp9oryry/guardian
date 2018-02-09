package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.traits.C0Transformer;

public enum RiverInitLayer implements C0Transformer {
    INSTANCE;

    @Override
    public int run(Context context, int i) {
        return i > 0 ? context.nextInt(299999) + 2 : 0;
    }
}

