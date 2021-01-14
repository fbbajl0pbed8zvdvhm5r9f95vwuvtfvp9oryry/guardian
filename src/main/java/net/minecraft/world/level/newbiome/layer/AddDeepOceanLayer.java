package net.minecraft.world.level.newbiome.layer;

import net.minecraft.world.level.newbiome.context.Context;
import net.minecraft.world.level.newbiome.layer.traits.CastleTransformer;

public enum AddDeepOceanLayer implements CastleTransformer {
    INSTANCE;

    @Override
    public int apply(Context context, int north, int west, int south, int east, int center) {
        if (Layers.isShallowOcean(center)) {
            int i = 0;
            if (Layers.isShallowOcean(north)) {
                i++;
            }

            if (Layers.isShallowOcean(west)) {
                i++;
            }

            if (Layers.isShallowOcean(east)) {
                i++;
            }

            if (Layers.isShallowOcean(south)) {
                i++;
            }

            if (i > 3) {
                if (center == 44) {
                    return 47;
                }

                if (center == 45) {
                    return 48;
                }

                if (center == 0) {
                    return 24;
                }

                if (center == 46) {
                    return 49;
                }

                if (center == 10) {
                    return 50;
                }

                return 24;
            }
        }

        return center;
    }
}

