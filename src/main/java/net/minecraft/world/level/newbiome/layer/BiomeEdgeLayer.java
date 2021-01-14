package net.minecraft.world.level.newbiome.layer;

import net.minecraft.world.level.newbiome.context.Context;
import net.minecraft.world.level.newbiome.layer.traits.CastleTransformer;

public enum BiomeEdgeLayer implements CastleTransformer {
    INSTANCE;

    @Override
    public int apply(Context context, int north, int west, int south, int east, int center) {
        int[] is = new int[1];
        if (!this.checkEdge(is, center)
            && !this.checkEdgeStrict(is, north, west, south, east, center, 38, 37)
            && !this.checkEdgeStrict(is, north, west, south, east, center, 39, 37)
            && !this.checkEdgeStrict(is, north, west, south, east, center, 32, 5)) {
            if (center != 2 || north != 12 && west != 12 && east != 12 && south != 12) {
                if (center == 6) {
                    if (north == 2
                        || west == 2
                        || east == 2
                        || south == 2
                        || north == 30
                        || west == 30
                        || east == 30
                        || south == 30
                        || north == 12
                        || west == 12
                        || east == 12
                        || south == 12) {
                        return 1;
                    }

                    if (north == 21 || south == 21 || west == 21 || east == 21 || north == 168 || south == 168 || west == 168 || east == 168) {
                        return 23;
                    }
                }

                return center;
            } else {
                return 34;
            }
        } else {
            return is[0];
        }
    }

    private boolean checkEdge(int[] is, int i) {
        if (!Layers.isSame(i, 3)) {
            return false;
        }

        is[0] = i;
        return true;
    }

    /**
     * Creates a border around a biome.
     */
    private boolean checkEdgeStrict(int[] is, int i, int j, int k, int l, int m, int n, int o) {
        if (m != n) {
            return false;
        }

        if (Layers.isSame(i, n) && Layers.isSame(j, n) && Layers.isSame(l, n) && Layers.isSame(k, n)) {
            is[0] = m;
        } else {
            is[0] = o;
        }

        return true;
    }
}

