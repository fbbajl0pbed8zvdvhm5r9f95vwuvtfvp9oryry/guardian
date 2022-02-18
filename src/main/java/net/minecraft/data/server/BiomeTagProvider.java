package net.minecraft.data.server;

import net.minecraft.data.DataGenerator;
import net.minecraft.tag.BiomeTags;
import net.minecraft.util.registry.BuiltinRegistries;
import net.minecraft.util.registry.RegistryKey;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeKeys;

public class BiomeTagProvider extends AbstractTagProvider<Biome> {
    public BiomeTagProvider(DataGenerator root) {
        super(root, BuiltinRegistries.BIOME);
    }

    @Override
    protected void configure() {
        this.getOrCreateTagBuilder(BiomeTags.IS_DEEP_OCEAN)
            .add(new RegistryKey[]{BiomeKeys.DEEP_FROZEN_OCEAN})
            .add(new RegistryKey[]{BiomeKeys.DEEP_COLD_OCEAN})
            .add(new RegistryKey[]{BiomeKeys.DEEP_OCEAN})
            .add(new RegistryKey[]{BiomeKeys.DEEP_LUKEWARM_OCEAN});
        this.getOrCreateTagBuilder(BiomeTags.IS_OCEAN)
            .addTag(BiomeTags.IS_DEEP_OCEAN)
            .add(new RegistryKey[]{BiomeKeys.FROZEN_OCEAN})
            .add(new RegistryKey[]{BiomeKeys.OCEAN})
            .add(new RegistryKey[]{BiomeKeys.COLD_OCEAN})
            .add(new RegistryKey[]{BiomeKeys.LUKEWARM_OCEAN})
            .add(new RegistryKey[]{BiomeKeys.WARM_OCEAN});
        this.getOrCreateTagBuilder(BiomeTags.IS_BEACH).add(new RegistryKey[]{BiomeKeys.BEACH}).add(new RegistryKey[]{BiomeKeys.SNOWY_BEACH});
        this.getOrCreateTagBuilder(BiomeTags.IS_RIVER).add(new RegistryKey[]{BiomeKeys.RIVER}).add(new RegistryKey[]{BiomeKeys.FROZEN_RIVER});
        this.getOrCreateTagBuilder(BiomeTags.IS_MOUNTAIN)
            .add(new RegistryKey[]{BiomeKeys.MEADOW})
            .add(new RegistryKey[]{BiomeKeys.FROZEN_PEAKS})
            .add(new RegistryKey[]{BiomeKeys.JAGGED_PEAKS})
            .add(new RegistryKey[]{BiomeKeys.STONY_PEAKS})
            .add(new RegistryKey[]{BiomeKeys.SNOWY_SLOPES});
        this.getOrCreateTagBuilder(BiomeTags.IS_BADLANDS)
            .add(new RegistryKey[]{BiomeKeys.BADLANDS})
            .add(new RegistryKey[]{BiomeKeys.ERODED_BADLANDS})
            .add(new RegistryKey[]{BiomeKeys.WOODED_BADLANDS});
        this.getOrCreateTagBuilder(BiomeTags.IS_HILL)
            .add(new RegistryKey[]{BiomeKeys.WINDSWEPT_HILLS})
            .add(new RegistryKey[]{BiomeKeys.WINDSWEPT_FOREST})
            .add(new RegistryKey[]{BiomeKeys.WINDSWEPT_GRAVELLY_HILLS});
        this.getOrCreateTagBuilder(BiomeTags.IS_TAIGA)
            .add(new RegistryKey[]{BiomeKeys.TAIGA})
            .add(new RegistryKey[]{BiomeKeys.SNOWY_TAIGA})
            .add(new RegistryKey[]{BiomeKeys.OLD_GROWTH_PINE_TAIGA})
            .add(new RegistryKey[]{BiomeKeys.OLD_GROWTH_SPRUCE_TAIGA});
        this.getOrCreateTagBuilder(BiomeTags.IS_JUNGLE)
            .add(new RegistryKey[]{BiomeKeys.BAMBOO_JUNGLE})
            .add(new RegistryKey[]{BiomeKeys.JUNGLE})
            .add(new RegistryKey[]{BiomeKeys.SPARSE_JUNGLE});
        this.getOrCreateTagBuilder(BiomeTags.IS_FOREST)
            .add(new RegistryKey[]{BiomeKeys.FOREST})
            .add(new RegistryKey[]{BiomeKeys.FLOWER_FOREST})
            .add(new RegistryKey[]{BiomeKeys.BIRCH_FOREST})
            .add(new RegistryKey[]{BiomeKeys.OLD_GROWTH_BIRCH_FOREST})
            .add(new RegistryKey[]{BiomeKeys.DARK_FOREST})
            .add(new RegistryKey[]{BiomeKeys.GROVE});
        this.getOrCreateTagBuilder(BiomeTags.IS_NETHER)
            .add(new RegistryKey[]{BiomeKeys.NETHER_WASTES})
            .add(new RegistryKey[]{BiomeKeys.BASALT_DELTAS})
            .add(new RegistryKey[]{BiomeKeys.SOUL_SAND_VALLEY})
            .add(new RegistryKey[]{BiomeKeys.CRIMSON_FOREST})
            .add(new RegistryKey[]{BiomeKeys.WARPED_FOREST});
        this.getOrCreateTagBuilder(BiomeTags.BURIED_TREASURE_HAS_STRUCTURE).addTag(BiomeTags.IS_BEACH);
        this.getOrCreateTagBuilder(BiomeTags.DESERT_PYRAMID_HAS_STRUCTURE).add(new RegistryKey[]{BiomeKeys.DESERT});
        this.getOrCreateTagBuilder(BiomeTags.IGLOO_HAS_STRUCTURE)
            .add(new RegistryKey[]{BiomeKeys.SNOWY_TAIGA})
            .add(new RegistryKey[]{BiomeKeys.SNOWY_PLAINS})
            .add(new RegistryKey[]{BiomeKeys.SNOWY_SLOPES});
        this.getOrCreateTagBuilder(BiomeTags.JUNGLE_TEMPLE_HAS_STRUCTURE)
            .add(new RegistryKey[]{BiomeKeys.BAMBOO_JUNGLE})
            .add(new RegistryKey[]{BiomeKeys.JUNGLE});
        this.getOrCreateTagBuilder(BiomeTags.MINESHAFT_HAS_STRUCTURE)
            .addTag(BiomeTags.IS_OCEAN)
            .addTag(BiomeTags.IS_RIVER)
            .addTag(BiomeTags.IS_BEACH)
            .addTag(BiomeTags.IS_MOUNTAIN)
            .addTag(BiomeTags.IS_HILL)
            .addTag(BiomeTags.IS_TAIGA)
            .addTag(BiomeTags.IS_JUNGLE)
            .addTag(BiomeTags.IS_FOREST)
            .add(new RegistryKey[]{BiomeKeys.STONY_SHORE});
        this.getOrCreateTagBuilder(BiomeTags.MINESHAFT_HAS_STRUCTURE)
            .add(new RegistryKey[]{BiomeKeys.MUSHROOM_FIELDS})
            .add(new RegistryKey[]{BiomeKeys.ICE_SPIKES})
            .add(new RegistryKey[]{BiomeKeys.WINDSWEPT_SAVANNA})
            .add(new RegistryKey[]{BiomeKeys.DESERT})
            .add(new RegistryKey[]{BiomeKeys.SAVANNA})
            .add(new RegistryKey[]{BiomeKeys.SNOWY_PLAINS})
            .add(new RegistryKey[]{BiomeKeys.PLAINS})
            .add(new RegistryKey[]{BiomeKeys.SUNFLOWER_PLAINS})
            .add(new RegistryKey[]{BiomeKeys.SWAMP})
            .add(new RegistryKey[]{BiomeKeys.SAVANNA_PLATEAU})
            .add(new RegistryKey[]{BiomeKeys.DRIPSTONE_CAVES})
            .add(new RegistryKey[]{BiomeKeys.LUSH_CAVES});
        this.getOrCreateTagBuilder(BiomeTags.MINESHAFT_MESA_HAS_STRUCTURE).addTag(BiomeTags.IS_BADLANDS);
        this.getOrCreateTagBuilder(BiomeTags.OCEAN_MONUMENT_HAS_STRUCTURE).addTag(BiomeTags.IS_DEEP_OCEAN);
        this.getOrCreateTagBuilder(BiomeTags.OCEAN_RUIN_COLD_HAS_STRUCTURE)
            .add(new RegistryKey[]{BiomeKeys.FROZEN_OCEAN})
            .add(new RegistryKey[]{BiomeKeys.COLD_OCEAN})
            .add(new RegistryKey[]{BiomeKeys.OCEAN})
            .add(new RegistryKey[]{BiomeKeys.DEEP_FROZEN_OCEAN})
            .add(new RegistryKey[]{BiomeKeys.DEEP_COLD_OCEAN})
            .add(new RegistryKey[]{BiomeKeys.DEEP_OCEAN});
        this.getOrCreateTagBuilder(BiomeTags.OCEAN_RUIN_WARM_HAS_STRUCTURE)
            .add(new RegistryKey[]{BiomeKeys.LUKEWARM_OCEAN})
            .add(new RegistryKey[]{BiomeKeys.WARM_OCEAN})
            .add(new RegistryKey[]{BiomeKeys.DEEP_LUKEWARM_OCEAN});
        this.getOrCreateTagBuilder(BiomeTags.PILLAGER_OUTPOST_HAS_STRUCTURE)
            .add(new RegistryKey[]{BiomeKeys.DESERT})
            .add(new RegistryKey[]{BiomeKeys.PLAINS})
            .add(new RegistryKey[]{BiomeKeys.SAVANNA})
            .add(new RegistryKey[]{BiomeKeys.SNOWY_PLAINS})
            .add(new RegistryKey[]{BiomeKeys.TAIGA})
            .addTag(BiomeTags.IS_MOUNTAIN)
            .add(new RegistryKey[]{BiomeKeys.GROVE});
        this.getOrCreateTagBuilder(BiomeTags.RUINED_PORTAL_DESERT_HAS_STRUCTURE).add(new RegistryKey[]{BiomeKeys.DESERT});
        this.getOrCreateTagBuilder(BiomeTags.RUINED_PORTAL_JUNGLE_HAS_STRUCTURE).addTag(BiomeTags.IS_JUNGLE);
        this.getOrCreateTagBuilder(BiomeTags.RUINED_PORTAL_OCEAN_HAS_STRUCTURE).addTag(BiomeTags.IS_OCEAN);
        this.getOrCreateTagBuilder(BiomeTags.RUINED_PORTAL_SWAMP_HAS_STRUCTURE).add(new RegistryKey[]{BiomeKeys.SWAMP});
        this.getOrCreateTagBuilder(BiomeTags.RUINED_PORTAL_MOUNTAIN_HAS_STRUCTURE)
            .addTag(BiomeTags.IS_BADLANDS)
            .addTag(BiomeTags.IS_HILL)
            .add(new RegistryKey[]{BiomeKeys.SAVANNA_PLATEAU})
            .add(new RegistryKey[]{BiomeKeys.WINDSWEPT_SAVANNA})
            .add(new RegistryKey[]{BiomeKeys.STONY_SHORE})
            .addTag(BiomeTags.IS_MOUNTAIN);
        this.getOrCreateTagBuilder(BiomeTags.RUINED_PORTAL_STANDARD_HAS_STRUCTURE)
            .addTag(BiomeTags.IS_BEACH)
            .addTag(BiomeTags.IS_RIVER)
            .addTag(BiomeTags.IS_TAIGA)
            .addTag(BiomeTags.IS_FOREST)
            .add(new RegistryKey[]{BiomeKeys.MUSHROOM_FIELDS})
            .add(new RegistryKey[]{BiomeKeys.ICE_SPIKES})
            .add(new RegistryKey[]{BiomeKeys.DRIPSTONE_CAVES})
            .add(new RegistryKey[]{BiomeKeys.LUSH_CAVES})
            .add(new RegistryKey[]{BiomeKeys.SAVANNA})
            .add(new RegistryKey[]{BiomeKeys.SNOWY_PLAINS})
            .add(new RegistryKey[]{BiomeKeys.PLAINS})
            .add(new RegistryKey[]{BiomeKeys.SUNFLOWER_PLAINS});
        this.getOrCreateTagBuilder(BiomeTags.SHIPWRECK_BEACHED_HAS_STRUCTURE).addTag(BiomeTags.IS_BEACH);
        this.getOrCreateTagBuilder(BiomeTags.SHIPWRECK_HAS_STRUCTURE).addTag(BiomeTags.IS_OCEAN);
        this.getOrCreateTagBuilder(BiomeTags.SWAMP_HUT_HAS_STRUCTURE).add(new RegistryKey[]{BiomeKeys.SWAMP});
        this.getOrCreateTagBuilder(BiomeTags.VILLAGE_DESERT_HAS_STRUCTURE).add(new RegistryKey[]{BiomeKeys.DESERT});
        this.getOrCreateTagBuilder(BiomeTags.VILLAGE_PLAINS_HAS_STRUCTURE).add(new RegistryKey[]{BiomeKeys.PLAINS}).add(new RegistryKey[]{BiomeKeys.MEADOW});
        this.getOrCreateTagBuilder(BiomeTags.VILLAGE_SAVANNA_HAS_STRUCTURE).add(new RegistryKey[]{BiomeKeys.SAVANNA});
        this.getOrCreateTagBuilder(BiomeTags.VILLAGE_SNOWY_HAS_STRUCTURE).add(new RegistryKey[]{BiomeKeys.SNOWY_PLAINS});
        this.getOrCreateTagBuilder(BiomeTags.VILLAGE_TAIGA_HAS_STRUCTURE).add(new RegistryKey[]{BiomeKeys.TAIGA});
        this.getOrCreateTagBuilder(BiomeTags.WOODLAND_MANSION_HAS_STRUCTURE).add(new RegistryKey[]{BiomeKeys.DARK_FOREST});
        this.getOrCreateTagBuilder(BiomeTags.STRONGHOLD_HAS_STRUCTURE)
            .add(new RegistryKey[]{BiomeKeys.THE_VOID})
            .add(new RegistryKey[]{BiomeKeys.PLAINS})
            .add(new RegistryKey[]{BiomeKeys.SUNFLOWER_PLAINS})
            .add(new RegistryKey[]{BiomeKeys.SNOWY_PLAINS})
            .add(new RegistryKey[]{BiomeKeys.ICE_SPIKES})
            .add(new RegistryKey[]{BiomeKeys.DESERT})
            .add(new RegistryKey[]{BiomeKeys.FOREST})
            .add(new RegistryKey[]{BiomeKeys.FLOWER_FOREST})
            .add(new RegistryKey[]{BiomeKeys.BIRCH_FOREST})
            .add(new RegistryKey[]{BiomeKeys.DARK_FOREST})
            .add(new RegistryKey[]{BiomeKeys.OLD_GROWTH_BIRCH_FOREST})
            .add(new RegistryKey[]{BiomeKeys.OLD_GROWTH_PINE_TAIGA})
            .add(new RegistryKey[]{BiomeKeys.OLD_GROWTH_SPRUCE_TAIGA})
            .add(new RegistryKey[]{BiomeKeys.TAIGA})
            .add(new RegistryKey[]{BiomeKeys.SNOWY_TAIGA})
            .add(new RegistryKey[]{BiomeKeys.SAVANNA})
            .add(new RegistryKey[]{BiomeKeys.SAVANNA_PLATEAU})
            .add(new RegistryKey[]{BiomeKeys.WINDSWEPT_HILLS})
            .add(new RegistryKey[]{BiomeKeys.WINDSWEPT_GRAVELLY_HILLS})
            .add(new RegistryKey[]{BiomeKeys.WINDSWEPT_FOREST})
            .add(new RegistryKey[]{BiomeKeys.WINDSWEPT_SAVANNA})
            .add(new RegistryKey[]{BiomeKeys.JUNGLE})
            .add(new RegistryKey[]{BiomeKeys.SPARSE_JUNGLE})
            .add(new RegistryKey[]{BiomeKeys.BAMBOO_JUNGLE})
            .add(new RegistryKey[]{BiomeKeys.BADLANDS})
            .add(new RegistryKey[]{BiomeKeys.ERODED_BADLANDS})
            .add(new RegistryKey[]{BiomeKeys.WOODED_BADLANDS})
            .add(new RegistryKey[]{BiomeKeys.MEADOW})
            .add(new RegistryKey[]{BiomeKeys.GROVE})
            .add(new RegistryKey[]{BiomeKeys.SNOWY_SLOPES})
            .add(new RegistryKey[]{BiomeKeys.FROZEN_PEAKS})
            .add(new RegistryKey[]{BiomeKeys.JAGGED_PEAKS})
            .add(new RegistryKey[]{BiomeKeys.STONY_PEAKS})
            .add(new RegistryKey[]{BiomeKeys.MUSHROOM_FIELDS})
            .add(new RegistryKey[]{BiomeKeys.DRIPSTONE_CAVES})
            .add(new RegistryKey[]{BiomeKeys.LUSH_CAVES});
        this.getOrCreateTagBuilder(BiomeTags.NETHER_FORTRESS_HAS_STRUCTURE).addTag(BiomeTags.IS_NETHER);
        this.getOrCreateTagBuilder(BiomeTags.NETHER_FOSSIL_HAS_STRUCTURE).add(new RegistryKey[]{BiomeKeys.SOUL_SAND_VALLEY});
        this.getOrCreateTagBuilder(BiomeTags.BASTION_REMNANT_HAS_STRUCTURE)
            .add(new RegistryKey[]{BiomeKeys.CRIMSON_FOREST})
            .add(new RegistryKey[]{BiomeKeys.NETHER_WASTES})
            .add(new RegistryKey[]{BiomeKeys.SOUL_SAND_VALLEY})
            .add(new RegistryKey[]{BiomeKeys.WARPED_FOREST});
        this.getOrCreateTagBuilder(BiomeTags.RUINED_PORTAL_NETHER_HAS_STRUCTURE).addTag(BiomeTags.IS_NETHER);
        this.getOrCreateTagBuilder(BiomeTags.END_CITY_HAS_STRUCTURE)
            .add(new RegistryKey[]{BiomeKeys.END_HIGHLANDS})
            .add(new RegistryKey[]{BiomeKeys.END_MIDLANDS});
    }

    @Override
    public String getName() {
        return "Biome Tags";
    }
}

