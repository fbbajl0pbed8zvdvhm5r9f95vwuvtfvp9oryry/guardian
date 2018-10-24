package net.minecraft.world.biome.layer;

import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.traits.CastleTransformer;

public enum BiomeEdgeLayer implements CastleTransformer {
    INSTANCE;

    private static final int DESERT = Registry.BIOME.getId(Biomes.DESERT);
    private static final int EXTREME_HILLS = Registry.BIOME.getId(Biomes.EXTREME_HILLS);
    private static final int EXTREME_HILLS_WITH_TREES = Registry.BIOME.getId(Biomes.EXTREME_HILLS_WITH_TREES);
    private static final int ICE_FLATS = Registry.BIOME.getId(Biomes.ICE_FLATS);
    private static final int JUNGLE = Registry.BIOME.getId(Biomes.JUNGLE);
    private static final int f_35718606 = Registry.BIOME.getId(Biomes.BAMBOO_JUNGLE);
    private static final int JUNGLE_EDGE = Registry.BIOME.getId(Biomes.JUNGLE_EDGE);
    private static final int MESA = Registry.BIOME.getId(Biomes.MESA);
    private static final int MESA_CLEAR_ROCK = Registry.BIOME.getId(Biomes.MESA_CLEAR_ROCK);
    private static final int MESA_ROCK = Registry.BIOME.getId(Biomes.MESA_ROCK);
    private static final int PLAINS = Registry.BIOME.getId(Biomes.PLAINS);
    private static final int REDWOOD_TAIGA = Registry.BIOME.getId(Biomes.REDWOOD_TAIGA);
    private static final int SMALLER_EXTREME_HILLS = Registry.BIOME.getId(Biomes.SMALLER_EXTREME_HILLS);
    private static final int SWAMPLAND = Registry.BIOME.getId(Biomes.SWAMPLAND);
    private static final int TAIGA = Registry.BIOME.getId(Biomes.TAIGA);
    private static final int TAIGA_COLD = Registry.BIOME.getId(Biomes.TAIGA_COLD);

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

                    if (i == JUNGLE || k == JUNGLE || j == JUNGLE || l == JUNGLE || i == f_35718606 || k == f_35718606 || j == f_35718606 || l == f_35718606) {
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
            Biome biome = Registry.BIOME.get(i);
            Biome biome2 = Registry.BIOME.get(j);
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

