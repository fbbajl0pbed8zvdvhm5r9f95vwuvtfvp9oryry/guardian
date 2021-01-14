package net.minecraft.world.level.newbiome.layer;

import net.minecraft.world.level.newbiome.context.Context;
import net.minecraft.world.level.newbiome.layer.traits.CastleTransformer;

public enum RemoveTooMuchOceanLayer implements CastleTransformer {
    INSTANCE;

    @Override
    public int apply(Context context, int north, int west, int south, int east, int center) {
        return Layers.isShallowOcean(center)
                && Layers.isShallowOcean(north)
                && Layers.isShallowOcean(west)
                && Layers.isShallowOcean(east)
                && Layers.isShallowOcean(south)
                && context.nextRandom(2) == 0
            ? 1
            : center;
    }
}

