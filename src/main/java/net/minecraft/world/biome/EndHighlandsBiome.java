package net.minecraft.world.biome;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.decorator.DecoratorConfiguration;
import net.minecraft.world.gen.structure.EndCityConfiguration;

public class EndHighlandsBiome extends Biome {
    public EndHighlandsBiome() {
        this.surfaceBuilder = NOPE_SURFACE_BUILDER;
        this.precipitation = Biome.Precipitation.NONE;
        this.biomeCategory = Biome.BiomeCategory.END;
        this.name = "The End - High island";
        this.depth = 0.1F;
        this.scale = 0.2F;
        this.temperature = 0.5F;
        this.downfall = 0.5F;
        this.waterColor = 16777215;
        this.waterFogColor = 329011;
        this.addStructure(Feature.END_CITY, new EndCityConfiguration());
        this.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            configureFeature(Feature.END_GATEWAY, Configuration.NONE, END_GATEWAY_DECORATOR, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            configureFeature(Feature.END_CITY, new EndCityConfiguration(), NOPE_DECORATOR, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(Feature.CHORUS_PLANT, Configuration.NONE, CHORUS_PLANT_DECORATOR, DecoratorConfiguration.NONE)
        );
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ENDERMAN, 10, 4, 4));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getSkyColor(float f) {
        return 0;
    }
}

