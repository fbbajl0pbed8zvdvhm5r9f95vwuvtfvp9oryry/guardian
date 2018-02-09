package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.traits.CastleTransformer;

public enum RemoveTooMuchOceanLayer implements CastleTransformer {
    INSTANCE;

    @Override
    public int apply(Context context, int i, int j, int k, int l, int m) {
        return m == 0 && i == 0 && j == 0 && l == 0 && k == 0 && context.nextInt(2) == 0 ? 1 : m;
    }
}

