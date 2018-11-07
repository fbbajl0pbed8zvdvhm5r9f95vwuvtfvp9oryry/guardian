package net.minecraft.world.biome;

import com.google.common.collect.Lists;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.fluid.Fluids;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.carver.AbstractWorldCarver;
import net.minecraft.world.gen.feature.BlockVeinConfiguration;
import net.minecraft.world.gen.feature.BushConfiguration;
import net.minecraft.world.gen.feature.DiskConfiguration;
import net.minecraft.world.gen.feature.DoublePlantConfiguration;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.LakeConfiguration;
import net.minecraft.world.gen.feature.LiquidFallConfiguration;
import net.minecraft.world.gen.feature.ProbabilityFeatureConfiguration;
import net.minecraft.world.gen.feature.RandomSelectorConfiguration;
import net.minecraft.world.gen.feature.VeinConfiguration;
import net.minecraft.world.gen.feature.decorator.ChanceDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.CountChanceDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.CountDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.CountDepthDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.CountRangeDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.CountWithExtraChanceDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.DecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.DungeonsDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.FeatureDecorator;
import net.minecraft.world.gen.feature.decorator.LakeChanceDecoratorConfiguration;
import net.minecraft.world.gen.structure.MineshaftConfiguration;
import net.minecraft.world.gen.structure.MineshaftStructure;
import net.minecraft.world.gen.surface.SurfaceBuilder;

