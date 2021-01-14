package net.minecraft.world.level.newbiome.layer;

import net.minecraft.world.level.newbiome.context.Context;
import net.minecraft.world.level.newbiome.layer.traits.BishopTransformer;

public enum AddIslandLayer implements BishopTransformer {
    INSTANCE;

    @Override
    public int apply(Context context, int x, int southEast, int i, int j, int k) {
        if (!Layers.isShallowOcean(k) || Layers.isShallowOcean(j) && Layers.isShallowOcean(i) && Layers.isShallowOcean(x) && Layers.isShallowOcean(southEast)) {
            if (!Layers.isShallowOcean(k)
                && (Layers.isShallowOcean(j) || Layers.isShallowOcean(x) || Layers.isShallowOcean(i) || Layers.isShallowOcean(southEast))
                && context.nextRandom(5) == 0) {
                if (Layers.isShallowOcean(j)) {
                    return k == 4 ? 4 : j;
                }

                if (Layers.isShallowOcean(x)) {
                    return k == 4 ? 4 : x;
                }

                if (Layers.isShallowOcean(i)) {
                    return k == 4 ? 4 : i;
                }

                if (Layers.isShallowOcean(southEast)) {
                    return k == 4 ? 4 : southEast;
                }
            }

            return k;
        } else {
            int l = 1;
            int m = 1;
            if (!Layers.isShallowOcean(j) && context.nextRandom(l++) == 0) {
                m = j;
            }

            if (!Layers.isShallowOcean(i) && context.nextRandom(l++) == 0) {
                m = i;
            }

            if (!Layers.isShallowOcean(x) && context.nextRandom(l++) == 0) {
                m = x;
            }

            if (!Layers.isShallowOcean(southEast) && context.nextRandom(l++) == 0) {
                m = southEast;
            }

            if (context.nextRandom(3) == 0) {
                return m;
            } else {
                return m == 4 ? 4 : k;
            }
        }
    }
}

