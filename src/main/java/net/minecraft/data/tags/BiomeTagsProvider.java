package net.minecraft.data.tags;

import net.minecraft.data.BuiltinRegistries;
import net.minecraft.data.DataGenerator;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;

public class BiomeTagsProvider extends TagsProvider<Biome> {
    public BiomeTagsProvider(DataGenerator dataGenerator) {
        super(dataGenerator, BuiltinRegistries.BIOME);
    }

    @Override
    protected void addTags() {
        this.tag(BiomeTags.IS_DEEP_OCEAN)
            .add(new ResourceKey[]{Biomes.DEEP_FROZEN_OCEAN})
            .add(new ResourceKey[]{Biomes.DEEP_COLD_OCEAN})
            .add(new ResourceKey[]{Biomes.DEEP_OCEAN})
            .add(new ResourceKey[]{Biomes.DEEP_LUKEWARM_OCEAN});
        this.tag(BiomeTags.IS_OCEAN)
            .addTag(BiomeTags.IS_DEEP_OCEAN)
            .add(new ResourceKey[]{Biomes.FROZEN_OCEAN})
            .add(new ResourceKey[]{Biomes.OCEAN})
            .add(new ResourceKey[]{Biomes.COLD_OCEAN})
            .add(new ResourceKey[]{Biomes.LUKEWARM_OCEAN})
            .add(new ResourceKey[]{Biomes.WARM_OCEAN});
        this.tag(BiomeTags.IS_BEACH).add(new ResourceKey[]{Biomes.BEACH}).add(new ResourceKey[]{Biomes.SNOWY_BEACH});
        this.tag(BiomeTags.IS_RIVER).add(new ResourceKey[]{Biomes.RIVER}).add(new ResourceKey[]{Biomes.FROZEN_RIVER});
        this.tag(BiomeTags.IS_MOUNTAIN)
            .add(new ResourceKey[]{Biomes.MEADOW})
            .add(new ResourceKey[]{Biomes.FROZEN_PEAKS})
            .add(new ResourceKey[]{Biomes.JAGGED_PEAKS})
            .add(new ResourceKey[]{Biomes.STONY_PEAKS})
            .add(new ResourceKey[]{Biomes.SNOWY_SLOPES});
        this.tag(BiomeTags.IS_BADLANDS)
            .add(new ResourceKey[]{Biomes.BADLANDS})
            .add(new ResourceKey[]{Biomes.ERODED_BADLANDS})
            .add(new ResourceKey[]{Biomes.WOODED_BADLANDS});
        this.tag(BiomeTags.IS_HILL)
            .add(new ResourceKey[]{Biomes.WINDSWEPT_HILLS})
            .add(new ResourceKey[]{Biomes.WINDSWEPT_FOREST})
            .add(new ResourceKey[]{Biomes.WINDSWEPT_GRAVELLY_HILLS});
        this.tag(BiomeTags.IS_TAIGA)
            .add(new ResourceKey[]{Biomes.TAIGA})
            .add(new ResourceKey[]{Biomes.SNOWY_TAIGA})
            .add(new ResourceKey[]{Biomes.OLD_GROWTH_PINE_TAIGA})
            .add(new ResourceKey[]{Biomes.OLD_GROWTH_SPRUCE_TAIGA});
        this.tag(BiomeTags.IS_JUNGLE)
            .add(new ResourceKey[]{Biomes.BAMBOO_JUNGLE})
            .add(new ResourceKey[]{Biomes.JUNGLE})
            .add(new ResourceKey[]{Biomes.SPARSE_JUNGLE});
        this.tag(BiomeTags.IS_FOREST)
            .add(new ResourceKey[]{Biomes.FOREST})
            .add(new ResourceKey[]{Biomes.FLOWER_FOREST})
            .add(new ResourceKey[]{Biomes.BIRCH_FOREST})
            .add(new ResourceKey[]{Biomes.OLD_GROWTH_BIRCH_FOREST})
            .add(new ResourceKey[]{Biomes.DARK_FOREST})
            .add(new ResourceKey[]{Biomes.GROVE});
        this.tag(BiomeTags.IS_SAVANNA)
            .add(new ResourceKey[]{Biomes.SAVANNA})
            .add(new ResourceKey[]{Biomes.SAVANNA_PLATEAU})
            .add(new ResourceKey[]{Biomes.WINDSWEPT_SAVANNA});
        TagsProvider.TagAppender<Biome> tagAppender = this.tag(BiomeTags.IS_NETHER);
        MultiNoiseBiomeSource.Preset.NETHER.possibleBiomes().forEach(resourceKey -> tagAppender.add(new ResourceKey[]{resourceKey}));
        TagsProvider.TagAppender<Biome> tagAppender2 = this.tag(BiomeTags.IS_OVERWORLD);
        MultiNoiseBiomeSource.Preset.OVERWORLD.possibleBiomes().forEach(resourceKey -> tagAppender2.add(new ResourceKey[]{resourceKey}));
        this.tag(BiomeTags.IS_END)
            .add(new ResourceKey[]{Biomes.THE_END})
            .add(new ResourceKey[]{Biomes.END_HIGHLANDS})
            .add(new ResourceKey[]{Biomes.END_MIDLANDS})
            .add(new ResourceKey[]{Biomes.SMALL_END_ISLANDS})
            .add(new ResourceKey[]{Biomes.END_BARRENS});
        this.tag(BiomeTags.HAS_BURIED_TREASURE).addTag(BiomeTags.IS_BEACH);
        this.tag(BiomeTags.HAS_DESERT_PYRAMID).add(new ResourceKey[]{Biomes.DESERT});
        this.tag(BiomeTags.HAS_IGLOO)
            .add(new ResourceKey[]{Biomes.SNOWY_TAIGA})
            .add(new ResourceKey[]{Biomes.SNOWY_PLAINS})
            .add(new ResourceKey[]{Biomes.SNOWY_SLOPES});
        this.tag(BiomeTags.HAS_JUNGLE_TEMPLE).add(new ResourceKey[]{Biomes.BAMBOO_JUNGLE}).add(new ResourceKey[]{Biomes.JUNGLE});
        this.tag(BiomeTags.HAS_MINESHAFT)
            .addTag(BiomeTags.IS_OCEAN)
            .addTag(BiomeTags.IS_RIVER)
            .addTag(BiomeTags.IS_BEACH)
            .addTag(BiomeTags.IS_MOUNTAIN)
            .addTag(BiomeTags.IS_HILL)
            .addTag(BiomeTags.IS_TAIGA)
            .addTag(BiomeTags.IS_JUNGLE)
            .addTag(BiomeTags.IS_FOREST)
            .add(new ResourceKey[]{Biomes.STONY_SHORE})
            .add(new ResourceKey[]{Biomes.MUSHROOM_FIELDS})
            .add(new ResourceKey[]{Biomes.ICE_SPIKES})
            .add(new ResourceKey[]{Biomes.WINDSWEPT_SAVANNA})
            .add(new ResourceKey[]{Biomes.DESERT})
            .add(new ResourceKey[]{Biomes.SAVANNA})
            .add(new ResourceKey[]{Biomes.SNOWY_PLAINS})
            .add(new ResourceKey[]{Biomes.PLAINS})
            .add(new ResourceKey[]{Biomes.SUNFLOWER_PLAINS})
            .add(new ResourceKey[]{Biomes.SWAMP})
            .add(new ResourceKey[]{Biomes.MANGROVE_SWAMP})
            .add(new ResourceKey[]{Biomes.SAVANNA_PLATEAU})
            .add(new ResourceKey[]{Biomes.DRIPSTONE_CAVES})
            .add(new ResourceKey[]{Biomes.LUSH_CAVES});
        this.tag(BiomeTags.HAS_MINESHAFT_MESA).addTag(BiomeTags.IS_BADLANDS);
        this.tag(BiomeTags.MINESHAFT_BLOCKING).add(new ResourceKey[]{Biomes.DEEP_DARK});
        this.tag(BiomeTags.HAS_OCEAN_MONUMENT).addTag(BiomeTags.IS_DEEP_OCEAN);
        this.tag(BiomeTags.REQUIRED_OCEAN_MONUMENT_SURROUNDING).addTag(BiomeTags.IS_OCEAN).addTag(BiomeTags.IS_RIVER);
        this.tag(BiomeTags.HAS_OCEAN_RUIN_COLD)
            .add(new ResourceKey[]{Biomes.FROZEN_OCEAN})
            .add(new ResourceKey[]{Biomes.COLD_OCEAN})
            .add(new ResourceKey[]{Biomes.OCEAN})
            .add(new ResourceKey[]{Biomes.DEEP_FROZEN_OCEAN})
            .add(new ResourceKey[]{Biomes.DEEP_COLD_OCEAN})
            .add(new ResourceKey[]{Biomes.DEEP_OCEAN});
        this.tag(BiomeTags.HAS_OCEAN_RUIN_WARM)
            .add(new ResourceKey[]{Biomes.LUKEWARM_OCEAN})
            .add(new ResourceKey[]{Biomes.WARM_OCEAN})
            .add(new ResourceKey[]{Biomes.DEEP_LUKEWARM_OCEAN});
        this.tag(BiomeTags.HAS_PILLAGER_OUTPOST)
            .add(new ResourceKey[]{Biomes.DESERT})
            .add(new ResourceKey[]{Biomes.PLAINS})
            .add(new ResourceKey[]{Biomes.SAVANNA})
            .add(new ResourceKey[]{Biomes.SNOWY_PLAINS})
            .add(new ResourceKey[]{Biomes.TAIGA})
            .addTag(BiomeTags.IS_MOUNTAIN)
            .add(new ResourceKey[]{Biomes.GROVE});
        this.tag(BiomeTags.HAS_RUINED_PORTAL_DESERT).add(new ResourceKey[]{Biomes.DESERT});
        this.tag(BiomeTags.HAS_RUINED_PORTAL_JUNGLE).addTag(BiomeTags.IS_JUNGLE);
        this.tag(BiomeTags.HAS_RUINED_PORTAL_OCEAN).addTag(BiomeTags.IS_OCEAN);
        this.tag(BiomeTags.HAS_RUINED_PORTAL_SWAMP).add(new ResourceKey[]{Biomes.SWAMP}).add(new ResourceKey[]{Biomes.MANGROVE_SWAMP});
        this.tag(BiomeTags.HAS_RUINED_PORTAL_MOUNTAIN)
            .addTag(BiomeTags.IS_BADLANDS)
            .addTag(BiomeTags.IS_HILL)
            .add(new ResourceKey[]{Biomes.SAVANNA_PLATEAU})
            .add(new ResourceKey[]{Biomes.WINDSWEPT_SAVANNA})
            .add(new ResourceKey[]{Biomes.STONY_SHORE})
            .addTag(BiomeTags.IS_MOUNTAIN);
        this.tag(BiomeTags.HAS_RUINED_PORTAL_STANDARD)
            .addTag(BiomeTags.IS_BEACH)
            .addTag(BiomeTags.IS_RIVER)
            .addTag(BiomeTags.IS_TAIGA)
            .addTag(BiomeTags.IS_FOREST)
            .add(new ResourceKey[]{Biomes.MUSHROOM_FIELDS})
            .add(new ResourceKey[]{Biomes.ICE_SPIKES})
            .add(new ResourceKey[]{Biomes.DRIPSTONE_CAVES})
            .add(new ResourceKey[]{Biomes.LUSH_CAVES})
            .add(new ResourceKey[]{Biomes.SAVANNA})
            .add(new ResourceKey[]{Biomes.SNOWY_PLAINS})
            .add(new ResourceKey[]{Biomes.PLAINS})
            .add(new ResourceKey[]{Biomes.SUNFLOWER_PLAINS});
        this.tag(BiomeTags.HAS_SHIPWRECK_BEACHED).addTag(BiomeTags.IS_BEACH);
        this.tag(BiomeTags.HAS_SHIPWRECK).addTag(BiomeTags.IS_OCEAN);
        this.tag(BiomeTags.HAS_SWAMP_HUT).add(new ResourceKey[]{Biomes.SWAMP});
        this.tag(BiomeTags.HAS_VILLAGE_DESERT).add(new ResourceKey[]{Biomes.DESERT});
        this.tag(BiomeTags.HAS_VILLAGE_PLAINS).add(new ResourceKey[]{Biomes.PLAINS}).add(new ResourceKey[]{Biomes.MEADOW});
        this.tag(BiomeTags.HAS_VILLAGE_SAVANNA).add(new ResourceKey[]{Biomes.SAVANNA});
        this.tag(BiomeTags.HAS_VILLAGE_SNOWY).add(new ResourceKey[]{Biomes.SNOWY_PLAINS});
        this.tag(BiomeTags.HAS_VILLAGE_TAIGA).add(new ResourceKey[]{Biomes.TAIGA});
        this.tag(BiomeTags.HAS_WOODLAND_MANSION).add(new ResourceKey[]{Biomes.DARK_FOREST});
        this.tag(BiomeTags.STRONGHOLD_BIASED_TO)
            .add(new ResourceKey[]{Biomes.PLAINS})
            .add(new ResourceKey[]{Biomes.SUNFLOWER_PLAINS})
            .add(new ResourceKey[]{Biomes.SNOWY_PLAINS})
            .add(new ResourceKey[]{Biomes.ICE_SPIKES})
            .add(new ResourceKey[]{Biomes.DESERT})
            .add(new ResourceKey[]{Biomes.FOREST})
            .add(new ResourceKey[]{Biomes.FLOWER_FOREST})
            .add(new ResourceKey[]{Biomes.BIRCH_FOREST})
            .add(new ResourceKey[]{Biomes.DARK_FOREST})
            .add(new ResourceKey[]{Biomes.OLD_GROWTH_BIRCH_FOREST})
            .add(new ResourceKey[]{Biomes.OLD_GROWTH_PINE_TAIGA})
            .add(new ResourceKey[]{Biomes.OLD_GROWTH_SPRUCE_TAIGA})
            .add(new ResourceKey[]{Biomes.TAIGA})
            .add(new ResourceKey[]{Biomes.SNOWY_TAIGA})
            .add(new ResourceKey[]{Biomes.SAVANNA})
            .add(new ResourceKey[]{Biomes.SAVANNA_PLATEAU})
            .add(new ResourceKey[]{Biomes.WINDSWEPT_HILLS})
            .add(new ResourceKey[]{Biomes.WINDSWEPT_GRAVELLY_HILLS})
            .add(new ResourceKey[]{Biomes.WINDSWEPT_FOREST})
            .add(new ResourceKey[]{Biomes.WINDSWEPT_SAVANNA})
            .add(new ResourceKey[]{Biomes.JUNGLE})
            .add(new ResourceKey[]{Biomes.SPARSE_JUNGLE})
            .add(new ResourceKey[]{Biomes.BAMBOO_JUNGLE})
            .add(new ResourceKey[]{Biomes.BADLANDS})
            .add(new ResourceKey[]{Biomes.ERODED_BADLANDS})
            .add(new ResourceKey[]{Biomes.WOODED_BADLANDS})
            .add(new ResourceKey[]{Biomes.MEADOW})
            .add(new ResourceKey[]{Biomes.GROVE})
            .add(new ResourceKey[]{Biomes.SNOWY_SLOPES})
            .add(new ResourceKey[]{Biomes.FROZEN_PEAKS})
            .add(new ResourceKey[]{Biomes.JAGGED_PEAKS})
            .add(new ResourceKey[]{Biomes.STONY_PEAKS})
            .add(new ResourceKey[]{Biomes.MUSHROOM_FIELDS})
            .add(new ResourceKey[]{Biomes.DRIPSTONE_CAVES})
            .add(new ResourceKey[]{Biomes.LUSH_CAVES});
        this.tag(BiomeTags.HAS_STRONGHOLD).addTag(BiomeTags.IS_OVERWORLD);
        this.tag(BiomeTags.HAS_NETHER_FORTRESS).addTag(BiomeTags.IS_NETHER);
        this.tag(BiomeTags.HAS_NETHER_FOSSIL).add(new ResourceKey[]{Biomes.SOUL_SAND_VALLEY});
        this.tag(BiomeTags.HAS_BASTION_REMNANT)
            .add(new ResourceKey[]{Biomes.CRIMSON_FOREST})
            .add(new ResourceKey[]{Biomes.NETHER_WASTES})
            .add(new ResourceKey[]{Biomes.SOUL_SAND_VALLEY})
            .add(new ResourceKey[]{Biomes.WARPED_FOREST});
        this.tag(BiomeTags.HAS_ANCIENT_CITY).add(new ResourceKey[]{Biomes.DEEP_DARK});
        this.tag(BiomeTags.HAS_RUINED_PORTAL_NETHER).addTag(BiomeTags.IS_NETHER);
        this.tag(BiomeTags.HAS_END_CITY).add(new ResourceKey[]{Biomes.END_HIGHLANDS}).add(new ResourceKey[]{Biomes.END_MIDLANDS});
        this.tag(BiomeTags.PRODUCES_CORALS_FROM_BONEMEAL).add(new ResourceKey[]{Biomes.WARM_OCEAN});
        this.tag(BiomeTags.PLAYS_UNDERWATER_MUSIC).addTag(BiomeTags.IS_OCEAN).addTag(BiomeTags.IS_RIVER);
        this.tag(BiomeTags.HAS_CLOSER_WATER_FOG).add(new ResourceKey[]{Biomes.SWAMP}).add(new ResourceKey[]{Biomes.MANGROVE_SWAMP});
        this.tag(BiomeTags.WATER_ON_MAP_OUTLINES)
            .addTag(BiomeTags.IS_OCEAN)
            .addTag(BiomeTags.IS_RIVER)
            .add(new ResourceKey[]{Biomes.SWAMP})
            .add(new ResourceKey[]{Biomes.MANGROVE_SWAMP});
        this.tag(BiomeTags.WITHOUT_ZOMBIE_SIEGES).add(new ResourceKey[]{Biomes.MUSHROOM_FIELDS});
        this.tag(BiomeTags.WITHOUT_PATROL_SPAWNS).add(new ResourceKey[]{Biomes.MUSHROOM_FIELDS});
        this.tag(BiomeTags.WITHOUT_WANDERING_TRADER_SPAWNS).add(new ResourceKey[]{Biomes.THE_VOID});
        this.tag(BiomeTags.SPAWNS_COLD_VARIANT_FROGS)
            .add(new ResourceKey[]{Biomes.SNOWY_PLAINS})
            .add(new ResourceKey[]{Biomes.ICE_SPIKES})
            .add(new ResourceKey[]{Biomes.FROZEN_PEAKS})
            .add(new ResourceKey[]{Biomes.JAGGED_PEAKS})
            .add(new ResourceKey[]{Biomes.SNOWY_SLOPES})
            .add(new ResourceKey[]{Biomes.FROZEN_OCEAN})
            .add(new ResourceKey[]{Biomes.DEEP_FROZEN_OCEAN})
            .add(new ResourceKey[]{Biomes.GROVE})
            .add(new ResourceKey[]{Biomes.DEEP_DARK})
            .add(new ResourceKey[]{Biomes.FROZEN_RIVER})
            .add(new ResourceKey[]{Biomes.SNOWY_TAIGA})
            .add(new ResourceKey[]{Biomes.SNOWY_BEACH})
            .addTag(BiomeTags.IS_END);
        this.tag(BiomeTags.SPAWNS_WARM_VARIANT_FROGS)
            .add(new ResourceKey[]{Biomes.DESERT})
            .add(new ResourceKey[]{Biomes.WARM_OCEAN})
            .addTag(BiomeTags.IS_JUNGLE)
            .addTag(BiomeTags.IS_SAVANNA)
            .addTag(BiomeTags.IS_NETHER)
            .addTag(BiomeTags.IS_BADLANDS)
            .add(new ResourceKey[]{Biomes.MANGROVE_SWAMP});
        this.tag(BiomeTags.ONLY_ALLOWS_SNOW_AND_GOLD_RABBITS).add(new ResourceKey[]{Biomes.DESERT});
        this.tag(BiomeTags.REDUCED_WATER_AMBIENT_SPAWNS).addTag(BiomeTags.IS_RIVER);
        this.tag(BiomeTags.ALLOWS_TROPICAL_FISH_SPAWNS_AT_ANY_HEIGHT).add(new ResourceKey[]{Biomes.LUSH_CAVES});
        this.tag(BiomeTags.POLAR_BEARS_SPAWN_ON_ALTERNATE_BLOCKS).add(new ResourceKey[]{Biomes.FROZEN_OCEAN}).add(new ResourceKey[]{Biomes.DEEP_FROZEN_OCEAN});
        this.tag(BiomeTags.MORE_FREQUENT_DROWNED_SPAWNS).addTag(BiomeTags.IS_RIVER);
        this.tag(BiomeTags.ALLOWS_SURFACE_SLIME_SPAWNS).add(new ResourceKey[]{Biomes.SWAMP}).add(new ResourceKey[]{Biomes.MANGROVE_SWAMP});
    }
}

