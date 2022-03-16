package net.minecraft.data.server;

import net.minecraft.data.DataGenerator;
import net.minecraft.tag.ConfiguredStructureFeatureTags;
import net.minecraft.util.registry.BuiltinRegistries;
import net.minecraft.util.registry.RegistryKey;
import net.minecraft.world.gen.feature.ConfiguredStructureFeatureKeys;
import net.minecraft.world.gen.feature.StructureFeature;

public class ConfiguredStructureFeatureTagProvider extends AbstractTagProvider<StructureFeature> {
    public ConfiguredStructureFeatureTagProvider(DataGenerator dataGenerator) {
        super(dataGenerator, BuiltinRegistries.CONFIGURED_STRUCTURE_FEATURE);
    }

    @Override
    protected void configure() {
        this.getOrCreateTagBuilder(ConfiguredStructureFeatureTags.VILLAGE)
            .add(new RegistryKey[]{ConfiguredStructureFeatureKeys.VILLAGE_PLAINS})
            .add(new RegistryKey[]{ConfiguredStructureFeatureKeys.VILLAGE_DESERT})
            .add(new RegistryKey[]{ConfiguredStructureFeatureKeys.VILLAGE_SAVANNA})
            .add(new RegistryKey[]{ConfiguredStructureFeatureKeys.VILLAGE_SNOWY})
            .add(new RegistryKey[]{ConfiguredStructureFeatureKeys.VILLAGE_TAIGA});
        this.getOrCreateTagBuilder(ConfiguredStructureFeatureTags.MINESHAFT)
            .add(new RegistryKey[]{ConfiguredStructureFeatureKeys.MINESHAFT})
            .add(new RegistryKey[]{ConfiguredStructureFeatureKeys.MINESHAFT_MESA});
        this.getOrCreateTagBuilder(ConfiguredStructureFeatureTags.OCEAN_RUIN)
            .add(new RegistryKey[]{ConfiguredStructureFeatureKeys.OCEAN_RUIN_COLD})
            .add(new RegistryKey[]{ConfiguredStructureFeatureKeys.OCEAN_RUIN_WARM});
        this.getOrCreateTagBuilder(ConfiguredStructureFeatureTags.SHIPWRECK)
            .add(new RegistryKey[]{ConfiguredStructureFeatureKeys.SHIPWRECK})
            .add(new RegistryKey[]{ConfiguredStructureFeatureKeys.SHIPWRECK_BEACHED});
        this.getOrCreateTagBuilder(ConfiguredStructureFeatureTags.RUINED_PORTAL)
            .add(new RegistryKey[]{ConfiguredStructureFeatureKeys.RUINED_PORTAL_DESERT})
            .add(new RegistryKey[]{ConfiguredStructureFeatureKeys.RUINED_PORTAL_JUNGLE})
            .add(new RegistryKey[]{ConfiguredStructureFeatureKeys.RUINED_PORTAL_MOUNTAIN})
            .add(new RegistryKey[]{ConfiguredStructureFeatureKeys.RUINED_PORTAL_NETHER})
            .add(new RegistryKey[]{ConfiguredStructureFeatureKeys.RUINED_PORTAL_OCEAN})
            .add(new RegistryKey[]{ConfiguredStructureFeatureKeys.RUINED_PORTAL})
            .add(new RegistryKey[]{ConfiguredStructureFeatureKeys.RUINED_PORTAL_SWAMP});
        this.getOrCreateTagBuilder(ConfiguredStructureFeatureTags.CATS_SPAWN_IN).add(new RegistryKey[]{ConfiguredStructureFeatureKeys.SWAMP_HUT});
        this.getOrCreateTagBuilder(ConfiguredStructureFeatureTags.CATS_SPAWN_AS_BLACK).add(new RegistryKey[]{ConfiguredStructureFeatureKeys.SWAMP_HUT});
        this.getOrCreateTagBuilder(ConfiguredStructureFeatureTags.EYE_OF_ENDER_LOCATED).add(new RegistryKey[]{ConfiguredStructureFeatureKeys.STRONGHOLD});
        this.getOrCreateTagBuilder(ConfiguredStructureFeatureTags.DOLPHIN_LOCATED)
            .addTag(ConfiguredStructureFeatureTags.OCEAN_RUIN)
            .addTag(ConfiguredStructureFeatureTags.SHIPWRECK);
        this.getOrCreateTagBuilder(ConfiguredStructureFeatureTags.ON_WOODLAND_EXPLORER_MAPS).add(new RegistryKey[]{ConfiguredStructureFeatureKeys.MANSION});
        this.getOrCreateTagBuilder(ConfiguredStructureFeatureTags.ON_OCEAN_EXPLORER_MAPS).add(new RegistryKey[]{ConfiguredStructureFeatureKeys.MONUMENT});
        this.getOrCreateTagBuilder(ConfiguredStructureFeatureTags.ON_TREASURE_MAPS).add(new RegistryKey[]{ConfiguredStructureFeatureKeys.BURIED_TREASURE});
    }
}

