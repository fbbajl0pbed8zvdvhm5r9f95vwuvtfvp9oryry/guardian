package net.minecraft.data.tags;

import net.minecraft.data.BuiltinRegistries;
import net.minecraft.data.DataGenerator;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.Structure;

public class StructureTagsProvider extends TagsProvider<Structure> {
    public StructureTagsProvider(DataGenerator dataGenerator) {
        super(dataGenerator, BuiltinRegistries.STRUCTURES);
    }

    @Override
    protected void addTags() {
        this.tag(StructureTags.VILLAGE)
            .add(new ResourceKey[]{BuiltinStructures.VILLAGE_PLAINS})
            .add(new ResourceKey[]{BuiltinStructures.VILLAGE_DESERT})
            .add(new ResourceKey[]{BuiltinStructures.VILLAGE_SAVANNA})
            .add(new ResourceKey[]{BuiltinStructures.VILLAGE_SNOWY})
            .add(new ResourceKey[]{BuiltinStructures.VILLAGE_TAIGA});
        this.tag(StructureTags.MINESHAFT).add(new ResourceKey[]{BuiltinStructures.MINESHAFT}).add(new ResourceKey[]{BuiltinStructures.MINESHAFT_MESA});
        this.tag(StructureTags.OCEAN_RUIN).add(new ResourceKey[]{BuiltinStructures.OCEAN_RUIN_COLD}).add(new ResourceKey[]{BuiltinStructures.OCEAN_RUIN_WARM});
        this.tag(StructureTags.SHIPWRECK).add(new ResourceKey[]{BuiltinStructures.SHIPWRECK}).add(new ResourceKey[]{BuiltinStructures.SHIPWRECK_BEACHED});
        this.tag(StructureTags.RUINED_PORTAL)
            .add(new ResourceKey[]{BuiltinStructures.RUINED_PORTAL_DESERT})
            .add(new ResourceKey[]{BuiltinStructures.RUINED_PORTAL_JUNGLE})
            .add(new ResourceKey[]{BuiltinStructures.RUINED_PORTAL_MOUNTAIN})
            .add(new ResourceKey[]{BuiltinStructures.RUINED_PORTAL_NETHER})
            .add(new ResourceKey[]{BuiltinStructures.RUINED_PORTAL_OCEAN})
            .add(new ResourceKey[]{BuiltinStructures.RUINED_PORTAL_STANDARD})
            .add(new ResourceKey[]{BuiltinStructures.RUINED_PORTAL_SWAMP});
        this.tag(StructureTags.CATS_SPAWN_IN).add(new ResourceKey[]{BuiltinStructures.SWAMP_HUT});
        this.tag(StructureTags.CATS_SPAWN_AS_BLACK).add(new ResourceKey[]{BuiltinStructures.SWAMP_HUT});
        this.tag(StructureTags.EYE_OF_ENDER_LOCATED).add(new ResourceKey[]{BuiltinStructures.STRONGHOLD});
        this.tag(StructureTags.DOLPHIN_LOCATED).addTag(StructureTags.OCEAN_RUIN).addTag(StructureTags.SHIPWRECK);
        this.tag(StructureTags.ON_WOODLAND_EXPLORER_MAPS).add(new ResourceKey[]{BuiltinStructures.WOODLAND_MANSION});
        this.tag(StructureTags.ON_OCEAN_EXPLORER_MAPS).add(new ResourceKey[]{BuiltinStructures.OCEAN_MONUMENT});
        this.tag(StructureTags.ON_TREASURE_MAPS).add(new ResourceKey[]{BuiltinStructures.BURIED_TREASURE});
    }
}

