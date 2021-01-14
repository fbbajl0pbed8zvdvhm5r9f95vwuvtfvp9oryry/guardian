package net.minecraft.world.level.newbiome.layer;

import net.minecraft.world.level.newbiome.context.Context;
import net.minecraft.world.level.newbiome.layer.traits.C0Transformer;

public enum RiverInitLayer implements C0Transformer {
    INSTANCE;

    @Override
    public int apply(Context context, int value) {
        return Layers.isShallowOcean(value) ? value : context.nextRandom(299999) + 2;
    }
}

