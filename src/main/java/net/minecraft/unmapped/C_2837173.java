package net.minecraft.unmapped;

import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.Layers;
import net.minecraft.world.biome.layer.traits.CastleTransformer;

public class C_2837173 {
    public enum C_1839077 implements CastleTransformer {
        f_8852605;

        @Override
        public int apply(Context context, int i, int j, int k, int l, int m) {
            if (m != Layers.LUKEWARM_OCEAN
                || i != Layers.COLD_OCEAN
                    && j != Layers.COLD_OCEAN
                    && l != Layers.COLD_OCEAN
                    && k != Layers.COLD_OCEAN
                    && i != Layers.FROZEN_OCEAN
                    && j != Layers.FROZEN_OCEAN
                    && l != Layers.FROZEN_OCEAN
                    && k != Layers.FROZEN_OCEAN) {
                return m != Layers.COLD_OCEAN
                        || i != Layers.LUKEWARM_OCEAN
                            && j != Layers.LUKEWARM_OCEAN
                            && l != Layers.LUKEWARM_OCEAN
                            && k != Layers.LUKEWARM_OCEAN
                            && i != Layers.WARM_OCEAN
                            && j != Layers.WARM_OCEAN
                            && l != Layers.WARM_OCEAN
                            && k != Layers.WARM_OCEAN
                    ? m
                    : Layers.OCEAN;
            } else {
                return Layers.OCEAN;
            }
        }
    }

    public enum C_5429132 implements CastleTransformer {
        f_0773098;

        @Override
        public int apply(Context context, int i, int j, int k, int l, int m) {
            if (m != Layers.WARM_OCEAN || i != Layers.OCEAN && j != Layers.OCEAN && l != Layers.OCEAN && k != Layers.OCEAN) {
                return m != Layers.FROZEN_OCEAN || i != Layers.OCEAN && j != Layers.OCEAN && l != Layers.OCEAN && k != Layers.OCEAN ? m : Layers.COLD_OCEAN;
            } else {
                return Layers.LUKEWARM_OCEAN;
            }
        }
    }

    public enum C_9515046 implements CastleTransformer {
        f_8304536;

        @Override
        public int apply(Context context, int i, int j, int k, int l, int m) {
            if (m != Layers.WARM_OCEAN || i != Layers.FROZEN_OCEAN && j != Layers.FROZEN_OCEAN && l != Layers.FROZEN_OCEAN && k != Layers.FROZEN_OCEAN) {
                return m != Layers.FROZEN_OCEAN || i != Layers.WARM_OCEAN && j != Layers.WARM_OCEAN && l != Layers.WARM_OCEAN && k != Layers.WARM_OCEAN
                    ? m
                    : Layers.OCEAN;
            } else {
                return Layers.OCEAN;
            }
        }
    }
}

