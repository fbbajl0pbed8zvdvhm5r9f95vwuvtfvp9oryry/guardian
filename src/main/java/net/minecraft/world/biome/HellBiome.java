package net.minecraft.world.biome;

import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.fluid.Fluids;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.carver.AbstractWorldCarver;
import net.minecraft.world.gen.feature.BushConfiguration;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.LiquidFallConfiguration;
import net.minecraft.world.gen.feature.LiquidPocketConfiguration;
import net.minecraft.world.gen.feature.ProbabilityFeatureConfiguration;
import net.minecraft.world.gen.feature.VeinConfiguration;
import net.minecraft.world.gen.feature.decorator.ChanceDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.ChanceRangeDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.CountDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.CountRangeDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.DecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.FeatureDecorator;
import net.minecraft.world.gen.surface.SurfaceBuilder;

public final class HellBiome extends Biome {
    protected HellBiome() {
        super(
            new Biome.Builder()
                .m_93942393(SurfaceBuilder.NETHER, SurfaceBuilder.f_84799497)
                .setPrecipitation(Biome.Precipitation.NONE)
                .setBiomeCategory(Biome.BiomeCategory.HELL)
                .setDepth(0.1F)
                .setScale(0.2F)
                .setTemperature(2.0F)
                .setDownfall(0.0F)
                .setWaterColor(4159204)
                .setWaterFogColor(329011)
                .setParent(null)
        );
        this.addStructure(Feature.FORTRESS, Configuration.NONE);
        this.addCarver(GenerationStep.Carving.AIR, configureCarver(AbstractWorldCarver.HELL_CAVE, new ProbabilityFeatureConfiguration(0.2F)));
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(
                Feature.LIQUID_FALL,
                new LiquidFallConfiguration(Fluids.LAVA.defaultState()),
                FeatureDecorator.COUNT_VERY_BIASED_RANGE,
                new CountRangeDecoratorConfiguration(20, 8, 16, 256)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(
                Feature.BUSH,
                new BushConfiguration(Blocks.BROWN_MUSHROOM.defaultState()),
                FeatureDecorator.CHANCE_HEIGHTMAP_DOUBLE,
                new ChanceDecoratorConfiguration(4)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(
                Feature.BUSH,
                new BushConfiguration(Blocks.RED_MUSHROOM.defaultState()),
                FeatureDecorator.CHANCE_HEIGHTMAP_DOUBLE,
                new ChanceDecoratorConfiguration(8)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_DECORATION,
            configureFeature(Feature.FORTRESS, Configuration.NONE, FeatureDecorator.NOPE, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_DECORATION,
            configureFeature(
                Feature.LIQUID_POCKET, new LiquidPocketConfiguration(false), FeatureDecorator.COUNT_RANGE, new CountRangeDecoratorConfiguration(8, 4, 8, 128)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_DECORATION,
            configureFeature(Feature.FIRE_PATCH, Configuration.NONE, FeatureDecorator.HELL_FIRE, new CountDecoratorConfiguration(10))
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_DECORATION,
            configureFeature(Feature.GLOWSTONE_CLUSTER, Configuration.NONE, FeatureDecorator.LIGHT_GEM_CHANCE, new CountDecoratorConfiguration(10))
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_DECORATION,
            configureFeature(Feature.GLOWSTONE_CLUSTER, Configuration.NONE, FeatureDecorator.COUNT_RANGE, new CountRangeDecoratorConfiguration(10, 0, 0, 128))
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_DECORATION,
            configureFeature(
                Feature.BUSH,
                new BushConfiguration(Blocks.BROWN_MUSHROOM.defaultState()),
                FeatureDecorator.CHANCE_RANGE,
                new ChanceRangeDecoratorConfiguration(0.5F, 0, 0, 128)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_DECORATION,
            configureFeature(
                Feature.BUSH,
                new BushConfiguration(Blocks.RED_MUSHROOM.defaultState()),
                FeatureDecorator.CHANCE_RANGE,
                new ChanceRangeDecoratorConfiguration(0.5F, 0, 0, 128)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_DECORATION,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_78730165.NETHERRACK, Blocks.QUARTZ_ORE.defaultState(), 14),
                FeatureDecorator.COUNT_RANGE,
                new CountRangeDecoratorConfiguration(16, 10, 20, 128)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_DECORATION,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_78730165.NETHERRACK, Blocks.MAGMA.defaultState(), 33),
                FeatureDecorator.MAGMA,
                new CountDecoratorConfiguration(4)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_DECORATION,
            configureFeature(
                Feature.LIQUID_POCKET, new LiquidPocketConfiguration(true), FeatureDecorator.COUNT_RANGE, new CountRangeDecoratorConfiguration(16, 10, 20, 128)
            )
        );
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.GHAST, 50, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ZOMBIE_PIGMAN, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.MAGMA_CUBE, 2, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ENDERMAN, 1, 4, 4));
    }
}

