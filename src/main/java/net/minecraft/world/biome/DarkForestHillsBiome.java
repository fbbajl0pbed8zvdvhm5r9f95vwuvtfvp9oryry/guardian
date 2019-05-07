package net.minecraft.world.biome;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.unmapped.C_03547600;
import net.minecraft.unmapped.C_75836281;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.RandomSelectorConfiguration;
import net.minecraft.world.gen.feature.decorator.DecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.FeatureDecorator;
import net.minecraft.world.gen.structure.MineshaftConfiguration;
import net.minecraft.world.gen.structure.MineshaftStructure;
import net.minecraft.world.gen.surface.SurfaceBuilder;

public final class DarkForestHillsBiome extends Biome {
    public DarkForestHillsBiome() {
        super(
            new Biome.Builder()
                .m_93942393(SurfaceBuilder.DEFAULT, SurfaceBuilder.f_77141475)
                .setPrecipitation(Biome.Precipitation.RAIN)
                .setBiomeCategory(Biome.BiomeCategory.FOREST)
                .setDepth(0.2F)
                .setScale(0.4F)
                .setTemperature(0.7F)
                .setDownfall(0.8F)
                .setWaterColor(4159204)
                .setWaterFogColor(329011)
                .setParent("dark_forest")
        );
        this.addStructure(Feature.MANSION, Configuration.NONE);
        this.addStructure(Feature.MINESHAFT, new MineshaftConfiguration(0.004, MineshaftStructure.Variant.NORMAL));
        this.addStructure(Feature.STRONGHOLD, Configuration.NONE);
        C_75836281.m_99284797(this);
        C_75836281.m_97074534(this);
        C_75836281.m_37302838(this);
        C_75836281.m_47237374(this);
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(
                Feature.RANDOM_SELECTOR,
                new RandomSelectorConfiguration(
                    new Feature[]{Feature.HUGE_RED_MUSHROOM, Feature.HUGE_BROWN_MUSHROOM, Feature.DARK_OAK_TREE, Feature.LARGE_OAK_TREE},
                    new Configuration[]{new C_03547600(false), new C_03547600(false), Configuration.NONE, Configuration.NONE},
                    new float[]{0.025F, 0.05F, 0.6666667F, 0.1F},
                    Feature.OAK_TREE,
                    Configuration.NONE
                ),
                FeatureDecorator.DARK_OAK_TREE,
                DecoratorConfiguration.NONE
            )
        );
        C_75836281.m_36375698(this);
        C_75836281.m_89035766(this);
        C_75836281.m_60936817(this);
        C_75836281.m_33272048(this);
        C_75836281.m_51338544(this);
        C_75836281.m_14414356(this);
        C_75836281.m_33546810(this);
        C_75836281.m_90001889(this);
        C_75836281.m_27280983(this);
        C_75836281.m_94087060(this);
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.SHEEP, 12, 4, 4));
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.PIG, 10, 4, 4));
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.CHICKEN, 10, 4, 4));
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.COW, 8, 4, 4));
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

    @Environment(EnvType.CLIENT)
    @Override
    public int getGrassColor(BlockPos blockPos) {
        int i = super.getGrassColor(blockPos);
        return (i & 16711422) + 2634762 >> 1;
    }
}

