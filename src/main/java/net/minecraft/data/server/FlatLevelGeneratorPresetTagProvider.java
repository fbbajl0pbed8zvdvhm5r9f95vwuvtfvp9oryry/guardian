package net.minecraft.data.server;

import net.minecraft.data.DataGenerator;
import net.minecraft.tag.FlatLevelGeneratorPresetTags;
import net.minecraft.util.registry.BuiltinRegistries;
import net.minecraft.util.registry.RegistryKey;
import net.minecraft.world.gen.FlatLevelGeneratorPreset;
import net.minecraft.world.gen.FlatLevelGeneratorPresets;

public class FlatLevelGeneratorPresetTagProvider extends AbstractTagProvider<FlatLevelGeneratorPreset> {
    public FlatLevelGeneratorPresetTagProvider(DataGenerator dataGenerator) {
        super(dataGenerator, BuiltinRegistries.FLAT_LEVEL_GENERATOR_PRESET);
    }

    @Override
    protected void configure() {
        this.getOrCreateTagBuilder(FlatLevelGeneratorPresetTags.VISIBLE)
            .add(new RegistryKey[]{FlatLevelGeneratorPresets.CLASSIC_FLAT})
            .add(new RegistryKey[]{FlatLevelGeneratorPresets.TUNNELERS_DREAM})
            .add(new RegistryKey[]{FlatLevelGeneratorPresets.WATER_WORLD})
            .add(new RegistryKey[]{FlatLevelGeneratorPresets.OVERWORLD})
            .add(new RegistryKey[]{FlatLevelGeneratorPresets.SNOWY_KINGDOM})
            .add(new RegistryKey[]{FlatLevelGeneratorPresets.BOTTOMLESS_PIT})
            .add(new RegistryKey[]{FlatLevelGeneratorPresets.DESERT})
            .add(new RegistryKey[]{FlatLevelGeneratorPresets.REDSTONE_READY})
            .add(new RegistryKey[]{FlatLevelGeneratorPresets.THE_VOID});
    }
}

