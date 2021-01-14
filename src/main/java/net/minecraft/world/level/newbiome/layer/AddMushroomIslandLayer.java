package net.minecraft.world.level.newbiome.layer;

import net.minecraft.world.level.newbiome.context.Context;
import net.minecraft.world.level.newbiome.layer.traits.BishopTransformer;

public enum AddMushroomIslandLayer implements BishopTransformer {
    INSTANCE;

    @Override
    public int apply(Context context, int x, int southEast, int i, int j, int k) {
        return Layers.isShallowOcean(k)
                && Layers.isShallowOcean(j)
                && Layers.isShallowOcean(x)
                && Layers.isShallowOcean(i)
                && Layers.isShallowOcean(southEast)
                && context.nextRandom(100) == 0
            ? 14
            : k;
    }
}

