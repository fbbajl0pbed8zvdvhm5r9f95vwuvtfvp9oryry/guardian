package net.minecraft.world.biome;

import java.util.Collections;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_93805241;
import net.minecraft.unmapped.C_96964695;
import net.minecraft.util.registry.Registry;

public abstract class Biomes {
    public static final Biome OCEAN = m_65214626(0, "ocean", new OceanBiome());
    public static final Biome DEFAULT = OCEAN;
    public static final Biome PLAINS = m_65214626(1, "plains", new PlainsBiome());
    public static final Biome DESERT = m_65214626(2, "desert", new DesertBiome());
    public static final Biome EXTREME_HILLS = m_65214626(3, "mountains", new ExtremeHillsBiome());
    public static final Biome FOREST = m_65214626(4, "forest", new ForestBiome());
    public static final Biome TAIGA = m_65214626(5, "taiga", new TaigaBiome());
    public static final Biome SWAMPLAND = m_65214626(6, "swamp", new SwampBiome());
    public static final Biome RIVER = m_65214626(7, "river", new RiverBiome());
    public static final Biome HELL = m_65214626(8, "nether", new HellBiome());
    public static final Biome SKY = m_65214626(9, "the_end", new SmallEndIslandsBiome());
    public static final Biome FROZEN_OCEAN = m_65214626(10, "frozen_ocean", new FrozenOceanBiome());
    public static final Biome FROZEN_RIVER = m_65214626(11, "frozen_river", new FrozenRiverBiome());
    public static final Biome ICE_FLATS = m_65214626(12, "snowy_tundra", new IceBiome());
    public static final Biome ICE_MOUNTAINS = m_65214626(13, "snowy_mountains", new SnowyMountainsBiome());
    public static final Biome MUSHROOM_ISLAND = m_65214626(14, "mushroom_fields", new MushroomBiome());
    public static final Biome MUSHROOM_ISLAND_SHORE = m_65214626(15, "mushroom_field_shore", new MushroomFieldShoreBiome());
    public static final Biome BEACHES = m_65214626(16, "beach", new BeachBiome());
    public static final Biome DESERT_HILLS = m_65214626(17, "desert_hills", new DesertHillsBiome());
    public static final Biome FOREST_HILLS = m_65214626(18, "wooded_hills", new WoodedHillsBiome());
    public static final Biome TAIGA_HILLS = m_65214626(19, "taiga_hills", new TaigaHillsBiome());
    public static final Biome SMALLER_EXTREME_HILLS = m_65214626(20, "mountain_edge", new MountainEdgeBiome());
    public static final Biome JUNGLE = m_65214626(21, "jungle", new JungleBiome());
    public static final Biome JUNGLE_HILLS = m_65214626(22, "jungle_hills", new JungleHillsBiome());
    public static final Biome JUNGLE_EDGE = m_65214626(23, "jungle_edge", new JungleEdgeBiome());
    public static final Biome DEEP_OCEAN = m_65214626(24, "deep_ocean", new DeepOceanBiome());
    public static final Biome STONE_BEACH = m_65214626(25, "stone_shore", new StoneBeachBiome());
    public static final Biome COLD_BEACH = m_65214626(26, "snowy_beach", new SnowyBeachBiome());
    public static final Biome BIRCH_FOREST = m_65214626(27, "birch_forest", new BirchForestBiome());
    public static final Biome BIRCH_FOREST_HILLS = m_65214626(28, "birch_forest_hills", new BirchForestHillsBiome());
    public static final Biome ROOFED_FOREST = m_65214626(29, "dark_forest", new DarkForestBiome());
    public static final Biome TAIGA_COLD = m_65214626(30, "snowy_taiga", new SnowyTaigaBiome());
    public static final Biome TAIGA_COLD_HILLS = m_65214626(31, "snowy_taiga_hills", new SnowyTaigaHillsBiome());
    public static final Biome REDWOOD_TAIGA = m_65214626(32, "giant_tree_taiga", new GiantTreeTaigaBiome());
    public static final Biome REDWOOD_TAIGA_HILLS = m_65214626(33, "giant_tree_taiga_hills", new GiantTreeTaigaHillsBiome());
    public static final Biome EXTREME_HILLS_WITH_TREES = m_65214626(34, "wooded_mountains", new WoodedMountainsBiome());
    public static final Biome SAVANNA = m_65214626(35, "savanna", new SavannaBiome());
    public static final Biome SAVANNA_ROCK = m_65214626(36, "savanna_plateau", new SavannaPlateauBiome());
    public static final Biome MESA = m_65214626(37, "badlands", new MesaBiome());
    public static final Biome MESA_ROCK = m_65214626(38, "wooded_badlands_plateau", new WoodedBadlandsPlateauBiome());
    public static final Biome MESA_CLEAR_ROCK = m_65214626(39, "badlands_plateau", new BadlandsPlateauBiome());
    public static final Biome SKY_ISLAND_LOW = m_65214626(40, "small_end_islands", new TheEndBiome());
    public static final Biome SKY_ISLAND_MEDIUM = m_65214626(41, "end_midlands", new EndMidlandsBiome());
    public static final Biome SKY_ISLAND_HIGH = m_65214626(42, "end_highlands", new EndHighlandsBiome());
    public static final Biome SKY_ISLAND_BARREN = m_65214626(43, "end_barrens", new EndBarrensBiome());
    public static final Biome WARM_OCEAN = m_65214626(44, "warm_ocean", new WarmOceanBiome());
    public static final Biome LUKEWARM_OCEAN = m_65214626(45, "lukewarm_ocean", new LukewarmOceanBiome());
    public static final Biome COLD_OCEAN = m_65214626(46, "cold_ocean", new ColdOceanBiome());
    public static final Biome DEEP_WARM_OCEAN = m_65214626(47, "deep_warm_ocean", new DeepWarmOceanBiome());
    public static final Biome DEEP_LUKEWARM_OCEAN = m_65214626(48, "deep_lukewarm_ocean", new DeepLukewarmOceanBiome());
    public static final Biome DEEP_COLD_OCEAN = m_65214626(49, "deep_cold_ocean", new DeepColdOceanBiome());
    public static final Biome DEEP_FROZEN_OCEAN = m_65214626(50, "deep_frozen_ocean", new DeepFrozenOceanBiome());
    public static final Biome VOID = m_65214626(127, "the_void", new VoidBiome());
    public static final Biome MUTATED_PLAINS = m_65214626(129, "sunflower_plains", new SunflowerPlainsBiome());
    public static final Biome MUTATED_DESERT = m_65214626(130, "desert_lakes", new DesertLakesBiome());
    public static final Biome MUTATED_EXTREME_HILLS = m_65214626(131, "gravelly_mountains", new GravellyMountainsBiome());
    public static final Biome MUTATED_FOREST = m_65214626(132, "flower_forest", new FlowerForestBiome());
    public static final Biome MUTATED_TAIGA = m_65214626(133, "taiga_mountains", new TaigaMountainsBiome());
    public static final Biome MUTATED_SWAMPLAND = m_65214626(134, "swamp_hills", new SwampHillsBiome());
    public static final Biome MUTATED_ICE_FLATS = m_65214626(140, "ice_spikes", new IceSpikesBiome());
    public static final Biome MUTATED_JUNGLE = m_65214626(149, "modified_jungle", new ModifiedJungleBiome());
    public static final Biome MUTATED_JUNGLE_EDGE = m_65214626(151, "modified_jungle_edge", new ModifiedJungleEdgeBiome());
    public static final Biome MUTATED_BIRCH_FOREST = m_65214626(155, "tall_birch_forest", new TallBirchForestBiome());
    public static final Biome MUTATED_BIRCH_FOREST_HILLS = m_65214626(156, "tall_birch_hills", new TallBirchHillsBiome());
    public static final Biome MUTATED_ROOFED_FOREST = m_65214626(157, "dark_forest_hills", new DarkForestHillsBiome());
    public static final Biome MUTATED_TAIGA_COLD = m_65214626(158, "snowy_taiga_mountains", new SnowyTaigaMountainsBiome());
    public static final Biome MUTATED_REDWOOD_TAIGA = m_65214626(160, "giant_spruce_taiga", new GiantSpriuceTaigaBiome());
    public static final Biome MUTATED_REDWOOD_TAIGA_HILLS = m_65214626(161, "giant_spruce_taiga_hills", new GiantSpruceTaigaHillsBiome());
    public static final Biome MUTATED_EXTREME_HILLS_WITH_TREES = m_65214626(162, "modified_gravelly_mountains", new ModifiedGravellyMountainsBiome());
    public static final Biome MUTATED_SAVANNA = m_65214626(163, "shattered_savanna", new ShatteredSavannaBiome());
    public static final Biome MUTATED_SAVANNA_ROCK = m_65214626(164, "shattered_savanna_plateau", new ShatteredSavannaPlateauBiome());
    public static final Biome MUTATED_MESA = m_65214626(165, "eroded_badlands", new ErodedBadlandsBiome());
    public static final Biome MUTATED_MESA_ROCK = m_65214626(166, "modified_wooded_badlands_plateau", new ModifiedWoodedBadlandsPlateauBiome());
    public static final Biome MUTATED_MESA_CLEAR_ROCK = m_65214626(167, "modified_badlands_plateau", new ModifiedBadlandsPlateauBiome());
    public static final Biome BAMBOO_JUNGLE = m_65214626(168, "bamboo_jungle", new C_93805241());
    public static final Biome BAMBOO_JUNGLE_HILLS = m_65214626(169, "bamboo_jungle_hills", new C_96964695());

