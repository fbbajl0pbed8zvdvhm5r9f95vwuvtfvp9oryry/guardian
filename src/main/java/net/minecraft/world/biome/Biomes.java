package net.minecraft.world.biome;

import net.minecraft.Bootstrap;
import net.minecraft.resource.Identifier;

public abstract class Biomes {
    public static final Biome OCEAN;
    public static final Biome DEFAULT;
    public static final Biome PLAINS;
    public static final Biome DESERT;
    public static final Biome EXTREME_HILLS;
    public static final Biome FOREST;
    public static final Biome TAIGA;
    public static final Biome SWAMPLAND;
    public static final Biome RIVER;
    public static final Biome HELL;
    public static final Biome SKY;
    public static final Biome FROZEN_OCEAN;
    public static final Biome FROZEN_RIVER;
    public static final Biome ICE_FLATS;
    public static final Biome ICE_MOUNTAINS;
    public static final Biome MUSHROOM_ISLAND;
    public static final Biome MUSHROOM_ISLAND_SHORE;
    public static final Biome BEACHES;
    public static final Biome DESERT_HILLS;
    public static final Biome FOREST_HILLS;
    public static final Biome TAIGA_HILLS;
    public static final Biome SMALLER_EXTREME_HILLS;
    public static final Biome JUNGLE;
    public static final Biome JUNGLE_HILLS;
    public static final Biome JUNGLE_EDGE;
    public static final Biome DEEP_OCEAN;
    public static final Biome STONE_BEACH;
    public static final Biome COLD_BEACH;
    public static final Biome BIRCH_FOREST;
    public static final Biome BIRCH_FOREST_HILLS;
    public static final Biome ROOFED_FOREST;
    public static final Biome TAIGA_COLD;
    public static final Biome TAIGA_COLD_HILLS;
    public static final Biome REDWOOD_TAIGA;
    public static final Biome REDWOOD_TAIGA_HILLS;
    public static final Biome EXTREME_HILLS_WITH_TREES;
    public static final Biome SAVANNA;
    public static final Biome SAVANNA_ROCK;
    public static final Biome MESA;
    public static final Biome MESA_ROCK;
    public static final Biome MESA_CLEAR_ROCK;
    public static final Biome SKY_ISLAND_LOW;
    public static final Biome SKY_ISLAND_MEDIUM;
    public static final Biome SKY_ISLAND_HIGH;
    public static final Biome SKY_ISLAND_BARREN;
    public static final Biome WARM_OCEAN;
    public static final Biome LUKEWARM_OCEAN;
    public static final Biome COLD_OCEAN;
    public static final Biome DEEP_WARM_OCEAN;
    public static final Biome DEEP_LUKEWARM_OCEAN;
    public static final Biome DEEP_COLD_OCEAN;
    public static final Biome DEEP_FROZEN_OCEAN;
    public static final Biome VOID;
    public static final Biome MUTATED_PLAINS;
    public static final Biome MUTATED_DESERT;
    public static final Biome MUTATED_EXTREME_HILLS;
    public static final Biome MUTATED_FOREST;
    public static final Biome MUTATED_TAIGA;
    public static final Biome MUTATED_SWAMPLAND;
    public static final Biome MUTATED_ICE_FLATS;
    public static final Biome MUTATED_JUNGLE;
    public static final Biome MUTATED_JUNGLE_EDGE;
    public static final Biome MUTATED_BIRCH_FOREST;
    public static final Biome MUTATED_BIRCH_FOREST_HILLS;
    public static final Biome MUTATED_ROOFED_FOREST;
    public static final Biome MUTATED_TAIGA_COLD;
    public static final Biome MUTATED_REDWOOD_TAIGA;
    public static final Biome MUTATED_REDWOOD_TAIGA_HILLS;
    public static final Biome MUTATED_EXTREME_HILLS_WITH_TREES;
    public static final Biome MUTATED_SAVANNA;
    public static final Biome MUTATED_SAVANNA_ROCK;
    public static final Biome MUTATED_MESA;
    public static final Biome MUTATED_MESA_ROCK;
    public static final Biome MUTATED_MESA_CLEAR_ROCK;

    private static Biome getOrThrow(String string) {
        Biome biome = Biome.REGISTRY.get(new Identifier(string));
        if (biome == null) {
            throw new IllegalStateException("Invalid Biome requested: " + string);
        } else {
            return biome;
        }
    }

