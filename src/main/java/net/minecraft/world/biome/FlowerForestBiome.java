package net.minecraft.world.biome;

import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.unmapped.C_5886288;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.DoublePlantConfiguration;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.RandomRandomSelectorConfiguration;
import net.minecraft.world.gen.feature.RandomSelectorConfiguration;
import net.minecraft.world.gen.feature.decorator.CountDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.CountWithExtraChanceDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.FeatureDecorator;
import net.minecraft.world.gen.structure.MineshaftConfiguration;
import net.minecraft.world.gen.structure.MineshaftStructure;
import net.minecraft.world.gen.surface.SurfaceBuilder;

public final class FlowerForestBiome extends Biome {
    public FlowerForestBiome() {
        super(
            new Biome.Builder()
                .m_6265081(SurfaceBuilder.f_1836921, SurfaceBuilder.f_9995706)
                .setPrecipitation(Biome.Precipitation.RAIN)
                .setBiomeCategory(Biome.BiomeCategory.FOREST)
                .setDepth(0.1F)
                .setScale(0.4F)
                .setTemperature(0.7F)
                .setDownfall(0.8F)
                .setWaterColor(4159204)
                .setWaterFogColor(329011)
                .setParent("forest")
        );
        this.addStructure(Feature.MINESHAFT, new MineshaftConfiguration(0.004, MineshaftStructure.Variant.NORMAL));
        this.addStructure(Feature.STRONGHOLD, Configuration.NONE);
        C_5886288.m_2466334(this);
        C_5886288.m_2771005(this);
        C_5886288.m_8843547(this);
        C_5886288.m_4258068(this);
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(
                Feature.RANDOM_RANDOM_SELECTOR,
                new RandomRandomSelectorConfiguration(
                    new Feature[]{Feature.DOUBLE_PLANT, Feature.DOUBLE_PLANT, Feature.DOUBLE_PLANT, Feature.f_1359788},
                    new Configuration[]{
                        new DoublePlantConfiguration(Blocks.LILAC.defaultState()),
                        new DoublePlantConfiguration(Blocks.ROSE_BUSH.defaultState()),
                        new DoublePlantConfiguration(Blocks.PEONY.defaultState()),
                        Configuration.NONE
                    },
                    2
                ),
                FeatureDecorator.f_1116800,
                new CountDecoratorConfiguration(5)
            )
        );
        C_5886288.m_6260185(this);
        C_5886288.m_8708711(this);
        C_5886288.m_0424815(this);
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(
                Feature.RANDOM_SELECTOR,
                new RandomSelectorConfiguration(
                    new Feature[]{Feature.BIRCH_TREE, Feature.LARGE_OAK_TREE},
                    new Configuration[]{Configuration.NONE, Configuration.NONE},
                    new float[]{0.2F, 0.1F},
                    Feature.OAK_TREE,
                    Configuration.NONE
                ),
                FeatureDecorator.f_1181768,
                new CountWithExtraChanceDecoratorConfiguration(6, 0.1F, 1)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(Feature.FOREST_FLOWER, Configuration.NONE, FeatureDecorator.f_1116800, new CountDecoratorConfiguration(100))
        );
        C_5886288.m_1217114(this);
        C_5886288.m_9333235(this);
        C_5886288.m_1859333(this);
        C_5886288.m_9860673(this);
        C_5886288.m_9392421(this);
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.SHEEP, 12, 4, 4));
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.PIG, 10, 4, 4));
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.CHICKEN, 10, 4, 4));
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.COW, 8, 4, 4));
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.RABBIT, 4, 2, 3));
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

