package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.fluid.Fluids;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.carver.AbstractWorldCarver;
import net.minecraft.world.gen.feature.BlockVeinConfiguration;
import net.minecraft.world.gen.feature.BushConfiguration;
import net.minecraft.world.gen.feature.DiskConfiguration;
import net.minecraft.world.gen.feature.DoublePlantConfiguration;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.GrassConfiguration;
import net.minecraft.world.gen.feature.IcebergConfiguration;
import net.minecraft.world.gen.feature.LakeConfiguration;
import net.minecraft.world.gen.feature.LiquidFallConfiguration;
import net.minecraft.world.gen.feature.ProbabilityFeatureConfiguration;
import net.minecraft.world.gen.feature.RandomBooleanSelectorConfiguration;
import net.minecraft.world.gen.feature.RandomRandomSelectorConfiguration;
import net.minecraft.world.gen.feature.RandomSelectorConfiguration;
import net.minecraft.world.gen.feature.ReplaceBlockConfiguration;
import net.minecraft.world.gen.feature.SimpleBlockConfiguration;
import net.minecraft.world.gen.feature.VeinConfiguration;
import net.minecraft.world.gen.feature.decorator.CarvingMaskDecoratorConfiguration;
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
import net.minecraft.world.gen.feature.decorator.NoiseCountDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.NoiseDecoratorConfiguration;
import net.minecraft.world.gen.structure.BuriedTreasureConfiguration;
import net.minecraft.world.gen.structure.MineshaftConfiguration;
import net.minecraft.world.gen.structure.MineshaftStructure;
import net.minecraft.world.gen.structure.OceanRuinConfiguration;
import net.minecraft.world.gen.structure.OceanRuinStructure;
import net.minecraft.world.gen.structure.ShipwreckConfiguration;
import net.minecraft.world.gen.structure.VillageConfiguration;
import net.minecraft.world.gen.structure.VillagePieces;

public class C_75836281 {
    public static void m_99284797(Biome biome) {
        biome.addCarver(GenerationStep.Carving.AIR, Biome.configureCarver(AbstractWorldCarver.CAVE, new ProbabilityFeatureConfiguration(0.14285715F)));
        biome.addCarver(GenerationStep.Carving.AIR, Biome.configureCarver(AbstractWorldCarver.CANYON, new ProbabilityFeatureConfiguration(0.02F)));
    }

    public static void m_50291340(Biome biome) {
        biome.addCarver(GenerationStep.Carving.AIR, Biome.configureCarver(AbstractWorldCarver.CAVE, new ProbabilityFeatureConfiguration(0.06666667F)));
        biome.addCarver(GenerationStep.Carving.AIR, Biome.configureCarver(AbstractWorldCarver.CANYON, new ProbabilityFeatureConfiguration(0.02F)));
        biome.addCarver(GenerationStep.Carving.LIQUID, Biome.configureCarver(AbstractWorldCarver.UNDERWATER_CANYON, new ProbabilityFeatureConfiguration(0.02F)));
        biome.addCarver(
            GenerationStep.Carving.LIQUID, Biome.configureCarver(AbstractWorldCarver.UNDERWATER_CAVE, new ProbabilityFeatureConfiguration(0.06666667F))
        );
    }