    private static Biome m_65214626(int i, String string, Biome biome) {
        Registry.register(Registry.BIOME, i, string, biome);
        if (biome.isMutated()) {
            Biome.MUTATED_BIOMES.put(biome, Registry.BIOME.getId(Registry.BIOME.getOrDefault(new Identifier(biome.parent))));
        }

        return biome;
    }

    static {
        Collections.addAll(
            Biome.f_39737410,
            OCEAN,
            PLAINS,
            DESERT,
            EXTREME_HILLS,
            FOREST,
            TAIGA,
            SWAMPLAND,
            RIVER,
            FROZEN_RIVER,
            ICE_FLATS,
            ICE_MOUNTAINS,
            MUSHROOM_ISLAND,
            MUSHROOM_ISLAND_SHORE,
            BEACHES,
            DESERT_HILLS,
            FOREST_HILLS,
            TAIGA_HILLS,
            JUNGLE,
            JUNGLE_HILLS,
            JUNGLE_EDGE,
            DEEP_OCEAN,
            STONE_BEACH,
            COLD_BEACH,
            BIRCH_FOREST,
            BIRCH_FOREST_HILLS,
            ROOFED_FOREST,
            TAIGA_COLD,
            TAIGA_COLD_HILLS,
            REDWOOD_TAIGA,
            REDWOOD_TAIGA_HILLS,
            EXTREME_HILLS_WITH_TREES,
            SAVANNA,
            SAVANNA_ROCK,
            MESA,
            MESA_ROCK,
            MESA_CLEAR_ROCK
        );
    }
}

