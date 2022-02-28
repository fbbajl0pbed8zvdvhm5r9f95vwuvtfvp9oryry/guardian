package net.minecraft.data.tags;

import net.minecraft.data.BuiltinRegistries;
import net.minecraft.data.DataGenerator;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ConfiguredStructureTags;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;

public class ConfiguredStructureTagsProvider extends TagsProvider<ConfiguredStructureFeature<?, ?>> {
    public ConfiguredStructureTagsProvider(DataGenerator generator) {
        super(generator, BuiltinRegistries.CONFIGURED_STRUCTURE_FEATURE);
    }

    @Override
    protected void addTags() {
        this.tag(ConfiguredStructureTags.VILLAGE)
            .add(new ResourceKey[]{BuiltinStructures.VILLAGE_PLAINS})
            .add(new ResourceKey[]{BuiltinStructures.VILLAGE_DESERT})
            .add(new ResourceKey[]{BuiltinStructures.VILLAGE_SAVANNA})
            .add(new ResourceKey[]{BuiltinStructures.VILLAGE_SNOWY})
            .add(new ResourceKey[]{BuiltinStructures.VILLAGE_TAIGA});
        this.tag(ConfiguredStructureTags.MINESHAFT)
            .add(new ResourceKey[]{BuiltinStructures.MINESHAFT})
            .add(new ResourceKey[]{BuiltinStructures.MINESHAFT_MESA});
        this.tag(ConfiguredStructureTags.OCEAN_RUIN)
            .add(new ResourceKey[]{BuiltinStructures.OCEAN_RUIN_COLD})
            .add(new ResourceKey[]{BuiltinStructures.OCEAN_RUIN_WARM});
        this.tag(ConfiguredStructureTags.SHIPWRECK)
            .add(new ResourceKey[]{BuiltinStructures.SHIPWRECK})
            .add(new ResourceKey[]{BuiltinStructures.SHIPWRECK_BEACHED});
        this.tag(ConfiguredStructureTags.RUINED_PORTAL)
            .add(new ResourceKey[]{BuiltinStructures.RUINED_PORTAL_DESERT})
            .add(new ResourceKey[]{BuiltinStructures.RUINED_PORTAL_JUNGLE})
            .add(new ResourceKey[]{BuiltinStructures.RUINED_PORTAL_MOUNTAIN})
            .add(new ResourceKey[]{BuiltinStructures.RUINED_PORTAL_NETHER})
            .add(new ResourceKey[]{BuiltinStructures.RUINED_PORTAL_OCEAN})
            .add(new ResourceKey[]{BuiltinStructures.RUINED_PORTAL_STANDARD})
            .add(new ResourceKey[]{BuiltinStructures.RUINED_PORTAL_SWAMP});
        this.tag(ConfiguredStructureTags.EYE_OF_ENDER_LOCATED).add(new ResourceKey[]{BuiltinStructures.STRONGHOLD});
        this.tag(ConfiguredStructureTags.DOLPHIN_LOCATED).addTag(ConfiguredStructureTags.OCEAN_RUIN).addTag(ConfiguredStructureTags.SHIPWRECK);
        this.tag(ConfiguredStructureTags.ON_WOODLAND_EXPLORER_MAPS).add(new ResourceKey[]{BuiltinStructures.WOODLAND_MANSION});
        this.tag(ConfiguredStructureTags.ON_OCEAN_EXPLORER_MAPS).add(new ResourceKey[]{BuiltinStructures.OCEAN_MONUMENT});
        this.tag(ConfiguredStructureTags.ON_TREASURE_MAPS).add(new ResourceKey[]{BuiltinStructures.BURIED_TREASURE});
    }

    /**
     * Gets a name for this provider, to use in logging.
     */
    @Override
    public String getName() {
        return "Configured Structure Feature Tags";
    }
}

