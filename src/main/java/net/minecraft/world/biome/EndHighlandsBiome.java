package net.minecraft.world.biome;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.world.dimension.TheEndDimension;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.EndGatewayConfiguration;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.decorator.DecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.FeatureDecorator;
import net.minecraft.world.gen.surface.SurfaceBuilder;

public class EndHighlandsBiome extends Biome {
    public EndHighlandsBiome() {
        super(
            new Biome.Builder()
                .m_93942393(SurfaceBuilder.DEFAULT, SurfaceBuilder.f_47003008)
                .setPrecipitation(Biome.Precipitation.NONE)
                .setBiomeCategory(Biome.BiomeCategory.END)
                .setDepth(0.1F)
                .setScale(0.2F)
                .setTemperature(0.5F)
                .setDownfall(0.5F)
                .setWaterColor(4159204)
                .setWaterFogColor(329011)
                .setParent(null)
        );
        this.addStructure(Feature.END_CITY, Configuration.NONE);
        this.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            configureFeature(
                Feature.END_GATEWAY,
                EndGatewayConfiguration.m_33352695(TheEndDimension.SPAWN_POINT, true),
                FeatureDecorator.END_GATEWAY,
                DecoratorConfiguration.NONE
            )
        );
        this.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            configureFeature(Feature.END_CITY, Configuration.NONE, FeatureDecorator.NOPE, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(Feature.CHORUS_PLANT, Configuration.NONE, FeatureDecorator.CHORUS_PLANT, DecoratorConfiguration.NONE)
        );
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ENDERMAN, 10, 4, 4));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getSkyColor(float f) {
        return 0;
    }
}

