package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.traits.CastleTransformer;

public enum AddDeepOceanLayer implements CastleTransformer {
    INSTANCE;

    private static final int DEEP_OCEAN = Biome.getId(Biomes.DEEP_OCEAN);

    @Override
    public int apply(Context context, int i, int j, int k, int l, int m) {
        if (m == 0) {
            int n = 0;
            if (i == 0) {
                n++;
            }

            if (j == 0) {
                n++;
            }

            if (l == 0) {
                n++;
            }

            if (k == 0) {
                n++;
            }

            if (n > 3) {
                return DEEP_OCEAN;
            }
        }

        return m;
    }
}

