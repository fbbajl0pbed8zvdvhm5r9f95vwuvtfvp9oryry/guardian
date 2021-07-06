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

    private boolean checkEdge(int[] value, int edge) {
        if (!Layers.isSame(edge, 3)) {
            return false;
        }

        value[0] = edge;
        return true;
    }

    /**
     * Creates a border around a biome.
     */
    private boolean checkEdgeStrict(int[] value, int north, int east, int south, int west, int center, int check, int edge) {
        if (center != check) {
            return false;
        }

        if (Layers.isSame(north, check) && Layers.isSame(east, check) && Layers.isSame(west, check) && Layers.isSame(south, check)) {
            value[0] = center;
        } else {
            value[0] = edge;
        }

        return true;
    }
}

