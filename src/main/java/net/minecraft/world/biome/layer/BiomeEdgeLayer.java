package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.traits.CastleTransformer;

public enum BiomeEdgeLayer implements CastleTransformer {
    INSTANCE;

    private static final int DESERT = Biome.getId(Biomes.DESERT);
    private static final int EXTREME_HILLS = Biome.getId(Biomes.EXTREME_HILLS);
    private static final int EXTREME_HILLS_WITH_TREES = Biome.getId(Biomes.EXTREME_HILLS_WITH_TREES);
    private static final int ICE_FLATS = Biome.getId(Biomes.ICE_FLATS);
    private static final int JUNGLE = Biome.getId(Biomes.JUNGLE);
    private static final int JUNGLE_EDGE = Biome.getId(Biomes.JUNGLE_EDGE);
    private static final int MESA = Biome.getId(Biomes.MESA);
    private static final int MESA_CLEAR_ROCK = Biome.getId(Biomes.MESA_CLEAR_ROCK);
    private static final int MESA_ROCK = Biome.getId(Biomes.MESA_ROCK);
    private static final int PLAINS = Biome.getId(Biomes.PLAINS);
    private static final int REDWOOD_TAIGA = Biome.getId(Biomes.REDWOOD_TAIGA);
    private static final int SMALLER_EXTREME_HILLS = Biome.getId(Biomes.SMALLER_EXTREME_HILLS);
    private static final int SWAMPLAND = Biome.getId(Biomes.SWAMPLAND);
    private static final int TAIGA = Biome.getId(Biomes.TAIGA);
    private static final int TAIGA_COLD = Biome.getId(Biomes.TAIGA_COLD);

    @Override
    public int apply(Context context, int i, int j, int k, int l, int m) {
        int[] is = new int[1];
        if (!this.checkEdge(is, i, j, k, l, m, EXTREME_HILLS, SMALLER_EXTREME_HILLS)
            && !this.checkEdgeStrict(is, i, j, k, l, m, MESA_ROCK, MESA)
            && !this.checkEdgeStrict(is, i, j, k, l, m, MESA_CLEAR_ROCK, MESA)
            && !this.checkEdgeStrict(is, i, j, k, l, m, REDWOOD_TAIGA, TAIGA)) {
            if (m != DESERT || i != ICE_FLATS && j != ICE_FLATS && l != ICE_FLATS && k != ICE_FLATS) {
                if (m == SWAMPLAND) {
                    if (i == DESERT
                        || j == DESERT
                        || l == DESERT
                        || k == DESERT
                        || i == TAIGA_COLD
                        || j == TAIGA_COLD
                        || l == TAIGA_COLD
                        || k == TAIGA_COLD
                        || i == ICE_FLATS
                        || j == ICE_FLATS
                        || l == ICE_FLATS
                        || k == ICE_FLATS) {
                        return PLAINS;
                    }

                    if (i == JUNGLE || k == JUNGLE || j == JUNGLE || l == JUNGLE) {
                        return JUNGLE_EDGE;
                    }
                }

                return m;
            } else {
                return EXTREME_HILLS_WITH_TREES;
            }
        } else {
            return is[0];
        }
    }

    private boolean checkEdge(int[] is, int i, int j, int k, int l, int m, int n, int o) {
        if (!Layers.isSame(m, n)) {
            return false;
        }

        if (this.isValidTemperatureEdge(i, n) && this.isValidTemperatureEdge(j, n) && this.isValidTemperatureEdge(l, n) && this.isValidTemperatureEdge(k, n)) {
            is[0] = m;
        } else {
            is[0] = o;
        }

        return true;
    }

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

    private boolean isValidTemperatureEdge(int i, int j) {
        if (Layers.isSame(i, j)) {
            return true;
        } else {
            Biome biome = Biome.byId(i);
            Biome biome2 = Biome.byId(j);
            if (biome != null && biome2 != null) {
                Biome.TemperatureCategory temperatureCategory = biome.getTemperatureCategory();
                Biome.TemperatureCategory temperatureCategory2 = biome2.getTemperatureCategory();
                return temperatureCategory == temperatureCategory2
                    || temperatureCategory == Biome.TemperatureCategory.MEDIUM
                    || temperatureCategory2 == Biome.TemperatureCategory.MEDIUM;
            } else {
                return false;
            }
        }
    }
}

