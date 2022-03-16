package net.minecraft.data.server;

import net.minecraft.data.DataGenerator;
import net.minecraft.tag.WorldPresetTags;
import net.minecraft.util.registry.BuiltinRegistries;
import net.minecraft.util.registry.RegistryKey;
import net.minecraft.world.gen.WorldPreset;
import net.minecraft.world.gen.WorldPresets;

public class WorldPresetTagProvider extends AbstractTagProvider<WorldPreset> {
    public WorldPresetTagProvider(DataGenerator dataGenerator) {
        super(dataGenerator, BuiltinRegistries.WORLD_PRESET);
    }

    @Override
    protected void configure() {
        this.getOrCreateTagBuilder(WorldPresetTags.NORMAL)
            .add(new RegistryKey[]{WorldPresets.DEFAULT})
            .add(new RegistryKey[]{WorldPresets.FLAT})
            .add(new RegistryKey[]{WorldPresets.LARGE_BIOMES})
            .add(new RegistryKey[]{WorldPresets.AMPLIFIED})
            .add(new RegistryKey[]{WorldPresets.SINGLE_BIOME_SURFACE});
        this.getOrCreateTagBuilder(WorldPresetTags.EXTENDED).addTag(WorldPresetTags.NORMAL).add(new RegistryKey[]{WorldPresets.DEBUG_ALL_BLOCK_STATES});
    }
}

