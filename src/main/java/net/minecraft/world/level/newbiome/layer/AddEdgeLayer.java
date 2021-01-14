package net.minecraft.world.level.newbiome.layer;

import net.minecraft.world.level.newbiome.context.Context;
import net.minecraft.world.level.newbiome.layer.traits.C0Transformer;
import net.minecraft.world.level.newbiome.layer.traits.CastleTransformer;

public class AddEdgeLayer {
    public enum CoolWarm implements CastleTransformer {
        INSTANCE;

        @Override
        public int apply(Context context, int north, int west, int south, int east, int center) {
            return center != 1 || north != 3 && west != 3 && east != 3 && south != 3 && north != 4 && west != 4 && east != 4 && south != 4 ? center : 2;
        }
    }

    public enum HeatIce implements CastleTransformer {
        INSTANCE;

        @Override
        public int apply(Context context, int north, int west, int south, int east, int center) {
            return center != 4 || north != 1 && west != 1 && east != 1 && south != 1 && north != 2 && west != 2 && east != 2 && south != 2 ? center : 3;
        }
    }

    public enum IntroduceSpecial implements C0Transformer {
        INSTANCE;

        @Override
        public int apply(Context context, int value) {
            if (!Layers.isShallowOcean(value) && context.nextRandom(13) == 0) {
                value |= 1 + context.nextRandom(15) << 8 & 3840;
            }

            return value;
        }
    }
}

