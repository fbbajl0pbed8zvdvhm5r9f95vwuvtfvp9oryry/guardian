package net.minecraft.world.level.newbiome.layer;

import net.minecraft.world.level.newbiome.context.Context;
import net.minecraft.world.level.newbiome.layer.traits.BishopTransformer;

public enum AddMushroomIslandLayer implements BishopTransformer {
    INSTANCE;

    @Override
    public int apply(Context context, int x, int southEast, int northEast, int northWest, int center) {
        return Layers.isShallowOcean(center)
                && Layers.isShallowOcean(northWest)
                && Layers.isShallowOcean(x)
                && Layers.isShallowOcean(northEast)
                && Layers.isShallowOcean(southEast)
                && context.nextRandom(100) == 0
            ? 14
            : center;
    }
}

