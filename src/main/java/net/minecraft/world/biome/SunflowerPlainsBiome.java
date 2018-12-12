package net.minecraft.world.biome;

import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.unmapped.C_75836281;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.DoublePlantConfiguration;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.decorator.ChanceDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.CountDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.FeatureDecorator;
import net.minecraft.world.gen.structure.MineshaftConfiguration;
import net.minecraft.world.gen.structure.MineshaftStructure;
import net.minecraft.world.gen.surface.SurfaceBuilder;

public final class SunflowerPlainsBiome extends Biome {
    protected SunflowerPlainsBiome() {
        super(
            new Biome.Builder()
                .m_93942393(SurfaceBuilder.DEFAULT, SurfaceBuilder.f_77141475)
                .setPrecipitation(Biome.Precipitation.RAIN)
                .setBiomeCategory(Biome.BiomeCategory.PLAINS)
                .setDepth(0.125F)
                .setScale(0.05F)
                .setTemperature(0.8F)
                .setDownfall(0.4F)
                .setWaterColor(4159204)
                .setWaterFogColor(329011)
                .setParent("plains")
        );
        this.addStructure(Feature.MINESHAFT, new MineshaftConfiguration(0.004, MineshaftStructure.Variant.NORMAL));
        this.addStructure(Feature.STRONGHOLD, Configuration.NONE);
        C_75836281.m_99284797(this);
        C_75836281.m_97074534(this);
        C_75836281.m_37302838(this);
        C_75836281.m_47237374(this);
        C_75836281.m_31684536(this);
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(
                Feature.DOUBLE_PLANT,
                new DoublePlantConfiguration(Blocks.SUNFLOWER.defaultState()),
                FeatureDecorator.COUNT_HEIGHTMAP_32,
                new CountDecoratorConfiguration(10)
            )
        );
        C_75836281.m_89035766(this);
        C_75836281.m_60936817(this);
        C_75836281.m_33272048(this);
        C_75836281.m_47900058(this);
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(Feature.SUGAR_CANE, Configuration.NONE, FeatureDecorator.COUNT_HEIGHTMAP_DOUBLE, new CountDecoratorConfiguration(10))
        );
        C_75836281.m_33546810(this);
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(Feature.PUMPKIN_PATCH, Configuration.NONE, FeatureDecorator.CHANCE_HEIGHTMAP_DOUBLE, new ChanceDecoratorConfiguration(32))
        );
        C_75836281.m_27280983(this);
        C_75836281.m_94087060(this);
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.SHEEP, 12, 4, 4));
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.PIG, 10, 4, 4));
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.CHICKEN, 10, 4, 4));
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.COW, 8, 4, 4));
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.HORSE, 5, 2, 6));
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.DONKEY, 1, 1, 3));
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

