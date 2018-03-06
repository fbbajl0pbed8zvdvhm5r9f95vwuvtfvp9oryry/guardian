package net.minecraft.world.biome;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.decorator.DecoratorConfiguration;

public final class TheEndBiome extends Biome {
    public TheEndBiome() {
        this.surfaceBuilder = NOPE_SURFACE_BUILDER;
        this.precipitation = Biome.Precipitation.NONE;
        this.biomeCategory = Biome.BiomeCategory.END;
        this.name = "The End";
        this.depth = 0.1F;
        this.scale = 0.2F;
        this.temperature = 0.5F;
        this.downfall = 0.5F;
        this.waterColor = 16777215;
        this.waterFogColor = 329011;
        this.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            configureFeature(Feature.END_PILLAR, Configuration.NONE, END_ISLAND_DECORATOR, DecoratorConfiguration.NONE)
        );
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ENDERMAN, 10, 4, 4));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getSkyColor(float f) {
        return 0;
    }
}

