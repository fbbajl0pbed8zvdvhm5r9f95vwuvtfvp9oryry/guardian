package net.minecraft.data.tags;

import net.minecraft.data.BuiltinRegistries;
import net.minecraft.data.DataGenerator;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.FlatLevelGeneratorPresetTags;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorPreset;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorPresets;

public class FlatLevelGeneratorPresetTagsProvider extends TagsProvider<FlatLevelGeneratorPreset> {
    public FlatLevelGeneratorPresetTagsProvider(DataGenerator dataGenerator) {
        super(dataGenerator, BuiltinRegistries.FLAT_LEVEL_GENERATOR_PRESET);
    }

    @Override
    protected void addTags() {
        this.tag(FlatLevelGeneratorPresetTags.VISIBLE)
            .add(new ResourceKey[]{FlatLevelGeneratorPresets.CLASSIC_FLAT})
            .add(new ResourceKey[]{FlatLevelGeneratorPresets.TUNNELERS_DREAM})
            .add(new ResourceKey[]{FlatLevelGeneratorPresets.WATER_WORLD})
            .add(new ResourceKey[]{FlatLevelGeneratorPresets.OVERWORLD})
            .add(new ResourceKey[]{FlatLevelGeneratorPresets.SNOWY_KINGDOM})
            .add(new ResourceKey[]{FlatLevelGeneratorPresets.BOTTOMLESS_PIT})
            .add(new ResourceKey[]{FlatLevelGeneratorPresets.DESERT})
            .add(new ResourceKey[]{FlatLevelGeneratorPresets.REDSTONE_READY})
            .add(new ResourceKey[]{FlatLevelGeneratorPresets.THE_VOID});
    }
}

