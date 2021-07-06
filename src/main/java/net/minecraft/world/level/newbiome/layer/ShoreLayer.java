package net.minecraft.world.level.newbiome.layer;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.minecraft.world.level.newbiome.context.Context;
import net.minecraft.world.level.newbiome.layer.traits.CastleTransformer;

public enum ShoreLayer implements CastleTransformer {
    INSTANCE;

    private static final IntSet SNOWY = new IntOpenHashSet(new int[]{26, 11, 12, 13, 140, 30, 31, 158, 10});
    private static final IntSet JUNGLES = new IntOpenHashSet(new int[]{168, 169, 21, 22, 23, 149, 151});

    @Override
    public int apply(Context context, int north, int west, int south, int east, int center) {
        if (center == 14) {
            if (Layers.isShallowOcean(north) || Layers.isShallowOcean(west) || Layers.isShallowOcean(south) || Layers.isShallowOcean(east)) {
                return 15;
            }
        } else if (JUNGLES.contains(center)) {
            if (!isJungleCompatible(north) || !isJungleCompatible(west) || !isJungleCompatible(south) || !isJungleCompatible(east)) {
                return 23;
            }

            if (Layers.isOcean(north) || Layers.isOcean(west) || Layers.isOcean(south) || Layers.isOcean(east)) {
                return 16;
            }
        } else if (center != 3 && center != 34 && center != 20) {
            if (SNOWY.contains(center)) {
                if (!Layers.isOcean(center) && (Layers.isOcean(north) || Layers.isOcean(west) || Layers.isOcean(south) || Layers.isOcean(east))) {
                    return 26;
                }
            } else if (center != 37 && center != 38) {
                if (!Layers.isOcean(center)
                    && center != 7
                    && center != 6
                    && (Layers.isOcean(north) || Layers.isOcean(west) || Layers.isOcean(south) || Layers.isOcean(east))) {
                    return 16;
                }
            } else if (!Layers.isOcean(north)
                && !Layers.isOcean(west)
                && !Layers.isOcean(south)
                && !Layers.isOcean(east)
                && (!this.isMesa(north) || !this.isMesa(west) || !this.isMesa(south) || !this.isMesa(east))) {
                return 2;
            }
        } else if (!Layers.isOcean(center) && (Layers.isOcean(north) || Layers.isOcean(west) || Layers.isOcean(south) || Layers.isOcean(east))) {
            return 25;
        }

        return center;
    }

    private static boolean isJungleCompatible(int value) {
        return JUNGLES.contains(value) || value == 4 || value == 5 || Layers.isOcean(value);
    }

    private boolean isMesa(int value) {
        return value == 37 || value == 38 || value == 39 || value == 165 || value == 166 || value == 167;
    }
}

