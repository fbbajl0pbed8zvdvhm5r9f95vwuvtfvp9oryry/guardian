package net.minecraft.world.level.newbiome.layer;

import net.minecraft.world.level.newbiome.context.Context;
import net.minecraft.world.level.newbiome.layer.traits.C1Transformer;

public enum RareBiomeLargeLayer implements C1Transformer {
    INSTANCE;

    @Override
    public int apply(Context context, int value) {
        return context.nextRandom(10) == 0 && value == 21 ? 168 : value;
    }
}

