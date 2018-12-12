package net.minecraft.world.biome;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.unmapped.C_5886288;
import net.minecraft.unmapped.C_7604176;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.SeaPicleConfiguration;
import net.minecraft.world.gen.feature.SimpleRandomSelectorConfiguration;
import net.minecraft.world.gen.feature.decorator.ChanceDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.FeatureDecorator;
import net.minecraft.world.gen.structure.MineshaftConfiguration;
import net.minecraft.world.gen.structure.MineshaftStructure;
import net.minecraft.world.gen.structure.OceanRuinConfiguration;
import net.minecraft.world.gen.structure.OceanRuinStructure;
import net.minecraft.world.gen.structure.ShipwreckConfiguration;
import net.minecraft.world.gen.surface.SurfaceBuilder;

public class WarmOceanBiome extends Biome {
    public WarmOceanBiome() {
        super(
            new Biome.Builder()
                .m_6265081(SurfaceBuilder.f_1836921, SurfaceBuilder.f_3364652)
                .setPrecipitation(Biome.Precipitation.RAIN)
                .setBiomeCategory(Biome.BiomeCategory.OCEAN)
                .setDepth(-1.0F)
                .setScale(0.1F)
                .setTemperature(0.5F)
                .setDownfall(0.5F)
                .setWaterColor(4445678)
                .setWaterFogColor(270131)
                .setParent(null)
        );
        this.addStructure(Feature.OCEAN_RUIN, new OceanRuinConfiguration(OceanRuinStructure.Type.WARM, 0.3F, 0.9F));
        this.addStructure(Feature.MINESHAFT, new MineshaftConfiguration(0.004, MineshaftStructure.Variant.NORMAL));
        this.addStructure(Feature.SHIPWRECK, new ShipwreckConfiguration(false));
        C_5886288.m_3047353(this);
        C_5886288.m_2771005(this);
        C_5886288.m_8843547(this);
        C_5886288.m_4258068(this);
        C_5886288.m_6260185(this);
        C_5886288.m_8708711(this);
        C_5886288.m_0424815(this);
        C_5886288.m_9185337(this);
        C_5886288.m_4178229(this);
        C_5886288.m_1217114(this);
        C_5886288.m_9333235(this);
        C_5886288.m_1859333(this);
        C_5886288.m_9860673(this);
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(
                Feature.SIMPLE_RANDOM_SELECTOR,
                new SimpleRandomSelectorConfiguration(
                    new Feature[]{Feature.CORAL_TREE, Feature.CORAL_CLAW, Feature.CORAL_MUSHROOM},
                    new Configuration[]{Configuration.NONE, Configuration.NONE, Configuration.NONE}
                ),
                FeatureDecorator.f_8862290,
                new C_7604176(20, 400.0, 0.0, HeightMap.Type.OCEAN_FLOOR_WORLDGEN)
            )
        );
        C_5886288.m_9718825(this);
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(Feature.SEA_PICKLE, new SeaPicleConfiguration(20), FeatureDecorator.f_7799764, new ChanceDecoratorConfiguration(16))
        );
        C_5886288.m_9392421(this);
        this.addSpawnEntry(MobCategory.WATER_CREATURE, new Biome.SpawnEntry(EntityType.SQUID, 10, 4, 4));
        this.addSpawnEntry(MobCategory.WATER_CREATURE, new Biome.SpawnEntry(EntityType.PUFFERFISH, 15, 1, 3));
        this.addSpawnEntry(MobCategory.WATER_CREATURE, new Biome.SpawnEntry(EntityType.TROPICAL_FISH, 25, 8, 8));
        this.addSpawnEntry(MobCategory.WATER_CREATURE, new Biome.SpawnEntry(EntityType.DOLPHIN, 2, 1, 2));
        this.addSpawnEntry(MobCategory.AMBIENT, new Biome.SpawnEntry(EntityType.BAT, 10, 8, 8));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.SPIDER, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ZOMBIE, 95, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ZOMBIE_VILLAGER, 5, 1, 1));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.SKELETON, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.CREEPER, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.SLIME, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ENDERMAN, 10, 1, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.WITCH, 5, 1, 1));
    }
}

