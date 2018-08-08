package net.minecraft.world.biome;

import net.minecraft.Bootstrap;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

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
        Biome biome = Registry.BIOME.get(new Identifier(string));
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
        EXTREME_HILLS = getOrThrow("mountains");
        FOREST = getOrThrow("forest");
        TAIGA = getOrThrow("taiga");
        SWAMPLAND = getOrThrow("swamp");
        RIVER = getOrThrow("river");
        HELL = getOrThrow("nether");
        SKY = getOrThrow("the_end");
        FROZEN_OCEAN = getOrThrow("frozen_ocean");
        FROZEN_RIVER = getOrThrow("frozen_river");
        ICE_FLATS = getOrThrow("snowy_tundra");
        ICE_MOUNTAINS = getOrThrow("snowy_mountains");
        MUSHROOM_ISLAND = getOrThrow("mushroom_fields");
        MUSHROOM_ISLAND_SHORE = getOrThrow("mushroom_field_shore");
        BEACHES = getOrThrow("beach");
        DESERT_HILLS = getOrThrow("desert_hills");
        FOREST_HILLS = getOrThrow("wooded_hills");
        TAIGA_HILLS = getOrThrow("taiga_hills");
        SMALLER_EXTREME_HILLS = getOrThrow("mountain_edge");
        JUNGLE = getOrThrow("jungle");
        JUNGLE_HILLS = getOrThrow("jungle_hills");
        JUNGLE_EDGE = getOrThrow("jungle_edge");
        DEEP_OCEAN = getOrThrow("deep_ocean");
        STONE_BEACH = getOrThrow("stone_shore");
        COLD_BEACH = getOrThrow("snowy_beach");
        BIRCH_FOREST = getOrThrow("birch_forest");
        BIRCH_FOREST_HILLS = getOrThrow("birch_forest_hills");
        ROOFED_FOREST = getOrThrow("dark_forest");
        TAIGA_COLD = getOrThrow("snowy_taiga");
        TAIGA_COLD_HILLS = getOrThrow("snowy_taiga_hills");
        REDWOOD_TAIGA = getOrThrow("giant_tree_taiga");
        REDWOOD_TAIGA_HILLS = getOrThrow("giant_tree_taiga_hills");
        EXTREME_HILLS_WITH_TREES = getOrThrow("wooded_mountains");
        SAVANNA = getOrThrow("savanna");
        SAVANNA_ROCK = getOrThrow("savanna_plateau");
        MESA = getOrThrow("badlands");
        MESA_ROCK = getOrThrow("wooded_badlands_plateau");
        MESA_CLEAR_ROCK = getOrThrow("badlands_plateau");
        SKY_ISLAND_LOW = getOrThrow("small_end_islands");
        SKY_ISLAND_MEDIUM = getOrThrow("end_midlands");
        SKY_ISLAND_HIGH = getOrThrow("end_highlands");
        SKY_ISLAND_BARREN = getOrThrow("end_barrens");
        WARM_OCEAN = getOrThrow("warm_ocean");
        LUKEWARM_OCEAN = getOrThrow("lukewarm_ocean");
        COLD_OCEAN = getOrThrow("cold_ocean");
        DEEP_WARM_OCEAN = getOrThrow("deep_warm_ocean");
        DEEP_LUKEWARM_OCEAN = getOrThrow("deep_lukewarm_ocean");
        DEEP_COLD_OCEAN = getOrThrow("deep_cold_ocean");
        DEEP_FROZEN_OCEAN = getOrThrow("deep_frozen_ocean");
        VOID = getOrThrow("the_void");
        MUTATED_PLAINS = getOrThrow("sunflower_plains");
        MUTATED_DESERT = getOrThrow("desert_lakes");
        MUTATED_EXTREME_HILLS = getOrThrow("gravelly_mountains");
        MUTATED_FOREST = getOrThrow("flower_forest");
        MUTATED_TAIGA = getOrThrow("taiga_mountains");
        MUTATED_SWAMPLAND = getOrThrow("swamp_hills");
        MUTATED_ICE_FLATS = getOrThrow("ice_spikes");
        MUTATED_JUNGLE = getOrThrow("modified_jungle");
        MUTATED_JUNGLE_EDGE = getOrThrow("modified_jungle_edge");
        MUTATED_BIRCH_FOREST = getOrThrow("tall_birch_forest");
        MUTATED_BIRCH_FOREST_HILLS = getOrThrow("tall_birch_hills");
        MUTATED_ROOFED_FOREST = getOrThrow("dark_forest_hills");
        MUTATED_TAIGA_COLD = getOrThrow("snowy_taiga_mountains");
        MUTATED_REDWOOD_TAIGA = getOrThrow("giant_spruce_taiga");
        MUTATED_REDWOOD_TAIGA_HILLS = getOrThrow("giant_spruce_taiga_hills");
        MUTATED_EXTREME_HILLS_WITH_TREES = getOrThrow("modified_gravelly_mountains");
        MUTATED_SAVANNA = getOrThrow("shattered_savanna");
        MUTATED_SAVANNA_ROCK = getOrThrow("shattered_savanna_plateau");
        MUTATED_MESA = getOrThrow("eroded_badlands");
        MUTATED_MESA_ROCK = getOrThrow("modified_wooded_badlands_plateau");
        MUTATED_MESA_CLEAR_ROCK = getOrThrow("modified_badlands_plateau");
    }
}