    public static void m_97074534(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_STRUCTURES,
            Biome.configureFeature(
                Feature.MINESHAFT, new MineshaftConfiguration(0.004F, MineshaftStructure.Variant.NORMAL), FeatureDecorator.NOPE, DecoratorConfiguration.NONE
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            Biome.configureFeature(Feature.VILLAGE, new VillageConfiguration(0, VillagePieces.Variant.OAK), FeatureDecorator.NOPE, DecoratorConfiguration.NONE)
        );
        biome.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            Biome.configureFeature(Feature.f_43553886, new C_00684922(0.004), FeatureDecorator.NOPE, DecoratorConfiguration.NONE)
        );
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_STRUCTURES,
            Biome.configureFeature(Feature.STRONGHOLD, Configuration.NONE, FeatureDecorator.NOPE, DecoratorConfiguration.NONE)
        );
        biome.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            Biome.configureFeature(Feature.WITCH_HUT, Configuration.NONE, FeatureDecorator.NOPE, DecoratorConfiguration.NONE)
        );
        biome.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            Biome.configureFeature(Feature.DESERT_TEMPLE, Configuration.NONE, FeatureDecorator.NOPE, DecoratorConfiguration.NONE)
        );
        biome.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            Biome.configureFeature(Feature.JUNGLE_TEMPLE, Configuration.NONE, FeatureDecorator.NOPE, DecoratorConfiguration.NONE)
        );
        biome.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            Biome.configureFeature(Feature.IGLOO, Configuration.NONE, FeatureDecorator.NOPE, DecoratorConfiguration.NONE)
        );
        biome.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            Biome.configureFeature(Feature.SHIPWRECK, new ShipwreckConfiguration(false), FeatureDecorator.NOPE, DecoratorConfiguration.NONE)
        );
        biome.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            Biome.configureFeature(Feature.OCEAN_MONUMENT, Configuration.NONE, FeatureDecorator.NOPE, DecoratorConfiguration.NONE)
        );
        biome.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            Biome.configureFeature(Feature.MANSION, Configuration.NONE, FeatureDecorator.NOPE, DecoratorConfiguration.NONE)
        );
        biome.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            Biome.configureFeature(
                Feature.OCEAN_RUIN, new OceanRuinConfiguration(OceanRuinStructure.Type.COLD, 0.3F, 0.9F), FeatureDecorator.NOPE, DecoratorConfiguration.NONE
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_STRUCTURES,
            Biome.configureFeature(Feature.BURIED_TREASURE, new BuriedTreasureConfiguration(0.01F), FeatureDecorator.NOPE, DecoratorConfiguration.NONE)
        );
        biome.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            Biome.configureFeature(Feature.f_47228604, new C_72373046("village/plains/town_centers", 6), FeatureDecorator.NOPE, DecoratorConfiguration.NONE)
        );
    }

    public static void m_37302838(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.LOCAL_MODIFICATIONS,
            Biome.configureFeature(
                Feature.LAKE, new LakeConfiguration(Blocks.WATER.defaultState()), FeatureDecorator.WATER_LAKE, new LakeChanceDecoratorConfiguration(4)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.LOCAL_MODIFICATIONS,
            Biome.configureFeature(
                Feature.LAKE, new LakeConfiguration(Blocks.LAVA.defaultState()), FeatureDecorator.LAVA_LAKE, new LakeChanceDecoratorConfiguration(80)
            )
        );
    }

    public static void m_85313378(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.LOCAL_MODIFICATIONS,
            Biome.configureFeature(
                Feature.LAKE, new LakeConfiguration(Blocks.LAVA.defaultState()), FeatureDecorator.LAVA_LAKE, new LakeChanceDecoratorConfiguration(80)
            )
        );
    }

    public static void m_47237374(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_STRUCTURES,
            Biome.configureFeature(Feature.DUNGEON, Configuration.NONE, FeatureDecorator.DUNGEONS, new DungeonsDecoratorConfiguration(8))
        );
    }

    public static void m_89035766(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_78730165.NATURAL_STONE, Blocks.DIRT.defaultState(), 33),
                FeatureDecorator.COUNT_RANGE,
                new CountRangeDecoratorConfiguration(10, 0, 0, 256)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_78730165.NATURAL_STONE, Blocks.GRAVEL.defaultState(), 33),
                FeatureDecorator.COUNT_RANGE,
                new CountRangeDecoratorConfiguration(8, 0, 0, 256)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_78730165.NATURAL_STONE, Blocks.GRANITE.defaultState(), 33),
                FeatureDecorator.COUNT_RANGE,
                new CountRangeDecoratorConfiguration(10, 0, 0, 80)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_78730165.NATURAL_STONE, Blocks.DIORITE.defaultState(), 33),
                FeatureDecorator.COUNT_RANGE,
                new CountRangeDecoratorConfiguration(10, 0, 0, 80)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_78730165.NATURAL_STONE, Blocks.ANDESITE.defaultState(), 33),
                FeatureDecorator.COUNT_RANGE,
                new CountRangeDecoratorConfiguration(10, 0, 0, 80)
            )
        );
    }

    public static void m_60936817(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_78730165.NATURAL_STONE, Blocks.COAL_ORE.defaultState(), 17),
                FeatureDecorator.COUNT_RANGE,
                new CountRangeDecoratorConfiguration(20, 0, 0, 128)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_78730165.NATURAL_STONE, Blocks.IRON_ORE.defaultState(), 9),
                FeatureDecorator.COUNT_RANGE,
                new CountRangeDecoratorConfiguration(20, 0, 0, 64)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_78730165.NATURAL_STONE, Blocks.GOLD_ORE.defaultState(), 9),
                FeatureDecorator.COUNT_RANGE,
                new CountRangeDecoratorConfiguration(2, 0, 0, 32)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_78730165.NATURAL_STONE, Blocks.REDSTONE_ORE.defaultState(), 8),
                FeatureDecorator.COUNT_RANGE,
                new CountRangeDecoratorConfiguration(8, 0, 0, 16)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_78730165.NATURAL_STONE, Blocks.DIAMOND_ORE.defaultState(), 8),
                FeatureDecorator.COUNT_RANGE,
                new CountRangeDecoratorConfiguration(1, 0, 0, 16)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_78730165.NATURAL_STONE, Blocks.LAPIS_ORE.defaultState(), 7),
                FeatureDecorator.COUNT_DEPTH_AVERAGE,
                new CountDepthDecoratorConfiguration(1, 16, 16)
            )
        );
    }

    public static void m_56736878(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_78730165.NATURAL_STONE, Blocks.GOLD_ORE.defaultState(), 9),
                FeatureDecorator.COUNT_RANGE,
                new CountRangeDecoratorConfiguration(20, 32, 32, 80)
            )
        );
    }

    public static void m_23427689(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.EMERALD_ORE,
                new ReplaceBlockConfiguration(Blocks.STONE.defaultState(), Blocks.EMERALD_ORE.defaultState()),
                FeatureDecorator.EMERALD_ORE,
                DecoratorConfiguration.NONE
            )
        );
    }

    public static void m_03577217(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_DECORATION,
            Biome.configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_78730165.NATURAL_STONE, Blocks.INFESTED_STONE.defaultState(), 9),
                FeatureDecorator.COUNT_RANGE,
                new CountRangeDecoratorConfiguration(7, 0, 0, 64)
            )
        );
    }

    public static void m_33272048(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.DISK,
                new DiskConfiguration(Blocks.SAND.defaultState(), 7, 2, Lists.newArrayList(Blocks.DIRT.defaultState(), Blocks.GRASS_BLOCK.defaultState())),
                FeatureDecorator.COUNT_TOP_SOLID,
                new CountDecoratorConfiguration(3)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.DISK,
                new DiskConfiguration(Blocks.CLAY.defaultState(), 4, 1, Lists.newArrayList(Blocks.DIRT.defaultState(), Blocks.CLAY.defaultState())),
                FeatureDecorator.COUNT_TOP_SOLID,
                new CountDecoratorConfiguration(1)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.DISK,
                new DiskConfiguration(Blocks.GRAVEL.defaultState(), 6, 2, Lists.newArrayList(Blocks.DIRT.defaultState(), Blocks.GRASS_BLOCK.defaultState())),
                FeatureDecorator.COUNT_TOP_SOLID,
                new CountDecoratorConfiguration(1)
            )
        );
    }

    public static void m_76924892(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.DISK,
                new DiskConfiguration(Blocks.CLAY.defaultState(), 4, 1, Lists.newArrayList(Blocks.DIRT.defaultState(), Blocks.CLAY.defaultState())),
                FeatureDecorator.COUNT_TOP_SOLID,
                new CountDecoratorConfiguration(1)
            )
        );
    }

    public static void m_28019871(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.LOCAL_MODIFICATIONS,
            Biome.configureFeature(
                Feature.FOREST_ROCK,
                new BlockVeinConfiguration(Blocks.MOSSY_COBBLESTONE.defaultState(), 0),
                FeatureDecorator.FOREST_ROCK,
                new CountDecoratorConfiguration(3)
            )
        );
    }

    public static void m_69141904(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.DOUBLE_PLANT,
                new DoublePlantConfiguration(Blocks.LARGE_FERN.defaultState()),
                FeatureDecorator.COUNT_HEIGHTMAP_32,
                new CountDecoratorConfiguration(7)
            )
        );
    }

    public static void m_61954016(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.SWEET_BERRY_BUSH, Configuration.NONE, FeatureDecorator.CHANCE_HEIGHTMAP_DOUBLE, new ChanceDecoratorConfiguration(12))
        );
    }

    public static void m_83375346(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.SWEET_BERRY_BUSH, Configuration.NONE, FeatureDecorator.COUNT_HEIGHTMAP_DOUBLE, new CountDecoratorConfiguration(1))
        );
    }

    public static void m_76768617(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.BAMBOO, new ProbabilityFeatureConfiguration(0.0F), FeatureDecorator.COUNT_HEIGHTMAP_DOUBLE, new CountDecoratorConfiguration(16)
            )
        );
    }

    public static void m_16044733(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.BAMBOO,
                new ProbabilityFeatureConfiguration(0.2F),
                FeatureDecorator.TOP_SOLID_HEIGHTMAP_NOISE_BIASED,
                new C_80862044(160, 80.0, 0.3, HeightMap.Type.WORLD_SURFACE_WORLDGEN)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.RANDOM_SELECTOR,
                new RandomSelectorConfiguration(
                    new Feature[]{Feature.LARGE_OAK_TREE, Feature.JUNGLE_GROUND_BUSH, Feature.GIANT_JUNGLE_TREE},
                    new Configuration[]{Configuration.NONE, Configuration.NONE, Configuration.NONE},
                    new float[]{0.05F, 0.15F, 0.7F},
                    Feature.JUNGLE_GRASS,
                    Configuration.NONE
                ),
                FeatureDecorator.COUNT_EXTRA_HEIGHTMAP,
                new CountWithExtraChanceDecoratorConfiguration(30, 0.1F, 1)
            )
        );
    }

    public static void m_07871649(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.RANDOM_SELECTOR,
                new RandomSelectorConfiguration(
                    new Feature[]{Feature.PINE_TREE},
                    new Configuration[]{Configuration.NONE},
                    new float[]{0.33333334F},
                    Feature.SPRUCE_TREE,
                    Configuration.NONE
                ),
                FeatureDecorator.COUNT_EXTRA_HEIGHTMAP,
                new CountWithExtraChanceDecoratorConfiguration(10, 0.1F, 1)
            )
        );
    }

    public static void m_61466290(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.RANDOM_SELECTOR,
                new RandomSelectorConfiguration(
                    new Feature[]{Feature.LARGE_OAK_TREE}, new Configuration[]{Configuration.NONE}, new float[]{0.1F}, Feature.OAK_TREE, Configuration.NONE
                ),
                FeatureDecorator.COUNT_EXTRA_HEIGHTMAP,
                new CountWithExtraChanceDecoratorConfiguration(0, 0.1F, 1)
            )
        );
    }

    public static void m_95434490(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.BIRCH_TREE, Configuration.NONE, FeatureDecorator.COUNT_EXTRA_HEIGHTMAP, new CountWithExtraChanceDecoratorConfiguration(10, 0.1F, 1)
            )
        );
    }

    public static void m_20506855(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.RANDOM_SELECTOR,
                new RandomSelectorConfiguration(
                    new Feature[]{Feature.BIRCH_TREE, Feature.LARGE_OAK_TREE},
                    new Configuration[]{Configuration.NONE, Configuration.NONE},
                    new float[]{0.2F, 0.1F},
                    Feature.OAK_TREE,
                    Configuration.NONE
                ),
                FeatureDecorator.COUNT_EXTRA_HEIGHTMAP,
                new CountWithExtraChanceDecoratorConfiguration(10, 0.1F, 1)
            )
        );
    }

    public static void m_72680430(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.RANDOM_SELECTOR,
                new RandomSelectorConfiguration(
                    new Feature[]{Feature.SUPER_BIRCH_TREE}, new Configuration[]{Configuration.NONE}, new float[]{0.5F}, Feature.BIRCH_TREE, Configuration.NONE
                ),
                FeatureDecorator.COUNT_EXTRA_HEIGHTMAP,
                new CountWithExtraChanceDecoratorConfiguration(10, 0.1F, 1)
            )
        );
    }

    public static void m_34911275(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.RANDOM_SELECTOR,
                new RandomSelectorConfiguration(
                    new Feature[]{Feature.ACACIA_TREE}, new Configuration[]{Configuration.NONE}, new float[]{0.8F}, Feature.OAK_TREE, Configuration.NONE
                ),
                FeatureDecorator.COUNT_EXTRA_HEIGHTMAP,
                new CountWithExtraChanceDecoratorConfiguration(1, 0.1F, 1)
            )
        );
    }

    public static void m_53922694(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.RANDOM_SELECTOR,
                new RandomSelectorConfiguration(
                    new Feature[]{Feature.ACACIA_TREE}, new Configuration[]{Configuration.NONE}, new float[]{0.8F}, Feature.OAK_TREE, Configuration.NONE
                ),
                FeatureDecorator.COUNT_EXTRA_HEIGHTMAP,
                new CountWithExtraChanceDecoratorConfiguration(2, 0.1F, 1)
            )
        );
    }

    public static void m_39545285(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.RANDOM_SELECTOR,
                new RandomSelectorConfiguration(
                    new Feature[]{Feature.SPRUCE_TREE, Feature.LARGE_OAK_TREE},
                    new Configuration[]{Configuration.NONE, Configuration.NONE},
                    new float[]{0.666F, 0.1F},
                    Feature.OAK_TREE,
                    Configuration.NONE
                ),
                FeatureDecorator.COUNT_EXTRA_HEIGHTMAP,
                new CountWithExtraChanceDecoratorConfiguration(0, 0.1F, 1)
            )
        );
    }

    public static void m_76824515(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.RANDOM_SELECTOR,
                new RandomSelectorConfiguration(
                    new Feature[]{Feature.SPRUCE_TREE, Feature.LARGE_OAK_TREE},
                    new Configuration[]{Configuration.NONE, Configuration.NONE},
                    new float[]{0.666F, 0.1F},
                    Feature.OAK_TREE,
                    Configuration.NONE
                ),
                FeatureDecorator.COUNT_EXTRA_HEIGHTMAP,
                new CountWithExtraChanceDecoratorConfiguration(3, 0.1F, 1)
            )
        );
    }

    public static void m_64190164(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.RANDOM_SELECTOR,
                new RandomSelectorConfiguration(
                    new Feature[]{Feature.LARGE_OAK_TREE, Feature.JUNGLE_GROUND_BUSH, Feature.GIANT_JUNGLE_TREE},
                    new Configuration[]{Configuration.NONE, Configuration.NONE, Configuration.NONE},
                    new float[]{0.1F, 0.5F, 0.33333334F},
                    Feature.JUNGLE_TREE,
                    Configuration.NONE
                ),
                FeatureDecorator.COUNT_EXTRA_HEIGHTMAP,
                new CountWithExtraChanceDecoratorConfiguration(50, 0.1F, 1)
            )
        );
    }

    public static void m_88116554(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.RANDOM_SELECTOR,
                new RandomSelectorConfiguration(
                    new Feature[]{Feature.LARGE_OAK_TREE, Feature.JUNGLE_GROUND_BUSH},
                    new Configuration[]{Configuration.NONE, Configuration.NONE},
                    new float[]{0.1F, 0.5F},
                    Feature.JUNGLE_TREE,
                    Configuration.NONE
                ),
                FeatureDecorator.COUNT_EXTRA_HEIGHTMAP,
                new CountWithExtraChanceDecoratorConfiguration(2, 0.1F, 1)
            )
        );
    }

    public static void m_63032180(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.OAK_TREE, Configuration.NONE, FeatureDecorator.COUNT_EXTRA_HEIGHTMAP, new CountWithExtraChanceDecoratorConfiguration(5, 0.1F, 1)
            )
        );
    }

    public static void m_87347794(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.SPRUCE_TREE, Configuration.NONE, FeatureDecorator.COUNT_EXTRA_HEIGHTMAP, new CountWithExtraChanceDecoratorConfiguration(0, 0.1F, 1)
            )
        );
    }

    public static void m_61300044(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.RANDOM_SELECTOR,
                new RandomSelectorConfiguration(
                    new Feature[]{Feature.GIANT_SPRUCE_TREE, Feature.PINE_TREE},
                    new Configuration[]{Configuration.NONE, Configuration.NONE},
                    new float[]{0.33333334F, 0.33333334F},
                    Feature.SPRUCE_TREE,
                    Configuration.NONE
                ),
                FeatureDecorator.COUNT_EXTRA_HEIGHTMAP,
                new CountWithExtraChanceDecoratorConfiguration(10, 0.1F, 1)
            )
        );
    }

    public static void m_98991151(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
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
    }

    public static void m_56676300(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.JUNGLE_GRASS, Configuration.NONE, FeatureDecorator.COUNT_HEIGHTMAP_DOUBLE, new CountDecoratorConfiguration(25))
        );
    }

    public static void m_50952230(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.DOUBLE_PLANT,
                new DoublePlantConfiguration(Blocks.TALL_GRASS.defaultState()),
                FeatureDecorator.COUNT_HEIGHTMAP_32,
                new CountDecoratorConfiguration(7)
            )
        );
    }

    public static void m_83433692(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.GRASS, new GrassConfiguration(Blocks.GRASS.defaultState()), FeatureDecorator.COUNT_HEIGHTMAP_DOUBLE, new CountDecoratorConfiguration(5)
            )
        );
    }

    public static void m_15704195(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.GRASS,
                new GrassConfiguration(Blocks.GRASS.defaultState()),
                FeatureDecorator.COUNT_HEIGHTMAP_DOUBLE,
                new CountDecoratorConfiguration(20)
            )
        );
    }

    public static void m_44672061(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.GRASS, new GrassConfiguration(Blocks.GRASS.defaultState()), FeatureDecorator.COUNT_HEIGHTMAP_DOUBLE, new CountDecoratorConfiguration(1)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.DEAD_BUSH, Configuration.NONE, FeatureDecorator.COUNT_HEIGHTMAP_DOUBLE, new CountDecoratorConfiguration(20))
        );
    }

    public static void m_36375698(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.RANDOM_RANDOM_SELECTOR,
                new RandomRandomSelectorConfiguration(
                    new Feature[]{Feature.DOUBLE_PLANT, Feature.DOUBLE_PLANT, Feature.DOUBLE_PLANT, Feature.f_78858504},
                    new Configuration[]{
                        new DoublePlantConfiguration(Blocks.LILAC.defaultState()),
                        new DoublePlantConfiguration(Blocks.ROSE_BUSH.defaultState()),
                        new DoublePlantConfiguration(Blocks.PEONY.defaultState()),
                        Configuration.NONE
                    },
                    0
                ),
                FeatureDecorator.COUNT_HEIGHTMAP_32,
                new CountDecoratorConfiguration(5)
            )
        );
    }

    public static void m_14414356(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.GRASS, new GrassConfiguration(Blocks.GRASS.defaultState()), FeatureDecorator.COUNT_HEIGHTMAP_DOUBLE, new CountDecoratorConfiguration(2)
            )
        );
    }

    public static void m_93155970(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.SWAMP_TREE, Configuration.NONE, FeatureDecorator.COUNT_EXTRA_HEIGHTMAP, new CountWithExtraChanceDecoratorConfiguration(2, 0.1F, 1)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.SWAMP_FLOWER, Configuration.NONE, FeatureDecorator.COUNT_HEIGHTMAP_32, new CountDecoratorConfiguration(1))
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.GRASS, new GrassConfiguration(Blocks.GRASS.defaultState()), FeatureDecorator.COUNT_HEIGHTMAP_DOUBLE, new CountDecoratorConfiguration(5)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.DEAD_BUSH, Configuration.NONE, FeatureDecorator.COUNT_HEIGHTMAP_DOUBLE, new CountDecoratorConfiguration(1))
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.LILY_PAD, Configuration.NONE, FeatureDecorator.COUNT_HEIGHTMAP_DOUBLE, new CountDecoratorConfiguration(4))
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.BUSH,
                new BushConfiguration(Blocks.BROWN_MUSHROOM.defaultState()),
                FeatureDecorator.COUNT_CHANCE_HEIGHTMAP,
                new CountChanceDecoratorConfiguration(8, 0.25F)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.BUSH,
                new BushConfiguration(Blocks.RED_MUSHROOM.defaultState()),
                FeatureDecorator.COUNT_CHANCE_HEIGHTMAP_DOUBLE,
                new CountChanceDecoratorConfiguration(8, 0.125F)
            )
        );
    }

    public static void m_26963903(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.RANDOM_BOOLEAN_SELECTOR,
                new RandomBooleanSelectorConfiguration(Feature.HUGE_RED_MUSHROOM, Configuration.NONE, Feature.HUGE_BROWN_MUSHROOM, Configuration.NONE),
                FeatureDecorator.COUNT_HEIGHTMAP,
                new CountDecoratorConfiguration(1)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.BUSH,
                new BushConfiguration(Blocks.BROWN_MUSHROOM.defaultState()),
                FeatureDecorator.COUNT_CHANCE_HEIGHTMAP,
                new CountChanceDecoratorConfiguration(1, 0.25F)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.BUSH,
                new BushConfiguration(Blocks.RED_MUSHROOM.defaultState()),
                FeatureDecorator.COUNT_CHANCE_HEIGHTMAP_DOUBLE,
                new CountChanceDecoratorConfiguration(1, 0.125F)
            )
        );
    }

    public static void m_47900058(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.RANDOM_SELECTOR,
                new RandomSelectorConfiguration(
                    new Feature[]{Feature.LARGE_OAK_TREE},
                    new Configuration[]{Configuration.NONE},
                    new float[]{0.33333334F},
                    Feature.OAK_TREE,
                    Configuration.NONE
                ),
                FeatureDecorator.COUNT_EXTRA_HEIGHTMAP,
                new CountWithExtraChanceDecoratorConfiguration(0, 0.05F, 1)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.PLAIN_FLOWER, Configuration.NONE, FeatureDecorator.NOISE_HEIGHTMAP_32, new NoiseDecoratorConfiguration(-0.8, 15, 4))
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.GRASS,
                new GrassConfiguration(Blocks.GRASS.defaultState()),
                FeatureDecorator.NOISE_HEIGHTMAP_DOUBLE,
                new NoiseDecoratorConfiguration(-0.8, 5, 10)
            )
        );
    }

    public static void m_37357634(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.DEAD_BUSH, Configuration.NONE, FeatureDecorator.COUNT_HEIGHTMAP_DOUBLE, new CountDecoratorConfiguration(2))
        );
    }

    public static void m_46971834(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.TAIGA_GRASS, Configuration.NONE, FeatureDecorator.COUNT_HEIGHTMAP_DOUBLE, new CountDecoratorConfiguration(7))
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.DEAD_BUSH, Configuration.NONE, FeatureDecorator.COUNT_HEIGHTMAP_DOUBLE, new CountDecoratorConfiguration(1))
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.BUSH,
                new BushConfiguration(Blocks.BROWN_MUSHROOM.defaultState()),
                FeatureDecorator.COUNT_CHANCE_HEIGHTMAP,
                new CountChanceDecoratorConfiguration(3, 0.25F)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.BUSH,
                new BushConfiguration(Blocks.RED_MUSHROOM.defaultState()),
                FeatureDecorator.COUNT_CHANCE_HEIGHTMAP_DOUBLE,
                new CountChanceDecoratorConfiguration(3, 0.125F)
            )
        );
    }

    public static void m_51338544(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.DEFAULT_FLOWER, Configuration.NONE, FeatureDecorator.COUNT_HEIGHTMAP_32, new CountDecoratorConfiguration(2))
        );
    }

    public static void m_15250951(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.DEFAULT_FLOWER, Configuration.NONE, FeatureDecorator.COUNT_HEIGHTMAP_32, new CountDecoratorConfiguration(4))
        );
    }

    public static void m_92304081(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.GRASS, new GrassConfiguration(Blocks.GRASS.defaultState()), FeatureDecorator.COUNT_HEIGHTMAP_DOUBLE, new CountDecoratorConfiguration(1)
            )
        );
    }

    public static void m_14831834(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.TAIGA_GRASS, Configuration.NONE, FeatureDecorator.COUNT_HEIGHTMAP_DOUBLE, new CountDecoratorConfiguration(1))
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.BUSH,
                new BushConfiguration(Blocks.BROWN_MUSHROOM.defaultState()),
                FeatureDecorator.COUNT_CHANCE_HEIGHTMAP,
                new CountChanceDecoratorConfiguration(1, 0.25F)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.BUSH,
                new BushConfiguration(Blocks.RED_MUSHROOM.defaultState()),
                FeatureDecorator.COUNT_CHANCE_HEIGHTMAP_DOUBLE,
                new CountChanceDecoratorConfiguration(1, 0.125F)
            )
        );
    }

    public static void m_31684536(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.DOUBLE_PLANT,
                new DoublePlantConfiguration(Blocks.TALL_GRASS.defaultState()),
                FeatureDecorator.NOISE_HEIGHTMAP_32,
                new NoiseDecoratorConfiguration(-0.8, 0, 7)
            )
        );
    }

    public static void m_33546810(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.BUSH,
                new BushConfiguration(Blocks.BROWN_MUSHROOM.defaultState()),
                FeatureDecorator.CHANCE_HEIGHTMAP_DOUBLE,
                new ChanceDecoratorConfiguration(4)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.BUSH,
                new BushConfiguration(Blocks.RED_MUSHROOM.defaultState()),
                FeatureDecorator.CHANCE_HEIGHTMAP_DOUBLE,
                new ChanceDecoratorConfiguration(8)
            )
        );
    }

    public static void m_90001889(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.SUGAR_CANE, Configuration.NONE, FeatureDecorator.COUNT_HEIGHTMAP_DOUBLE, new CountDecoratorConfiguration(10))
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.PUMPKIN_PATCH, Configuration.NONE, FeatureDecorator.CHANCE_HEIGHTMAP_DOUBLE, new ChanceDecoratorConfiguration(32))
        );
    }

    public static void m_45749211(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.SUGAR_CANE, Configuration.NONE, FeatureDecorator.COUNT_HEIGHTMAP_DOUBLE, new CountDecoratorConfiguration(13))
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.PUMPKIN_PATCH, Configuration.NONE, FeatureDecorator.CHANCE_HEIGHTMAP_DOUBLE, new ChanceDecoratorConfiguration(32))
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.CACTUS, Configuration.NONE, FeatureDecorator.COUNT_HEIGHTMAP_DOUBLE, new CountDecoratorConfiguration(5))
        );
    }

    public static void m_49408713(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.MELON_PATCH, Configuration.NONE, FeatureDecorator.COUNT_HEIGHTMAP_DOUBLE, new CountDecoratorConfiguration(1))
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.VINES, Configuration.NONE, FeatureDecorator.COUNT_HEIGHT_64, new CountDecoratorConfiguration(50))
        );
    }

    public static void m_62149851(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.SUGAR_CANE, Configuration.NONE, FeatureDecorator.COUNT_HEIGHTMAP_DOUBLE, new CountDecoratorConfiguration(60))
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.PUMPKIN_PATCH, Configuration.NONE, FeatureDecorator.CHANCE_HEIGHTMAP_DOUBLE, new ChanceDecoratorConfiguration(32))
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.CACTUS, Configuration.NONE, FeatureDecorator.COUNT_HEIGHTMAP_DOUBLE, new CountDecoratorConfiguration(10))
        );
    }

    public static void m_76282860(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.SUGAR_CANE, Configuration.NONE, FeatureDecorator.COUNT_HEIGHTMAP_DOUBLE, new CountDecoratorConfiguration(20))
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.PUMPKIN_PATCH, Configuration.NONE, FeatureDecorator.CHANCE_HEIGHTMAP_DOUBLE, new ChanceDecoratorConfiguration(32))
        );
    }

    public static void m_69376076(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            Biome.configureFeature(Feature.DESERT_WELL, Configuration.NONE, FeatureDecorator.CHANCE_HEIGHTMAP, new ChanceDecoratorConfiguration(1000))
        );
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_DECORATION,
            Biome.configureFeature(Feature.FOSSIL, Configuration.NONE, FeatureDecorator.CHANCE_PASSTHROUGH, new ChanceDecoratorConfiguration(64))
        );
    }

    public static void m_26107003(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_DECORATION,
            Biome.configureFeature(Feature.FOSSIL, Configuration.NONE, FeatureDecorator.CHANCE_PASSTHROUGH, new ChanceDecoratorConfiguration(64))
        );
    }

    public static void m_28478921(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.KELP,
                Configuration.NONE,
                FeatureDecorator.TOP_SOLID_HEIGHTMAP_NOISE_BIASED,
                new C_80862044(120, 80.0, 0.0, HeightMap.Type.OCEAN_FLOOR_WORLDGEN)
            )
        );
    }

    public static void m_98397309(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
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
    }

    public static void m_59800761(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.SEA_GRASS, new NoiseCountDecoratorConfiguration(80, 0.3), FeatureDecorator.TOP_SOLID_HEIGHTMAP, DecoratorConfiguration.NONE
            )
        );
    }

    public static void m_08670768(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.SEA_GRASS, new NoiseCountDecoratorConfiguration(80, 0.8), FeatureDecorator.TOP_SOLID_HEIGHTMAP, DecoratorConfiguration.NONE
            )
        );
    }

    public static void m_52012234(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.KELP,
                Configuration.NONE,
                FeatureDecorator.TOP_SOLID_HEIGHTMAP_NOISE_BIASED,
                new C_80862044(80, 80.0, 0.0, HeightMap.Type.OCEAN_FLOOR_WORLDGEN)
            )
        );
    }

    public static void m_27280983(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.LIQUID_FALL,
                new LiquidFallConfiguration(Fluids.WATER.defaultState()),
                FeatureDecorator.COUNT_BIASED_RANGE,
                new CountRangeDecoratorConfiguration(50, 8, 8, 256)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.LIQUID_FALL,
                new LiquidFallConfiguration(Fluids.LAVA.defaultState()),
                FeatureDecorator.COUNT_VERY_BIASED_RANGE,
                new CountRangeDecoratorConfiguration(20, 8, 16, 256)
            )
        );
    }

    public static void m_72614585(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.LOCAL_MODIFICATIONS,
            Biome.configureFeature(
                Feature.ICEBERG, new IcebergConfiguration(Blocks.PACKED_ICE.defaultState()), FeatureDecorator.ICEBERG, new ChanceDecoratorConfiguration(16)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.LOCAL_MODIFICATIONS,
            Biome.configureFeature(
                Feature.ICEBERG, new IcebergConfiguration(Blocks.BLUE_ICE.defaultState()), FeatureDecorator.ICEBERG, new ChanceDecoratorConfiguration(200)
            )
        );
    }

    public static void m_81874370(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            Biome.configureFeature(
                Feature.BLUE_ICE, Configuration.NONE, FeatureDecorator.RANDOM_COUNT_RANGE, new CountRangeDecoratorConfiguration(20, 30, 32, 64)
            )
        );
    }

    public static void m_94087060(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.TOP_LAYER_MODIFICATION,
            Biome.configureFeature(Feature.FREEZE_TOP_LAYER, Configuration.NONE, FeatureDecorator.NOPE, DecoratorConfiguration.NONE)
        );
    }
}

