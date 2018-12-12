package net.minecraft.world.biome;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.unmapped.C_75836281;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.decorator.DecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.FeatureDecorator;
import net.minecraft.world.gen.feature.decorator.NoiseCountDecoratorConfiguration;
import net.minecraft.world.gen.structure.MineshaftConfiguration;
import net.minecraft.world.gen.structure.MineshaftStructure;
import net.minecraft.world.gen.structure.OceanRuinConfiguration;
import net.minecraft.world.gen.structure.OceanRuinStructure;
import net.minecraft.world.gen.structure.ShipwreckConfiguration;
import net.minecraft.world.gen.surface.SurfaceBuilder;

public class DeepColdOceanBiome extends Biome {
    public DeepColdOceanBiome() {
        super(
            new Biome.Builder()
                .m_93942393(SurfaceBuilder.DEFAULT, SurfaceBuilder.f_77141475)
                .setPrecipitation(Biome.Precipitation.RAIN)
                .setBiomeCategory(Biome.BiomeCategory.OCEAN)
                .setDepth(-1.8F)
                .setScale(0.1F)
                .setTemperature(0.5F)
                .setDownfall(0.5F)
                .setWaterColor(4020182)
                .setWaterFogColor(329011)
                .setParent(null)
        );
        this.addStructure(Feature.OCEAN_RUIN, new OceanRuinConfiguration(OceanRuinStructure.Type.COLD, 0.3F, 0.9F));
        this.addStructure(Feature.OCEAN_MONUMENT, Configuration.NONE);
        this.addStructure(Feature.MINESHAFT, new MineshaftConfiguration(0.004, MineshaftStructure.Variant.NORMAL));
        this.addStructure(Feature.SHIPWRECK, new ShipwreckConfiguration(false));
        C_75836281.m_50291340(this);
        C_75836281.m_97074534(this);
        C_75836281.m_37302838(this);
        C_75836281.m_47237374(this);
        C_75836281.m_89035766(this);
        C_75836281.m_60936817(this);
        C_75836281.m_33272048(this);
        C_75836281.m_61466290(this);
        C_75836281.m_51338544(this);
        C_75836281.m_92304081(this);
        C_75836281.m_33546810(this);
        C_75836281.m_90001889(this);
        C_75836281.m_27280983(this);
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(
                Feature.SEA_GRASS, new NoiseCountDecoratorConfiguration(40, 0.8), FeatureDecorator.TOP_SOLID_HEIGHTMAP, DecoratorConfiguration.NONE
            )
        );
        C_75836281.m_98397309(this);
        C_75836281.m_28478921(this);
        C_75836281.m_94087060(this);
        this.addSpawnEntry(MobCategory.WATER_CREATURE, new Biome.SpawnEntry(EntityType.SQUID, 3, 1, 4));
        this.addSpawnEntry(MobCategory.WATER_CREATURE, new Biome.SpawnEntry(EntityType.COD, 15, 3, 6));
        this.addSpawnEntry(MobCategory.WATER_CREATURE, new Biome.SpawnEntry(EntityType.SALMON, 15, 1, 5));
        this.addSpawnEntry(MobCategory.AMBIENT, new Biome.SpawnEntry(EntityType.BAT, 10, 8, 8));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.SPIDER, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ZOMBIE, 95, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.DROWNED, 5, 1, 1));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ZOMBIE_VILLAGER, 5, 1, 1));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.SKELETON, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.CREEPER, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.SLIME, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ENDERMAN, 10, 1, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.WITCH, 5, 1, 1));
    }
}

