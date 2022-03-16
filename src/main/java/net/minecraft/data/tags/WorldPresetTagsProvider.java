package net.minecraft.data.tags;

import net.minecraft.data.BuiltinRegistries;
import net.minecraft.data.DataGenerator;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.WorldPresetTags;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

public class WorldPresetTagsProvider extends TagsProvider<WorldPreset> {
    public WorldPresetTagsProvider(DataGenerator dataGenerator) {
        super(dataGenerator, BuiltinRegistries.WORLD_PRESET);
    }

    @Override
    protected void addTags() {
        this.tag(WorldPresetTags.NORMAL)
            .add(new ResourceKey[]{WorldPresets.NORMAL})
            .add(new ResourceKey[]{WorldPresets.FLAT})
            .add(new ResourceKey[]{WorldPresets.LARGE_BIOMES})
            .add(new ResourceKey[]{WorldPresets.AMPLIFIED})
            .add(new ResourceKey[]{WorldPresets.SINGLE_BIOME_SURFACE});
        this.tag(WorldPresetTags.EXTENDED).addTag(WorldPresetTags.NORMAL).add(new ResourceKey[]{WorldPresets.DEBUG});
    }
}

