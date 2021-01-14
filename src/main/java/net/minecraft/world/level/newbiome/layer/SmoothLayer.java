package net.minecraft.world.level.newbiome.layer;

import net.minecraft.world.level.newbiome.context.Context;
import net.minecraft.world.level.newbiome.layer.traits.CastleTransformer;

public enum SmoothLayer implements CastleTransformer {
    INSTANCE;

    @Override
    public int apply(Context context, int north, int west, int south, int east, int center) {
        boolean bl = west == east;
        boolean bl2 = north == south;
        if (bl == bl2) {
            if (bl) {
                return context.nextRandom(2) == 0 ? east : north;
            } else {
                return center;
            }
        } else {
            return bl ? east : north;
        }
    }
}

