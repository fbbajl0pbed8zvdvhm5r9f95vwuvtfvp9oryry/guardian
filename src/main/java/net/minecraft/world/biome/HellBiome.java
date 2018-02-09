package net.minecraft.world.biome;

import net.minecraft.block.Blocks;
import net.minecraft.block.state.predicate.BlockPredicate;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.BushConfiguration;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.LakeConfiguration;
import net.minecraft.world.gen.feature.LiquidFallConfiguration;
import net.minecraft.world.gen.feature.LiquidPocketConfiguration;
import net.minecraft.world.gen.feature.VeinConfiguration;
import net.minecraft.world.gen.feature.decorator.ChanceDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.ChanceRangeDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.CountDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.CountRangeDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.DecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.LakeChanceDecoratorConfiguration;
import net.minecraft.world.gen.structure.FortressConfiguration;

public final class HellBiome extends Biome {
    protected HellBiome() {
        this.surfaceBuilder = NOPE_SURFACE_BUILDER;
        this.precipitation = Biome.Precipitation.NONE;
        this.name = "Hell";
        this.depth = 0.1F;
        this.scale = 0.2F;
        this.temperature = 2.0F;
        this.downfall = 0.0F;
        this.waterFogColor = 16777215;
        this.addStructure(Feature.FORTRESS, new FortressConfiguration());
        this.addCarver(NETHER_CAVE);
        this.addFeature(
            GenerationStep.LOCAL_MODIFICATIONS,
            configureFeature(Feature.LAKE, new LakeConfiguration(Blocks.LAVA), LAVA_LAKE_DECORATOR, new LakeChanceDecoratorConfiguration(80))
        );
        this.addFeature(
            GenerationStep.VEGETAL_DECORATION,
            configureFeature(
                Feature.LIQUID_FALL,
                new LiquidFallConfiguration(Blocks.FLOWING_LAVA),
                COUNT_VERY_BIASED_RANGE_DECORATOR,
                new CountRangeDecoratorConfiguration(20, 8, 16, 256)
            )
        );
        this.addFeature(
            GenerationStep.VEGETAL_DECORATION,
            configureFeature(
                Feature.BUSH, new BushConfiguration(Blocks.BROWN_MUSHROOM), CHANCE_HEIGHT_MAP_DOUBLE_DECORATOR, new ChanceDecoratorConfiguration(4)
            )
        );
        this.addFeature(
            GenerationStep.VEGETAL_DECORATION,
            configureFeature(Feature.BUSH, new BushConfiguration(Blocks.RED_MUSHROOM), CHANCE_HEIGHT_MAP_DOUBLE_DECORATOR, new ChanceDecoratorConfiguration(8))
        );
        this.addFeature(
            GenerationStep.UNDERGROUND_DECORATION, configureFeature(Feature.FORTRESS, new FortressConfiguration(), NOPE_DECORATOR, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.UNDERGROUND_DECORATION,
            configureFeature(
                Feature.LIQUID_POCKET, new LiquidPocketConfiguration(false), COUNT_RANGE_DECORATOR, new CountRangeDecoratorConfiguration(8, 4, 8, 128)
            )
        );
        this.addFeature(
            GenerationStep.UNDERGROUND_DECORATION,
            configureFeature(Feature.FIRE_PATCH, Configuration.NONE, NETHER_FIRE_DECORATOR, new CountDecoratorConfiguration(10))
        );
        this.addFeature(
            GenerationStep.UNDERGROUND_DECORATION,
            configureFeature(Feature.GLOWSTONE_CLUSTER, Configuration.NONE, LIGHT_GEM_CHANCE_DECORATOR, new CountDecoratorConfiguration(10))
        );
        this.addFeature(
            GenerationStep.UNDERGROUND_DECORATION,
            configureFeature(Feature.GLOWSTONE_CLUSTER, Configuration.NONE, COUNT_RANGE_DECORATOR, new CountRangeDecoratorConfiguration(10, 0, 0, 128))
        );
        this.addFeature(
            GenerationStep.UNDERGROUND_DECORATION,
            configureFeature(
                Feature.BUSH, new BushConfiguration(Blocks.BROWN_MUSHROOM), CHANCE_RANGE_DECORATOR, new ChanceRangeDecoratorConfiguration(0.5F, 0, 0, 128)
            )
        );
        this.addFeature(
            GenerationStep.UNDERGROUND_DECORATION,
            configureFeature(
                Feature.BUSH, new BushConfiguration(Blocks.RED_MUSHROOM), CHANCE_RANGE_DECORATOR, new ChanceRangeDecoratorConfiguration(0.5F, 0, 0, 128)
            )
        );
        this.addFeature(
            GenerationStep.UNDERGROUND_DECORATION,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(BlockPredicate.of(Blocks.NETHERRACK), Blocks.QUARTZ_ORE.defaultState(), 14),
                COUNT_RANGE_DECORATOR,
                new CountRangeDecoratorConfiguration(16, 10, 20, 128)
            )
        );
        this.addFeature(
            GenerationStep.UNDERGROUND_DECORATION,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(BlockPredicate.of(Blocks.NETHERRACK), Blocks.MAGMA.defaultState(), 33),
                MAGMA_DECORATOR,
                new CountDecoratorConfiguration(4)
            )
        );
        this.addFeature(
            GenerationStep.UNDERGROUND_DECORATION,
            configureFeature(
                Feature.LIQUID_POCKET, new LiquidPocketConfiguration(true), COUNT_RANGE_DECORATOR, new CountRangeDecoratorConfiguration(16, 10, 20, 128)
            )
        );
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.GHAST, 50, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ZOMBIE_PIGMAN, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.MAGMA_CUBE, 2, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ENDERMAN, 1, 4, 4));
    }
}

