package net.minecraft.world.level.newbiome.layer;

import net.minecraft.world.level.newbiome.context.Context;
import net.minecraft.world.level.newbiome.layer.traits.BishopTransformer;

public enum AddIslandLayer implements BishopTransformer {
    INSTANCE;

    @Override
    public int apply(Context context, int x, int southEast, int northEast, int northWest, int center) {
        if (!Layers.isShallowOcean(center)
            || Layers.isShallowOcean(northWest) && Layers.isShallowOcean(northEast) && Layers.isShallowOcean(x) && Layers.isShallowOcean(southEast)) {
            if (!Layers.isShallowOcean(center)
                && (Layers.isShallowOcean(northWest) || Layers.isShallowOcean(x) || Layers.isShallowOcean(northEast) || Layers.isShallowOcean(southEast))
                && context.nextRandom(5) == 0) {
                if (Layers.isShallowOcean(northWest)) {
                    return center == 4 ? 4 : northWest;
                }

                if (Layers.isShallowOcean(x)) {
                    return center == 4 ? 4 : x;
                }

                if (Layers.isShallowOcean(northEast)) {
                    return center == 4 ? 4 : northEast;
                }

                if (Layers.isShallowOcean(southEast)) {
                    return center == 4 ? 4 : southEast;
                }
            }

            return center;
        } else {
            int i = 1;
            int j = 1;
            if (!Layers.isShallowOcean(northWest) && context.nextRandom(i++) == 0) {
                j = northWest;
            }

            if (!Layers.isShallowOcean(northEast) && context.nextRandom(i++) == 0) {
                j = northEast;
            }

            if (!Layers.isShallowOcean(x) && context.nextRandom(i++) == 0) {
                j = x;
            }

            if (!Layers.isShallowOcean(southEast) && context.nextRandom(i++) == 0) {
                j = southEast;
            }

            if (context.nextRandom(3) == 0) {
                return j;
            } else {
                return j == 4 ? 4 : center;
            }
        }
    }
}

