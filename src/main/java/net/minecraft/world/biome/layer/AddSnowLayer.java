package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.traits.C1Transformer;

public enum AddSnowLayer implements C1Transformer {
    INSTANCE;

    @Override
    public int run(Context context, int i) {
        if (Layers.isShallowOcean(i)) {
            return i;
        } else {
            int j = context.nextInt(6);
            if (j == 0) {
                return 4;
            } else {
                return j == 1 ? 3 : 1;
            }
        }
    }
}

