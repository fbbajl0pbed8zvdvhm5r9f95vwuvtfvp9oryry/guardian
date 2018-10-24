package net.minecraft.world.biome;

import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.decorator.DecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.FeatureDecorator;
import net.minecraft.world.gen.surface.SurfaceBuilder;

public final class VoidBiome extends Biome {
    public VoidBiome() {
        super(
            new Biome.Builder()
                .m_6265081(SurfaceBuilder.f_6288549, SurfaceBuilder.f_1943709)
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
            GenerationStep.Decoration.TOP_LAYER_MODIFICATION,
            configureFeature(Feature.VOID_START_PLATFORM, Configuration.NONE, FeatureDecorator.f_7270920, DecoratorConfiguration.NONE)
        );
    }
}

