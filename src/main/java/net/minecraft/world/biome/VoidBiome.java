package net.minecraft.world.biome;

import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.decorator.DecoratorConfiguration;
import net.minecraft.world.gen.surface.ConfiguredSurfaceBuilder;

public final class VoidBiome extends Biome {
    public VoidBiome() {
        super(
            new Biome.Builder()
                .setSurfaceBuilder(new ConfiguredSurfaceBuilder<>(NOPE_SURFACE_BUILDER, EMPTY_SURFACE_BUILDER_CONFIG))
                .setPrecipitation(Biome.Precipitation.NONE)
                .setBiomeCategory(Biome.BiomeCategory.NONE)
                .setDepth(0.1F)
                .setScale(0.2F)
                .setTemperature(0.5F)
                .setDownfall(0.5F)
                .setWaterColor(4159204)
                .setWaterFogColor(329011)
                .setParent(null)
        );
        this.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            configureFeature(Feature.VOID_START_PLATFORM, Configuration.NONE, NOPE_DECORATOR, DecoratorConfiguration.NONE)
        );
    }

    @Override
    public boolean isValidSpawnBiome() {
        return true;
    }
}