public final class GiantTreeTaigaHillsBiome extends Biome {
    public GiantTreeTaigaHillsBiome() {
        super(
            new Biome.Builder()
                .m_93942393(SurfaceBuilder.GIANT_TREE_TAIGA, SurfaceBuilder.f_77141475)
                .setPrecipitation(Biome.Precipitation.RAIN)
                .setBiomeCategory(Biome.BiomeCategory.TAIGA)
                .setDepth(0.45F)
                .setScale(0.3F)
                .setTemperature(0.3F)
                .setDownfall(0.8F)
                .setWaterColor(4159204)
                .setWaterFogColor(329011)
                .setParent(null)
        );
        this.addStructure(Feature.MINESHAFT, new MineshaftConfiguration(0.004, MineshaftStructure.Variant.NORMAL));
        this.addStructure(Feature.STRONGHOLD, Configuration.NONE);
        this.addCarver(GenerationStep.Carving.AIR, configureCarver(AbstractWorldCarver.CAVE, new ProbabilityFeatureConfiguration(0.14285715F)));
        this.addCarver(GenerationStep.Carving.AIR, configureCarver(AbstractWorldCarver.CANYON, new ProbabilityFeatureConfiguration(0.02F)));
        this.addDefaultFeatures();
        this.addFeature(
            GenerationStep.Decoration.LOCAL_MODIFICATIONS,
            configureFeature(
                Feature.LAKE, new LakeConfiguration(Blocks.WATER.defaultState()), FeatureDecorator.WATER_LAKE, new LakeChanceDecoratorConfiguration(4)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.LOCAL_MODIFICATIONS,
            configureFeature(
                Feature.LAKE, new LakeConfiguration(Blocks.LAVA.defaultState()), FeatureDecorator.LAVA_LAKE, new LakeChanceDecoratorConfiguration(80)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_STRUCTURES,
            configureFeature(Feature.DUNGEON, Configuration.NONE, FeatureDecorator.DUNGEONS, new DungeonsDecoratorConfiguration(8))
        );
        this.addFeature(
            GenerationStep.Decoration.LOCAL_MODIFICATIONS,
            configureFeature(
                Feature.FOREST_ROCK,
                new BlockVeinConfiguration(Blocks.MOSSY_COBBLESTONE.defaultState(), 0),
                FeatureDecorator.FOREST_ROCK,
                new CountDecoratorConfiguration(3)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(
                Feature.DOUBLE_PLANT,
                new DoublePlantConfiguration(Blocks.LARGE_FERN.defaultState()),
                FeatureDecorator.COUNT_HEIGHTMAP_32,
                new CountDecoratorConfiguration(7)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_78730165.NATURAL_STONE, Blocks.DIRT.defaultState(), 33),
                FeatureDecorator.COUNT_RANGE,
                new CountRangeDecoratorConfiguration(10, 0, 0, 256)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_78730165.NATURAL_STONE, Blocks.GRAVEL.defaultState(), 33),
                FeatureDecorator.COUNT_RANGE,
                new CountRangeDecoratorConfiguration(8, 0, 0, 256)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_78730165.NATURAL_STONE, Blocks.GRANITE.defaultState(), 33),
                FeatureDecorator.COUNT_RANGE,
                new CountRangeDecoratorConfiguration(10, 0, 0, 80)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_78730165.NATURAL_STONE, Blocks.DIORITE.defaultState(), 33),
                FeatureDecorator.COUNT_RANGE,
                new CountRangeDecoratorConfiguration(10, 0, 0, 80)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_78730165.NATURAL_STONE, Blocks.ANDESITE.defaultState(), 33),
                FeatureDecorator.COUNT_RANGE,
                new CountRangeDecoratorConfiguration(10, 0, 0, 80)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_78730165.NATURAL_STONE, Blocks.COAL_ORE.defaultState(), 17),
                FeatureDecorator.COUNT_RANGE,
                new CountRangeDecoratorConfiguration(20, 0, 0, 128)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_78730165.NATURAL_STONE, Blocks.IRON_ORE.defaultState(), 9),
                FeatureDecorator.COUNT_RANGE,
                new CountRangeDecoratorConfiguration(20, 0, 0, 64)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_78730165.NATURAL_STONE, Blocks.GOLD_ORE.defaultState(), 9),
                FeatureDecorator.COUNT_RANGE,
                new CountRangeDecoratorConfiguration(2, 0, 0, 32)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_78730165.NATURAL_STONE, Blocks.REDSTONE_ORE.defaultState(), 8),
                FeatureDecorator.COUNT_RANGE,
                new CountRangeDecoratorConfiguration(8, 0, 0, 16)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_78730165.NATURAL_STONE, Blocks.DIAMOND_ORE.defaultState(), 8),
                FeatureDecorator.COUNT_RANGE,
                new CountRangeDecoratorConfiguration(1, 0, 0, 16)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_78730165.NATURAL_STONE, Blocks.LAPIS_ORE.defaultState(), 7),
                FeatureDecorator.COUNT_DEPTH_AVERAGE,
                new CountDepthDecoratorConfiguration(1, 16, 16)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.DISK,
                new DiskConfiguration(Blocks.SAND.defaultState(), 7, 2, Lists.newArrayList(Blocks.DIRT.defaultState(), Blocks.GRASS_BLOCK.defaultState())),
                FeatureDecorator.COUNT_TOP_SOLID,
                new CountDecoratorConfiguration(3)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.DISK,
                new DiskConfiguration(Blocks.CLAY.defaultState(), 4, 1, Lists.newArrayList(Blocks.DIRT.defaultState(), Blocks.CLAY.defaultState())),
                FeatureDecorator.COUNT_TOP_SOLID,
                new CountDecoratorConfiguration(1)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.DISK,
                new DiskConfiguration(Blocks.GRAVEL.defaultState(), 6, 2, Lists.newArrayList(Blocks.DIRT.defaultState(), Blocks.GRASS_BLOCK.defaultState())),
                FeatureDecorator.COUNT_TOP_SOLID,
                new CountDecoratorConfiguration(1)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(
                Feature.RANDOM_SELECTOR,
                new RandomSelectorConfiguration(
                    new Feature[]{Feature.GIANT_SPRUCE_TREE, Feature.GIANT_PINE_TREE, Feature.PINE_TREE},
                    new Configuration[]{Configuration.NONE, Configuration.NONE, Configuration.NONE},
                    new float[]{0.025641026F, 0.30769232F, 0.33333334F},
                    Feature.SPRUCE_TREE,
                    Configuration.NONE
                ),
                FeatureDecorator.COUNT_EXTRA_HEIGHTMAP,
                new CountWithExtraChanceDecoratorConfiguration(10, 0.1F, 1)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(Feature.DEFAULT_FLOWER, Configuration.NONE, FeatureDecorator.COUNT_HEIGHTMAP_32, new CountDecoratorConfiguration(2))
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(Feature.TAIGA_GRASS, Configuration.NONE, FeatureDecorator.COUNT_HEIGHTMAP_DOUBLE, new CountDecoratorConfiguration(7))
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(Feature.DEAD_BUSH, Configuration.NONE, FeatureDecorator.COUNT_HEIGHTMAP_DOUBLE, new CountDecoratorConfiguration(1))
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(
                Feature.BUSH,
                new BushConfiguration(Blocks.BROWN_MUSHROOM.defaultState()),
                FeatureDecorator.COUNT_CHANCE_HEIGHTMAP,
                new CountChanceDecoratorConfiguration(3, 0.25F)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(
                Feature.BUSH,
                new BushConfiguration(Blocks.RED_MUSHROOM.defaultState()),
                FeatureDecorator.COUNT_CHANCE_HEIGHTMAP_DOUBLE,
                new CountChanceDecoratorConfiguration(3, 0.125F)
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
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(Feature.SUGAR_CANE, Configuration.NONE, FeatureDecorator.COUNT_HEIGHTMAP_DOUBLE, new CountDecoratorConfiguration(10))
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(Feature.PUMPKIN_PATCH, Configuration.NONE, FeatureDecorator.CHANCE_HEIGHTMAP_DOUBLE, new ChanceDecoratorConfiguration(32))
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(
                Feature.LIQUID_FALL,
                new LiquidFallConfiguration(Fluids.WATER.defaultState()),
                FeatureDecorator.COUNT_BIASED_RANGE,
                new CountRangeDecoratorConfiguration(50, 8, 8, 256)
            )
        );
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
            GenerationStep.Decoration.TOP_LAYER_MODIFICATION,
            configureFeature(Feature.FREEZE_TOP_LAYER, Configuration.NONE, FeatureDecorator.NOPE, DecoratorConfiguration.NONE)
        );
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.SHEEP, 12, 4, 4));
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.PIG, 10, 4, 4));
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.CHICKEN, 10, 4, 4));
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.COW, 8, 4, 4));
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.WOLF, 8, 4, 4));
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.RABBIT, 4, 2, 3));
        this.addSpawnEntry(MobCategory.AMBIENT, new Biome.SpawnEntry(EntityType.BAT, 10, 8, 8));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.SPIDER, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ZOMBIE, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.SKELETON, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ZOMBIE_VILLAGER, 25, 1, 1));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.CREEPER, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.SLIME, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ENDERMAN, 10, 1, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.WITCH, 5, 1, 1));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ILLAGER_BEAST, 3, 1, 1));
    }
}

