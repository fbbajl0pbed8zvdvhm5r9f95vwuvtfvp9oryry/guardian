package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.traits.CastleTransformer;

public enum RiverLayer implements CastleTransformer {
    INSTANCE;

    public static final int RIVER = Biome.getId(Biomes.RIVER);

    @Override
    public int apply(Context context, int i, int j, int k, int l, int m) {
        int n = makeCurves(m);
        return n == makeCurves(l) && n == makeCurves(i) && n == makeCurves(j) && n == makeCurves(k) ? -1 : RIVER;
    }

    private static int makeCurves(int i) {
        return i >= 2 ? 2 + (i & 1) : i;
    }
}

