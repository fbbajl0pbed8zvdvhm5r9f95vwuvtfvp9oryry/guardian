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
import net.minecraft.world.gen.surface.ConfiguredSurfaceBuilder;

public class SmallEndIslandsBiome extends Biome {
    public SmallEndIslandsBiome() {
        super(
            new Biome.Builder()
                .setSurfaceBuilder(new ConfiguredSurfaceBuilder<>(DEFAULT_SURFACE_BUILDER, THE_END_SURFACE_BUILDER_CONFIG))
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
        this.addFeature(
            GenerationStep.Decoration.RAW_GENERATION,
            configureFeature(Feature.END_ISLAND, Configuration.NONE, SMALL_END_ISLAND_DECORATOR, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            configureFeature(Feature.END_CITY, new EndCityConfiguration(), NOPE_DECORATOR, DecoratorConfiguration.NONE)
        );
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ENDERMAN, 10, 4, 4));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getSkyColor(float f) {
        return 0;
    }
}

