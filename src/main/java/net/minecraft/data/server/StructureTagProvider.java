package net.minecraft.data.server;

import net.minecraft.data.DataGenerator;
import net.minecraft.tag.StructureTags;
import net.minecraft.util.registry.BuiltinRegistries;
import net.minecraft.util.registry.RegistryKey;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureKeys;

public class StructureTagProvider extends AbstractTagProvider<Structure> {
    public StructureTagProvider(DataGenerator dataGenerator) {
        super(dataGenerator, BuiltinRegistries.STRUCTURE);
    }

    @Override
    protected void configure() {
        this.getOrCreateTagBuilder(StructureTags.VILLAGE)
            .add(new RegistryKey[]{StructureKeys.VILLAGE_PLAINS})
            .add(new RegistryKey[]{StructureKeys.VILLAGE_DESERT})
            .add(new RegistryKey[]{StructureKeys.VILLAGE_SAVANNA})
            .add(new RegistryKey[]{StructureKeys.VILLAGE_SNOWY})
            .add(new RegistryKey[]{StructureKeys.VILLAGE_TAIGA});
        this.getOrCreateTagBuilder(StructureTags.MINESHAFT)
            .add(new RegistryKey[]{StructureKeys.MINESHAFT})
            .add(new RegistryKey[]{StructureKeys.MINESHAFT_MESA});
        this.getOrCreateTagBuilder(StructureTags.OCEAN_RUIN)
            .add(new RegistryKey[]{StructureKeys.OCEAN_RUIN_COLD})
            .add(new RegistryKey[]{StructureKeys.OCEAN_RUIN_WARM});
        this.getOrCreateTagBuilder(StructureTags.SHIPWRECK)
            .add(new RegistryKey[]{StructureKeys.SHIPWRECK})
            .add(new RegistryKey[]{StructureKeys.SHIPWRECK_BEACHED});
        this.getOrCreateTagBuilder(StructureTags.RUINED_PORTAL)
            .add(new RegistryKey[]{StructureKeys.RUINED_PORTAL_DESERT})
            .add(new RegistryKey[]{StructureKeys.RUINED_PORTAL_JUNGLE})
            .add(new RegistryKey[]{StructureKeys.RUINED_PORTAL_MOUNTAIN})
            .add(new RegistryKey[]{StructureKeys.RUINED_PORTAL_NETHER})
            .add(new RegistryKey[]{StructureKeys.RUINED_PORTAL_OCEAN})
            .add(new RegistryKey[]{StructureKeys.RUINED_PORTAL})
            .add(new RegistryKey[]{StructureKeys.RUINED_PORTAL_SWAMP});
        this.getOrCreateTagBuilder(StructureTags.CATS_SPAWN_IN).add(new RegistryKey[]{StructureKeys.SWAMP_HUT});
        this.getOrCreateTagBuilder(StructureTags.CATS_SPAWN_AS_BLACK).add(new RegistryKey[]{StructureKeys.SWAMP_HUT});
        this.getOrCreateTagBuilder(StructureTags.EYE_OF_ENDER_LOCATED).add(new RegistryKey[]{StructureKeys.STRONGHOLD});
        this.getOrCreateTagBuilder(StructureTags.DOLPHIN_LOCATED).addTag(StructureTags.OCEAN_RUIN).addTag(StructureTags.SHIPWRECK);
        this.getOrCreateTagBuilder(StructureTags.ON_WOODLAND_EXPLORER_MAPS).add(new RegistryKey[]{StructureKeys.MANSION});
        this.getOrCreateTagBuilder(StructureTags.ON_OCEAN_EXPLORER_MAPS).add(new RegistryKey[]{StructureKeys.MONUMENT});
        this.getOrCreateTagBuilder(StructureTags.ON_TREASURE_MAPS).add(new RegistryKey[]{StructureKeys.BURIED_TREASURE});
    }
}

