package net.minecraft.data.server;

import net.minecraft.data.DataGenerator;
import net.minecraft.tag.ConfiguredStructureFeatureTags;
import net.minecraft.util.registry.BuiltinRegistries;
import net.minecraft.util.registry.RegistryKey;
import net.minecraft.world.gen.structure.StructureType;
import net.minecraft.world.gen.structure.StructureTypeKeys;

public class ConfiguredStructureFeatureTagProvider extends AbstractTagProvider<StructureType> {
    public ConfiguredStructureFeatureTagProvider(DataGenerator dataGenerator) {
        super(dataGenerator, BuiltinRegistries.STRUCTURE);
    }

    @Override
    protected void configure() {
        this.getOrCreateTagBuilder(ConfiguredStructureFeatureTags.VILLAGE)
            .add(new RegistryKey[]{StructureTypeKeys.VILLAGE_PLAINS})
            .add(new RegistryKey[]{StructureTypeKeys.VILLAGE_DESERT})
            .add(new RegistryKey[]{StructureTypeKeys.VILLAGE_SAVANNA})
            .add(new RegistryKey[]{StructureTypeKeys.VILLAGE_SNOWY})
            .add(new RegistryKey[]{StructureTypeKeys.VILLAGE_TAIGA});
        this.getOrCreateTagBuilder(ConfiguredStructureFeatureTags.MINESHAFT)
            .add(new RegistryKey[]{StructureTypeKeys.MINESHAFT})
            .add(new RegistryKey[]{StructureTypeKeys.MINESHAFT_MESA});
        this.getOrCreateTagBuilder(ConfiguredStructureFeatureTags.OCEAN_RUIN)
            .add(new RegistryKey[]{StructureTypeKeys.OCEAN_RUIN_COLD})
            .add(new RegistryKey[]{StructureTypeKeys.OCEAN_RUIN_WARM});
        this.getOrCreateTagBuilder(ConfiguredStructureFeatureTags.SHIPWRECK)
            .add(new RegistryKey[]{StructureTypeKeys.SHIPWRECK})
            .add(new RegistryKey[]{StructureTypeKeys.SHIPWRECK_BEACHED});
        this.getOrCreateTagBuilder(ConfiguredStructureFeatureTags.RUINED_PORTAL)
            .add(new RegistryKey[]{StructureTypeKeys.RUINED_PORTAL_DESERT})
            .add(new RegistryKey[]{StructureTypeKeys.RUINED_PORTAL_JUNGLE})
            .add(new RegistryKey[]{StructureTypeKeys.RUINED_PORTAL_MOUNTAIN})
            .add(new RegistryKey[]{StructureTypeKeys.RUINED_PORTAL_NETHER})
            .add(new RegistryKey[]{StructureTypeKeys.RUINED_PORTAL_OCEAN})
            .add(new RegistryKey[]{StructureTypeKeys.RUINED_PORTAL})
            .add(new RegistryKey[]{StructureTypeKeys.RUINED_PORTAL_SWAMP});
        this.getOrCreateTagBuilder(ConfiguredStructureFeatureTags.CATS_SPAWN_IN).add(new RegistryKey[]{StructureTypeKeys.SWAMP_HUT});
        this.getOrCreateTagBuilder(ConfiguredStructureFeatureTags.CATS_SPAWN_AS_BLACK).add(new RegistryKey[]{StructureTypeKeys.SWAMP_HUT});
        this.getOrCreateTagBuilder(ConfiguredStructureFeatureTags.EYE_OF_ENDER_LOCATED).add(new RegistryKey[]{StructureTypeKeys.STRONGHOLD});
        this.getOrCreateTagBuilder(ConfiguredStructureFeatureTags.DOLPHIN_LOCATED)
            .addTag(ConfiguredStructureFeatureTags.OCEAN_RUIN)
            .addTag(ConfiguredStructureFeatureTags.SHIPWRECK);
        this.getOrCreateTagBuilder(ConfiguredStructureFeatureTags.ON_WOODLAND_EXPLORER_MAPS).add(new RegistryKey[]{StructureTypeKeys.MANSION});
        this.getOrCreateTagBuilder(ConfiguredStructureFeatureTags.ON_OCEAN_EXPLORER_MAPS).add(new RegistryKey[]{StructureTypeKeys.MONUMENT});
        this.getOrCreateTagBuilder(ConfiguredStructureFeatureTags.ON_TREASURE_MAPS).add(new RegistryKey[]{StructureTypeKeys.BURIED_TREASURE});
    }
}

