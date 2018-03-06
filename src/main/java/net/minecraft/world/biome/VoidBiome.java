package net.minecraft.world.biome;

import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.decorator.DecoratorConfiguration;

public final class VoidBiome extends Biome {
    public VoidBiome() {
        this.precipitation = Biome.Precipitation.NONE;
        this.name = "The Void";
        this.depth = 0.1F;
        this.scale = 0.2F;
        this.temperature = 0.5F;
        this.downfall = 0.5F;
        this.waterColor = 16777215;
        this.waterFogColor = 329011;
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

