package net.minecraft.world.biome;

import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.unmapped.C_75836281;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.IcePatchConfiguration;
import net.minecraft.world.gen.feature.decorator.CountDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.FeatureDecorator;
import net.minecraft.world.gen.structure.MineshaftConfiguration;
import net.minecraft.world.gen.structure.MineshaftStructure;
import net.minecraft.world.gen.surface.BaseSurfaceBuilderConfiguration;
import net.minecraft.world.gen.surface.SurfaceBuilder;

public final class IceSpikesBiome extends Biome {
    public IceSpikesBiome() {
        super(
            new Biome.Builder()
                .m_93942393(
                    SurfaceBuilder.DEFAULT,
                    new BaseSurfaceBuilderConfiguration(Blocks.SNOW.defaultState(), Blocks.DIRT.defaultState(), Blocks.GRAVEL.defaultState())
                )
                .setPrecipitation(Biome.Precipitation.SNOW)
                .setBiomeCategory(Biome.BiomeCategory.ICY)
                .setDepth(0.425F)
                .setScale(0.45000002F)
                .setTemperature(0.0F)
                .setDownfall(0.5F)
                .setWaterColor(4159204)
                .setWaterFogColor(329011)
                .setParent("snowy_tundra")
        );
        this.addStructure(Feature.MINESHAFT, new MineshaftConfiguration(0.004, MineshaftStructure.Variant.NORMAL));
        this.addStructure(Feature.STRONGHOLD, Configuration.NONE);
        C_75836281.m_99284797(this);
        C_75836281.m_97074534(this);
        C_75836281.m_37302838(this);
        C_75836281.m_47237374(this);
        this.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            configureFeature(Feature.ICE_SPIKE, Configuration.NONE, FeatureDecorator.COUNT_HEIGHTMAP, new CountDecoratorConfiguration(3))
        );
        this.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            configureFeature(Feature.ICE_PATCH, new IcePatchConfiguration(2), FeatureDecorator.COUNT_HEIGHTMAP, new CountDecoratorConfiguration(2))
        );
        C_75836281.m_89035766(this);
        C_75836281.m_60936817(this);
        C_75836281.m_33272048(this);
        C_75836281.m_87347794(this);
        C_75836281.m_51338544(this);
        C_75836281.m_92304081(this);
        C_75836281.m_33546810(this);
        C_75836281.m_90001889(this);
        C_75836281.m_27280983(this);
        C_75836281.m_94087060(this);
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.RABBIT, 10, 2, 3));
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.POLAR_BEAR, 1, 1, 2));
        this.addSpawnEntry(MobCategory.AMBIENT, new Biome.SpawnEntry(EntityType.BAT, 10, 8, 8));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.SPIDER, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ZOMBIE, 95, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ZOMBIE_VILLAGER, 5, 1, 1));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.CREEPER, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.SLIME, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ENDERMAN, 10, 1, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.WITCH, 5, 1, 1));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.SKELETON, 20, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.STRAY, 80, 4, 4));
    }

    @Override
    public float getAnimalSpawnChance() {
        return 0.07F;
    }
}