    static {
        if (!Bootstrap.isInitialized()) {
            throw new RuntimeException("Accessed Biomes before Bootstrap!");
        }

        OCEAN = getOrThrow("ocean");
        DEFAULT = OCEAN;
        PLAINS = getOrThrow("plains");
        DESERT = getOrThrow("desert");
        EXTREME_HILLS = getOrThrow("extreme_hills");
        FOREST = getOrThrow("forest");
        TAIGA = getOrThrow("taiga");
        SWAMPLAND = getOrThrow("swampland");
        RIVER = getOrThrow("river");
        HELL = getOrThrow("hell");
        SKY = getOrThrow("sky");
        FROZEN_OCEAN = getOrThrow("frozen_ocean");
        FROZEN_RIVER = getOrThrow("frozen_river");
        ICE_FLATS = getOrThrow("ice_flats");
        ICE_MOUNTAINS = getOrThrow("ice_mountains");
        MUSHROOM_ISLAND = getOrThrow("mushroom_island");
        MUSHROOM_ISLAND_SHORE = getOrThrow("mushroom_island_shore");
        BEACHES = getOrThrow("beaches");
        DESERT_HILLS = getOrThrow("desert_hills");
        FOREST_HILLS = getOrThrow("forest_hills");
        TAIGA_HILLS = getOrThrow("taiga_hills");
        SMALLER_EXTREME_HILLS = getOrThrow("smaller_extreme_hills");
        JUNGLE = getOrThrow("jungle");
        JUNGLE_HILLS = getOrThrow("jungle_hills");
        JUNGLE_EDGE = getOrThrow("jungle_edge");
        DEEP_OCEAN = getOrThrow("deep_ocean");
        STONE_BEACH = getOrThrow("stone_beach");
        COLD_BEACH = getOrThrow("cold_beach");
        BIRCH_FOREST = getOrThrow("birch_forest");
        BIRCH_FOREST_HILLS = getOrThrow("birch_forest_hills");
        ROOFED_FOREST = getOrThrow("roofed_forest");
        TAIGA_COLD = getOrThrow("taiga_cold");
        TAIGA_COLD_HILLS = getOrThrow("taiga_cold_hills");
        REDWOOD_TAIGA = getOrThrow("redwood_taiga");
        REDWOOD_TAIGA_HILLS = getOrThrow("redwood_taiga_hills");
        EXTREME_HILLS_WITH_TREES = getOrThrow("extreme_hills_with_trees");
        SAVANNA = getOrThrow("savanna");
        SAVANNA_ROCK = getOrThrow("savanna_rock");
        MESA = getOrThrow("mesa");
        MESA_ROCK = getOrThrow("mesa_rock");
        MESA_CLEAR_ROCK = getOrThrow("mesa_clear_rock");
        SKY_ISLAND_LOW = getOrThrow("sky_island_low");
        SKY_ISLAND_MEDIUM = getOrThrow("sky_island_medium");
        SKY_ISLAND_HIGH = getOrThrow("sky_island_high");
        SKY_ISLAND_BARREN = getOrThrow("sky_island_barren");
        WARM_OCEAN = getOrThrow("warm_ocean");
        LUKEWARM_OCEAN = getOrThrow("lukewarm_ocean");
        COLD_OCEAN = getOrThrow("cold_ocean");
        DEEP_WARM_OCEAN = getOrThrow("deep_warm_ocean");
        DEEP_LUKEWARM_OCEAN = getOrThrow("deep_lukewarm_ocean");
        DEEP_COLD_OCEAN = getOrThrow("deep_cold_ocean");
        DEEP_FROZEN_OCEAN = getOrThrow("deep_frozen_ocean");
        VOID = getOrThrow("void");
        MUTATED_PLAINS = getOrThrow("mutated_plains");
        MUTATED_DESERT = getOrThrow("mutated_desert");
        MUTATED_EXTREME_HILLS = getOrThrow("mutated_extreme_hills");
        MUTATED_FOREST = getOrThrow("mutated_forest");
        MUTATED_TAIGA = getOrThrow("mutated_taiga");
        MUTATED_SWAMPLAND = getOrThrow("mutated_swampland");
        MUTATED_ICE_FLATS = getOrThrow("mutated_ice_flats");
        MUTATED_JUNGLE = getOrThrow("mutated_jungle");
        MUTATED_JUNGLE_EDGE = getOrThrow("mutated_jungle_edge");
        MUTATED_BIRCH_FOREST = getOrThrow("mutated_birch_forest");
        MUTATED_BIRCH_FOREST_HILLS = getOrThrow("mutated_birch_forest_hills");
        MUTATED_ROOFED_FOREST = getOrThrow("mutated_roofed_forest");
        MUTATED_TAIGA_COLD = getOrThrow("mutated_taiga_cold");
        MUTATED_REDWOOD_TAIGA = getOrThrow("mutated_redwood_taiga");
        MUTATED_REDWOOD_TAIGA_HILLS = getOrThrow("mutated_redwood_taiga_hills");
        MUTATED_EXTREME_HILLS_WITH_TREES = getOrThrow("mutated_extreme_hills_with_trees");
        MUTATED_SAVANNA = getOrThrow("mutated_savanna");
        MUTATED_SAVANNA_ROCK = getOrThrow("mutated_savanna_rock");
        MUTATED_MESA = getOrThrow("mutated_mesa");
        MUTATED_MESA_ROCK = getOrThrow("mutated_mesa_rock");
        MUTATED_MESA_CLEAR_ROCK = getOrThrow("mutated_mesa_clear_rock");
    }
}

