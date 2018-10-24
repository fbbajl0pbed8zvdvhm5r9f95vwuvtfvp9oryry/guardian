package net.minecraft.world.biome;

import com.google.common.collect.Lists;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.fluid.Fluids;
import net.minecraft.unmapped.C_80862044;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.carver.AbstractWorldCarver;
import net.minecraft.world.gen.feature.BushConfiguration;
import net.minecraft.world.gen.feature.DiskConfiguration;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.GrassConfiguration;
import net.minecraft.world.gen.feature.LakeConfiguration;
import net.minecraft.world.gen.feature.LiquidFallConfiguration;
import net.minecraft.world.gen.feature.ProbabilityFeatureConfiguration;
import net.minecraft.world.gen.feature.RandomSelectorConfiguration;
import net.minecraft.world.gen.feature.SimpleBlockConfiguration;
import net.minecraft.world.gen.feature.VeinConfiguration;
import net.minecraft.world.gen.feature.decorator.CarvingMaskDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.ChanceDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.CountDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.CountDepthDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.CountRangeDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.CountWithExtraChanceDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.DecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.DungeonsDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.FeatureDecorator;
import net.minecraft.world.gen.feature.decorator.LakeChanceDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.NoiseCountDecoratorConfiguration;
import net.minecraft.world.gen.structure.MineshaftConfiguration;
import net.minecraft.world.gen.structure.MineshaftStructure;
import net.minecraft.world.gen.structure.OceanRuinConfiguration;
import net.minecraft.world.gen.structure.OceanRuinStructure;
import net.minecraft.world.gen.structure.ShipwreckConfiguration;
import net.minecraft.world.gen.surface.SurfaceBuilder;

public class DeepLukewarmOceanBiome extends Biome {
    public DeepLukewarmOceanBiome() {
        super(
            new Biome.Builder()
                .m_93942393(SurfaceBuilder.DEFAULT, SurfaceBuilder.f_03506594)
                .setPrecipitation(Biome.Precipitation.RAIN)
                .setBiomeCategory(Biome.BiomeCategory.OCEAN)
                .setDepth(-1.8F)
                .setScale(0.1F)
                .setTemperature(0.5F)
                .setDownfall(0.5F)
                .setWaterColor(4566514)
                .setWaterFogColor(267827)
                .setParent(null)
        );
        this.addStructure(Feature.OCEAN_RUIN, new OceanRuinConfiguration(OceanRuinStructure.Type.WARM, 0.3F, 0.9F));
        this.addStructure(Feature.OCEAN_MONUMENT, Configuration.NONE);
        this.addStructure(Feature.MINESHAFT, new MineshaftConfiguration(0.004, MineshaftStructure.Variant.NORMAL));
        this.addStructure(Feature.SHIPWRECK, new ShipwreckConfiguration(false));
        this.addCarver(GenerationStep.Carving.AIR, configureCarver(AbstractWorldCarver.CAVE, new ProbabilityFeatureConfiguration(0.06666667F)));
        this.addCarver(GenerationStep.Carving.AIR, configureCarver(AbstractWorldCarver.CANYON, new ProbabilityFeatureConfiguration(0.02F)));
        this.addCarver(GenerationStep.Carving.LIQUID, configureCarver(AbstractWorldCarver.UNDERWATER_CAVE, new ProbabilityFeatureConfiguration(0.02F)));
        this.addCarver(GenerationStep.Carving.LIQUID, configureCarver(AbstractWorldCarver.UNDERWATER_CANYON, new ProbabilityFeatureConfiguration(0.06666667F)));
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
                    new Feature[]{Feature.LARGE_OAK_TREE}, new Configuration[]{Configuration.NONE}, new float[]{0.1F}, Feature.OAK_TREE, Configuration.NONE
                ),
                FeatureDecorator.COUNT_EXTRA_HEIGHTMAP,
                new CountWithExtraChanceDecoratorConfiguration(0, 0.1F, 1)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(Feature.DEFAULT_FLOWER, Configuration.NONE, FeatureDecorator.COUNT_HEIGHTMAP_32, new CountDecoratorConfiguration(2))
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(
                Feature.GRASS, new GrassConfiguration(Blocks.GRASS.defaultState()), FeatureDecorator.COUNT_HEIGHTMAP_DOUBLE, new CountDecoratorConfiguration(1)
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
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(
                Feature.SEA_GRASS, new NoiseCountDecoratorConfiguration(80, 0.8), FeatureDecorator.TOP_SOLID_HEIGHTMAP, DecoratorConfiguration.NONE
            )
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(
                Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(
                    Blocks.SEA_GRASS.defaultState(),
                    new BlockState[]{Blocks.STONE.defaultState()},
                    new BlockState[]{Blocks.WATER.defaultState()},
                    new BlockState[]{Blocks.WATER.defaultState()}
                ),
                FeatureDecorator.CARVING_MASK,
                new CarvingMaskDecoratorConfiguration(GenerationStep.Carving.LIQUID, 0.1F)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(
                Feature.KELP,
                Configuration.NONE,
                FeatureDecorator.TOP_SOLID_HEIGHTMAP_NOISE_BIASED,
                new C_80862044(80, 80.0, 0.0, HeightMap.Type.OCEAN_FLOOR_WORLDGEN)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.TOP_LAYER_MODIFICATION,
            configureFeature(Feature.FREEZE_TOP_LAYER, Configuration.NONE, FeatureDecorator.NOPE, DecoratorConfiguration.NONE)
        );
        this.addSpawnEntry(MobCategory.WATER_CREATURE, new Biome.SpawnEntry(EntityType.SQUID, 8, 1, 4));
        this.addSpawnEntry(MobCategory.WATER_CREATURE, new Biome.SpawnEntry(EntityType.COD, 8, 3, 6));
        this.addSpawnEntry(MobCategory.WATER_CREATURE, new Biome.SpawnEntry(EntityType.PUFFERFISH, 5, 1, 3));
        this.addSpawnEntry(MobCategory.WATER_CREATURE, new Biome.SpawnEntry(EntityType.TROPICAL_FISH, 25, 8, 8));
        this.addSpawnEntry(MobCategory.WATER_CREATURE, new Biome.SpawnEntry(EntityType.DOLPHIN, 2, 1, 2));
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

