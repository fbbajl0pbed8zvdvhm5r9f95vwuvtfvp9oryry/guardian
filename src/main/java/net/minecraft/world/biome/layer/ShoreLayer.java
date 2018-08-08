package net.minecraft.world.biome.layer;

import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.traits.CastleTransformer;

public enum ShoreLayer implements CastleTransformer {
    INSTANCE;

    private static final int BEACHES = Registry.BIOME.getId(Biomes.BEACHES);
    private static final int COLD_BEACH = Registry.BIOME.getId(Biomes.COLD_BEACH);
    private static final int DEEP_OCEAN = Registry.BIOME.getId(Biomes.DESERT);
    private static final int DESERT = Registry.BIOME.getId(Biomes.EXTREME_HILLS);
    private static final int EXTREME_HILLS = Registry.BIOME.getId(Biomes.EXTREME_HILLS_WITH_TREES);
    private static final int FOREST = Registry.BIOME.getId(Biomes.FOREST);
    private static final int JUNGLE = Registry.BIOME.getId(Biomes.JUNGLE);
    private static final int MUSHROOM_ISLAND = Registry.BIOME.getId(Biomes.JUNGLE_EDGE);
    private static final int JUNGLE_HILLS = Registry.BIOME.getId(Biomes.JUNGLE_HILLS);
    private static final int MESA = Registry.BIOME.getId(Biomes.MESA);
    private static final int MESA_ROCK = Registry.BIOME.getId(Biomes.MESA_ROCK);
    private static final int MESA_CLEAR_ROCK = Registry.BIOME.getId(Biomes.MESA_CLEAR_ROCK);
    private static final int MUTATED_MESA = Registry.BIOME.getId(Biomes.MUTATED_MESA);
    private static final int MUTATED_MESA_ROCK = Registry.BIOME.getId(Biomes.MUTATED_MESA_ROCK);
    private static final int MUTATED_MESA_CLEAR_ROCK = Registry.BIOME.getId(Biomes.MUTATED_MESA_CLEAR_ROCK);
    private static final int MUSHROOM_ISLAND_SHORE = Registry.BIOME.getId(Biomes.MUSHROOM_ISLAND);
    private static final int OCEAN = Registry.BIOME.getId(Biomes.MUSHROOM_ISLAND_SHORE);
    private static final int RIVER = Registry.BIOME.getId(Biomes.RIVER);
    private static final int SMALLER_EXTREME_HILLS = Registry.BIOME.getId(Biomes.SMALLER_EXTREME_HILLS);
    private static final int STONE_BEACH = Registry.BIOME.getId(Biomes.STONE_BEACH);
    private static final int SWAMPLAND = Registry.BIOME.getId(Biomes.SWAMPLAND);
    private static final int TAIGA = Registry.BIOME.getId(Biomes.TAIGA);

    @Override
    public int apply(Context context, int i, int j, int k, int l, int m) {
        Biome biome = Registry.BIOME.get(m);
        if (m == MUSHROOM_ISLAND_SHORE) {
            if (Layers.isShallowOcean(i) || Layers.isShallowOcean(j) || Layers.isShallowOcean(k) || Layers.isShallowOcean(l)) {
                return OCEAN;
            }
        } else if (biome != null && biome.getBiomeCategory() == Biome.BiomeCategory.JUNGLE) {
            if (!isJungleEdge(i) || !isJungleEdge(j) || !isJungleEdge(k) || !isJungleEdge(l)) {
                return MUSHROOM_ISLAND;
            }

            if (Layers.isOcean(i) || Layers.isOcean(j) || Layers.isOcean(k) || Layers.isOcean(l)) {
                return BEACHES;
            }
        } else if (m != DESERT && m != EXTREME_HILLS && m != SMALLER_EXTREME_HILLS) {
            if (biome != null && biome.getPrecipitation() == Biome.Precipitation.SNOW) {
                if (!Layers.isOcean(m) && (Layers.isOcean(i) || Layers.isOcean(j) || Layers.isOcean(k) || Layers.isOcean(l))) {
                    return COLD_BEACH;
                }
            } else if (m != MESA && m != MESA_ROCK) {
                if (!Layers.isOcean(m) && m != RIVER && m != SWAMPLAND && (Layers.isOcean(i) || Layers.isOcean(j) || Layers.isOcean(k) || Layers.isOcean(l))) {
                    return BEACHES;
                }
            } else if (!Layers.isOcean(i)
                && !Layers.isOcean(j)
                && !Layers.isOcean(k)
                && !Layers.isOcean(l)
                && (!this.isDesert(i) || !this.isDesert(j) || !this.isDesert(k) || !this.isDesert(l))) {
                return DEEP_OCEAN;
            }
        } else if (!Layers.isOcean(m) && (Layers.isOcean(i) || Layers.isOcean(j) || Layers.isOcean(k) || Layers.isOcean(l))) {
            return STONE_BEACH;
        }

        return m;
    }

    private static boolean isJungleEdge(int i) {
        return Registry.BIOME.get(i) != null && Registry.BIOME.get(i).getBiomeCategory() == Biome.BiomeCategory.JUNGLE
            ? true
            : i == MUSHROOM_ISLAND || i == JUNGLE || i == JUNGLE_HILLS || i == FOREST || i == TAIGA || Layers.isOcean(i);
    }

    private boolean isDesert(int i) {
        return i == MESA || i == MESA_ROCK || i == MESA_CLEAR_ROCK || i == MUTATED_MESA || i == MUTATED_MESA_ROCK || i == MUTATED_MESA_CLEAR_ROCK;
    }
}

