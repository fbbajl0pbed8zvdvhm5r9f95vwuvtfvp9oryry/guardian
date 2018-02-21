package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.traits.CastleTransformer;

public enum RemoveTooMuchOceanLayer implements CastleTransformer {
    INSTANCE;

    @Override
    public int apply(Context context, int i, int j, int k, int l, int m) {
        return Layers.isShallowOcean(m)
                && Layers.isShallowOcean(i)
                && Layers.isShallowOcean(j)
                && Layers.isShallowOcean(l)
                && Layers.isShallowOcean(k)
                && context.nextInt(2) == 0
            ? 1
            : m;
    }
}

