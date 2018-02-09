package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.traits.CastleTransformer;

public enum SmoothLayer implements CastleTransformer {
    INSTANCE;

    @Override
    public int apply(Context context, int i, int j, int k, int l, int m) {
        boolean bl = j == l;
        boolean bl2 = i == k;
        if (bl == bl2) {
            if (bl) {
                return context.nextInt(2) == 0 ? l : i;
            } else {
                return m;
            }
        } else {
            return bl ? l : i;
        }
    }
}

