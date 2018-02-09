package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.traits.CastleTransformer;

public enum ShoreLayer implements CastleTransformer {
    INSTANCE;

    private static final int BEACHES = Biome.getId(Biomes.BEACHES);
    private static final int COLD_BEACH = Biome.getId(Biomes.COLD_BEACH);
    private static final int DEEP_OCEAN = Biome.getId(Biomes.DEEP_OCEAN);
    private static final int DESERT = Biome.getId(Biomes.DESERT);
    private static final int EXTREME_HILLS = Biome.getId(Biomes.EXTREME_HILLS);
    private static final int EXTREME_HILLS_WITH_TREES = Biome.getId(Biomes.EXTREME_HILLS_WITH_TREES);
    private static final int FOREST = Biome.getId(Biomes.FOREST);
    private static final int JUNGLE = Biome.getId(Biomes.JUNGLE);
    private static final int JUNGLE_EDGE = Biome.getId(Biomes.JUNGLE_EDGE);
    private static final int JUNGLE_HILLS = Biome.getId(Biomes.JUNGLE_HILLS);
    private static final int MESA = Biome.getId(Biomes.MESA);
    private static final int MESA_ROCK = Biome.getId(Biomes.MESA_ROCK);
    private static final int MESA_CLEAR_ROCK = Biome.getId(Biomes.MESA_CLEAR_ROCK);
    private static final int MUTATED_MESA = Biome.getId(Biomes.MUTATED_MESA);
    private static final int MUTATED_MESA_ROCK = Biome.getId(Biomes.MUTATED_MESA_ROCK);
    private static final int MUTATED_MESA_CLEAR_ROCK = Biome.getId(Biomes.MUTATED_MESA_CLEAR_ROCK);
    private static final int MUSHROOM_ISLAND = Biome.getId(Biomes.MUSHROOM_ISLAND);
    private static final int MUSHROOM_ISLAND_SHORE = Biome.getId(Biomes.MUSHROOM_ISLAND_SHORE);
    private static final int OCEAN = Biome.getId(Biomes.OCEAN);
    private static final int RIVER = Biome.getId(Biomes.RIVER);
    private static final int SMALLER_EXTREME_HILLS = Biome.getId(Biomes.SMALLER_EXTREME_HILLS);
    private static final int STONE_BEACH = Biome.getId(Biomes.STONE_BEACH);
    private static final int SWAMPLAND = Biome.getId(Biomes.SWAMPLAND);
    private static final int TAIGA = Biome.getId(Biomes.TAIGA);

    @Override
    public int apply(Context context, int i, int j, int k, int l, int m) {
        Biome biome = Biome.byId(m);
        if (m == MUSHROOM_ISLAND) {
            if (i == OCEAN || j == OCEAN || k == OCEAN || l == OCEAN) {
                return MUSHROOM_ISLAND_SHORE;
            }
        } else if (biome != null && biome.getBiomeCategory() == Biome.BiomeCategory.JUNGLE) {
            if (!isJungleEdge(i) || !isJungleEdge(j) || !isJungleEdge(k) || !isJungleEdge(l)) {
                return JUNGLE_EDGE;
            }

            if (Layers.isOcean(i) || Layers.isOcean(j) || Layers.isOcean(k) || Layers.isOcean(l)) {
                return BEACHES;
            }
        } else if (m != EXTREME_HILLS && m != EXTREME_HILLS_WITH_TREES && m != SMALLER_EXTREME_HILLS) {
            if (biome != null && biome.getPrecipitation() == Biome.Precipitation.SNOW) {
                if (!Layers.isOcean(m) && (Layers.isOcean(i) || Layers.isOcean(j) || Layers.isOcean(k) || Layers.isOcean(l))) {
                    return COLD_BEACH;
                }
            } else if (m != MESA && m != MESA_ROCK) {
                if (m != OCEAN
                    && m != DEEP_OCEAN
                    && m != RIVER
                    && m != SWAMPLAND
                    && (Layers.isOcean(i) || Layers.isOcean(j) || Layers.isOcean(k) || Layers.isOcean(l))) {
                    return BEACHES;
                }
            } else if (!Layers.isOcean(i)
                && !Layers.isOcean(j)
                && !Layers.isOcean(k)
                && !Layers.isOcean(l)
                && (!this.isDesert(i) || !this.isDesert(j) || !this.isDesert(k) || !this.isDesert(l))) {
                return DESERT;
            }
        } else if (!Layers.isOcean(m) && (Layers.isOcean(i) || Layers.isOcean(j) || Layers.isOcean(k) || Layers.isOcean(l))) {
            return STONE_BEACH;
        }

        return m;
    }

    private static boolean isJungleEdge(int i) {
        return Biome.byId(i) != null && Biome.byId(i).getBiomeCategory() == Biome.BiomeCategory.JUNGLE
            ? true
            : i == JUNGLE_EDGE || i == JUNGLE || i == JUNGLE_HILLS || i == FOREST || i == TAIGA || Layers.isOcean(i);
    }

    private boolean isDesert(int i) {
        return i == MESA || i == MESA_ROCK || i == MESA_CLEAR_ROCK || i == MUTATED_MESA || i == MUTATED_MESA_ROCK || i == MUTATED_MESA_CLEAR_ROCK;
    }
}

