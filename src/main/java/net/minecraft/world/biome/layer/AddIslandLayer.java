package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.traits.BishopTransformer;

public enum AddIslandLayer implements BishopTransformer {
    INSTANCE;

    @Override
    public int apply(Context context, int i, int j, int k, int l, int m) {
        if (!Layers.isShallowOcean(m) || Layers.isShallowOcean(l) && Layers.isShallowOcean(k) && Layers.isShallowOcean(i) && Layers.isShallowOcean(j)) {
            if (!Layers.isShallowOcean(m)
                && (Layers.isShallowOcean(l) || Layers.isShallowOcean(i) || Layers.isShallowOcean(k) || Layers.isShallowOcean(j))
                && context.nextInt(5) == 0) {
                if (Layers.isShallowOcean(l)) {
                    return m == 4 ? 4 : l;
                }

                if (Layers.isShallowOcean(i)) {
                    return m == 4 ? 4 : i;
                }

                if (Layers.isShallowOcean(k)) {
                    return m == 4 ? 4 : k;
                }

                if (Layers.isShallowOcean(j)) {
                    return m == 4 ? 4 : j;
                }
            }

            return m;
        } else {
            int n = 1;
            int o = 1;
            if (!Layers.isShallowOcean(l) && context.nextInt(n++) == 0) {
                o = l;
            }

            if (!Layers.isShallowOcean(k) && context.nextInt(n++) == 0) {
                o = k;
            }

            if (!Layers.isShallowOcean(i) && context.nextInt(n++) == 0) {
                o = i;
            }

            if (!Layers.isShallowOcean(j) && context.nextInt(n++) == 0) {
                o = j;
            }

            if (context.nextInt(3) == 0) {
                return o;
            } else {
                return o == 4 ? 4 : m;
            }
        }
    }
}

