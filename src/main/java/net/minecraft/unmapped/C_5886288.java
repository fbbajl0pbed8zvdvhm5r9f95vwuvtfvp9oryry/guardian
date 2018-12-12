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

public class C_5886288 {
    public static void m_2466334(Biome biome) {
        biome.addCarver(GenerationStep.Carving.AIR, Biome.configureCarver(AbstractWorldCarver.f_6096565, new ProbabilityFeatureConfiguration(0.14285715F)));
        biome.addCarver(GenerationStep.Carving.AIR, Biome.configureCarver(AbstractWorldCarver.f_1474452, new ProbabilityFeatureConfiguration(0.02F)));
    }

    public static void m_3047353(Biome biome) {
        biome.addCarver(GenerationStep.Carving.AIR, Biome.configureCarver(AbstractWorldCarver.f_6096565, new ProbabilityFeatureConfiguration(0.06666667F)));
        biome.addCarver(GenerationStep.Carving.AIR, Biome.configureCarver(AbstractWorldCarver.f_1474452, new ProbabilityFeatureConfiguration(0.02F)));
        biome.addCarver(GenerationStep.Carving.LIQUID, Biome.configureCarver(AbstractWorldCarver.f_5525661, new ProbabilityFeatureConfiguration(0.02F)));
        biome.addCarver(GenerationStep.Carving.LIQUID, Biome.configureCarver(AbstractWorldCarver.f_7529188, new ProbabilityFeatureConfiguration(0.06666667F)));
    }

    public static void m_2771005(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_STRUCTURES,
            Biome.configureFeature(
                Feature.MINESHAFT,
                new MineshaftConfiguration(0.004F, MineshaftStructure.Variant.NORMAL),
                FeatureDecorator.f_7270920,
                DecoratorConfiguration.NONE
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            Biome.configureFeature(
                Feature.VILLAGE, new VillageConfiguration(0, VillagePieces.Variant.OAK), FeatureDecorator.f_7270920, DecoratorConfiguration.NONE
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            Biome.configureFeature(Feature.f_1389645, new C_8814697(0.004), FeatureDecorator.f_7270920, DecoratorConfiguration.NONE)
        );
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_STRUCTURES,
            Biome.configureFeature(Feature.STRONGHOLD, Configuration.NONE, FeatureDecorator.f_7270920, DecoratorConfiguration.NONE)
        );
        biome.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            Biome.configureFeature(Feature.WITCH_HUT, Configuration.NONE, FeatureDecorator.f_7270920, DecoratorConfiguration.NONE)
        );
        biome.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            Biome.configureFeature(Feature.DESERT_TEMPLE, Configuration.NONE, FeatureDecorator.f_7270920, DecoratorConfiguration.NONE)
        );
        biome.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            Biome.configureFeature(Feature.JUNGLE_TEMPLE, Configuration.NONE, FeatureDecorator.f_7270920, DecoratorConfiguration.NONE)
        );
        biome.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            Biome.configureFeature(Feature.IGLOO, Configuration.NONE, FeatureDecorator.f_7270920, DecoratorConfiguration.NONE)
        );
        biome.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            Biome.configureFeature(Feature.SHIPWRECK, new ShipwreckConfiguration(false), FeatureDecorator.f_7270920, DecoratorConfiguration.NONE)
        );
        biome.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            Biome.configureFeature(Feature.OCEAN_MONUMENT, Configuration.NONE, FeatureDecorator.f_7270920, DecoratorConfiguration.NONE)
        );
        biome.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            Biome.configureFeature(Feature.MANSION, Configuration.NONE, FeatureDecorator.f_7270920, DecoratorConfiguration.NONE)
        );
        biome.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            Biome.configureFeature(
                Feature.OCEAN_RUIN,
                new OceanRuinConfiguration(OceanRuinStructure.Type.COLD, 0.3F, 0.9F),
                FeatureDecorator.f_7270920,
                DecoratorConfiguration.NONE
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_STRUCTURES,
            Biome.configureFeature(Feature.BURIED_TREASURE, new BuriedTreasureConfiguration(0.01F), FeatureDecorator.f_7270920, DecoratorConfiguration.NONE)
        );
        biome.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            Biome.configureFeature(Feature.f_3430537, new C_3146632("village/plains/town_centers", 6), FeatureDecorator.f_7270920, DecoratorConfiguration.NONE)
        );
    }

    public static void m_8843547(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.LOCAL_MODIFICATIONS,
            Biome.configureFeature(
                Feature.LAKE, new LakeConfiguration(Blocks.WATER.defaultState()), FeatureDecorator.f_8273670, new LakeChanceDecoratorConfiguration(4)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.LOCAL_MODIFICATIONS,
            Biome.configureFeature(
                Feature.LAKE, new LakeConfiguration(Blocks.LAVA.defaultState()), FeatureDecorator.f_9202305, new LakeChanceDecoratorConfiguration(80)
            )
        );
    }

    public static void m_8345169(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.LOCAL_MODIFICATIONS,
            Biome.configureFeature(
                Feature.LAKE, new LakeConfiguration(Blocks.LAVA.defaultState()), FeatureDecorator.f_9202305, new LakeChanceDecoratorConfiguration(80)
            )
        );
    }

    public static void m_4258068(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_STRUCTURES,
            Biome.configureFeature(Feature.DUNGEON, Configuration.NONE, FeatureDecorator.f_3524014, new DungeonsDecoratorConfiguration(8))
        );
    }

    public static void m_6260185(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_0315627.f_5266490, Blocks.DIRT.defaultState(), 33),
                FeatureDecorator.f_2263920,
                new CountRangeDecoratorConfiguration(10, 0, 0, 256)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_0315627.f_5266490, Blocks.GRAVEL.defaultState(), 33),
                FeatureDecorator.f_2263920,
                new CountRangeDecoratorConfiguration(8, 0, 0, 256)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_0315627.f_5266490, Blocks.GRANITE.defaultState(), 33),
                FeatureDecorator.f_2263920,
                new CountRangeDecoratorConfiguration(10, 0, 0, 80)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_0315627.f_5266490, Blocks.DIORITE.defaultState(), 33),
                FeatureDecorator.f_2263920,
                new CountRangeDecoratorConfiguration(10, 0, 0, 80)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_0315627.f_5266490, Blocks.ANDESITE.defaultState(), 33),
                FeatureDecorator.f_2263920,
                new CountRangeDecoratorConfiguration(10, 0, 0, 80)
            )
        );
    }

    public static void m_8708711(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_0315627.f_5266490, Blocks.COAL_ORE.defaultState(), 17),
                FeatureDecorator.f_2263920,
                new CountRangeDecoratorConfiguration(20, 0, 0, 128)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_0315627.f_5266490, Blocks.IRON_ORE.defaultState(), 9),
                FeatureDecorator.f_2263920,
                new CountRangeDecoratorConfiguration(20, 0, 0, 64)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_0315627.f_5266490, Blocks.GOLD_ORE.defaultState(), 9),
                FeatureDecorator.f_2263920,
                new CountRangeDecoratorConfiguration(2, 0, 0, 32)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_0315627.f_5266490, Blocks.REDSTONE_ORE.defaultState(), 8),
                FeatureDecorator.f_2263920,
                new CountRangeDecoratorConfiguration(8, 0, 0, 16)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_0315627.f_5266490, Blocks.DIAMOND_ORE.defaultState(), 8),
                FeatureDecorator.f_2263920,
                new CountRangeDecoratorConfiguration(1, 0, 0, 16)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_0315627.f_5266490, Blocks.LAPIS_ORE.defaultState(), 7),
                FeatureDecorator.f_3609193,
                new CountDepthDecoratorConfiguration(1, 16, 16)
            )
        );
    }

    public static void m_5403995(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_0315627.f_5266490, Blocks.GOLD_ORE.defaultState(), 9),
                FeatureDecorator.f_2263920,
                new CountRangeDecoratorConfiguration(20, 32, 32, 80)
            )
        );
    }

    public static void m_7984569(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.EMERALD_ORE,
                new ReplaceBlockConfiguration(Blocks.STONE.defaultState(), Blocks.EMERALD_ORE.defaultState()),
                FeatureDecorator.f_6404862,
                DecoratorConfiguration.NONE
            )
        );
    }

    public static void m_8801414(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_DECORATION,
            Biome.configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_0315627.f_5266490, Blocks.INFESTED_STONE.defaultState(), 9),
                FeatureDecorator.f_2263920,
                new CountRangeDecoratorConfiguration(7, 0, 0, 64)
            )
        );
    }

    public static void m_0424815(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.DISK,
                new DiskConfiguration(Blocks.SAND.defaultState(), 7, 2, Lists.newArrayList(Blocks.DIRT.defaultState(), Blocks.GRASS_BLOCK.defaultState())),
                FeatureDecorator.f_9797737,
                new CountDecoratorConfiguration(3)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.DISK,
                new DiskConfiguration(Blocks.CLAY.defaultState(), 4, 1, Lists.newArrayList(Blocks.DIRT.defaultState(), Blocks.CLAY.defaultState())),
                FeatureDecorator.f_9797737,
                new CountDecoratorConfiguration(1)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.DISK,
                new DiskConfiguration(Blocks.GRAVEL.defaultState(), 6, 2, Lists.newArrayList(Blocks.DIRT.defaultState(), Blocks.GRASS_BLOCK.defaultState())),
                FeatureDecorator.f_9797737,
                new CountDecoratorConfiguration(1)
            )
        );
    }

    public static void m_7513785(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            Biome.configureFeature(
                Feature.DISK,
                new DiskConfiguration(Blocks.CLAY.defaultState(), 4, 1, Lists.newArrayList(Blocks.DIRT.defaultState(), Blocks.CLAY.defaultState())),
                FeatureDecorator.f_9797737,
                new CountDecoratorConfiguration(1)
            )
        );
    }

    public static void m_6017080(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.LOCAL_MODIFICATIONS,
            Biome.configureFeature(
                Feature.FOREST_ROCK,
                new BlockVeinConfiguration(Blocks.MOSSY_COBBLESTONE.defaultState(), 0),
                FeatureDecorator.f_5249749,
                new CountDecoratorConfiguration(3)
            )
        );
    }

    public static void m_2258522(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.DOUBLE_PLANT,
                new DoublePlantConfiguration(Blocks.LARGE_FERN.defaultState()),
                FeatureDecorator.f_1116800,
                new CountDecoratorConfiguration(7)
            )
        );
    }

    public static void m_5543333(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.f_6261781, Configuration.NONE, FeatureDecorator.f_1582764, new ChanceDecoratorConfiguration(12))
        );
    }

    public static void m_5184631(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.f_6261781, Configuration.NONE, FeatureDecorator.f_0467156, new CountDecoratorConfiguration(1))
        );
    }

    public static void m_9316525(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.f_9566553, new ProbabilityFeatureConfiguration(0.0F), FeatureDecorator.f_0467156, new CountDecoratorConfiguration(16)
            )
        );
    }

    public static void m_6341433(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.f_9566553,
                new ProbabilityFeatureConfiguration(0.2F),
                FeatureDecorator.f_8862290,
                new C_7604176(160, 80.0, 0.3, HeightMap.Type.WORLD_SURFACE_WORLDGEN)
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
                FeatureDecorator.f_1181768,
                new CountWithExtraChanceDecoratorConfiguration(30, 0.1F, 1)
            )
        );
    }

    public static void m_2890691(Biome biome) {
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
                FeatureDecorator.f_1181768,
                new CountWithExtraChanceDecoratorConfiguration(10, 0.1F, 1)
            )
        );
    }

    public static void m_9185337(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.RANDOM_SELECTOR,
                new RandomSelectorConfiguration(
                    new Feature[]{Feature.LARGE_OAK_TREE}, new Configuration[]{Configuration.NONE}, new float[]{0.1F}, Feature.OAK_TREE, Configuration.NONE
                ),
                FeatureDecorator.f_1181768,
                new CountWithExtraChanceDecoratorConfiguration(0, 0.1F, 1)
            )
        );
    }

    public static void m_7228618(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.BIRCH_TREE, Configuration.NONE, FeatureDecorator.f_1181768, new CountWithExtraChanceDecoratorConfiguration(10, 0.1F, 1)
            )
        );
    }

    public static void m_4795244(Biome biome) {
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
                FeatureDecorator.f_1181768,
                new CountWithExtraChanceDecoratorConfiguration(10, 0.1F, 1)
            )
        );
    }

    public static void m_7276861(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.RANDOM_SELECTOR,
                new RandomSelectorConfiguration(
                    new Feature[]{Feature.SUPER_BIRCH_TREE}, new Configuration[]{Configuration.NONE}, new float[]{0.5F}, Feature.BIRCH_TREE, Configuration.NONE
                ),
                FeatureDecorator.f_1181768,
                new CountWithExtraChanceDecoratorConfiguration(10, 0.1F, 1)
            )
        );
    }

    public static void m_2344507(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.RANDOM_SELECTOR,
                new RandomSelectorConfiguration(
                    new Feature[]{Feature.ACACIA_TREE}, new Configuration[]{Configuration.NONE}, new float[]{0.8F}, Feature.OAK_TREE, Configuration.NONE
                ),
                FeatureDecorator.f_1181768,
                new CountWithExtraChanceDecoratorConfiguration(1, 0.1F, 1)
            )
        );
    }

    public static void m_3034949(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.RANDOM_SELECTOR,
                new RandomSelectorConfiguration(
                    new Feature[]{Feature.ACACIA_TREE}, new Configuration[]{Configuration.NONE}, new float[]{0.8F}, Feature.OAK_TREE, Configuration.NONE
                ),
                FeatureDecorator.f_1181768,
                new CountWithExtraChanceDecoratorConfiguration(2, 0.1F, 1)
            )
        );
    }

    public static void m_8436527(Biome biome) {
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
                FeatureDecorator.f_1181768,
                new CountWithExtraChanceDecoratorConfiguration(0, 0.1F, 1)
            )
        );
    }

    public static void m_3618141(Biome biome) {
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
                FeatureDecorator.f_1181768,
                new CountWithExtraChanceDecoratorConfiguration(3, 0.1F, 1)
            )
        );
    }

    public static void m_0363819(Biome biome) {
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
                FeatureDecorator.f_1181768,
                new CountWithExtraChanceDecoratorConfiguration(50, 0.1F, 1)
            )
        );
    }

    public static void m_1168419(Biome biome) {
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
                FeatureDecorator.f_1181768,
                new CountWithExtraChanceDecoratorConfiguration(2, 0.1F, 1)
            )
        );
    }

    public static void m_4147943(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.OAK_TREE, Configuration.NONE, FeatureDecorator.f_1181768, new CountWithExtraChanceDecoratorConfiguration(5, 0.1F, 1))
        );
    }

    public static void m_1082755(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.SPRUCE_TREE, Configuration.NONE, FeatureDecorator.f_1181768, new CountWithExtraChanceDecoratorConfiguration(0, 0.1F, 1)
            )
        );
    }

    public static void m_7229042(Biome biome) {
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
                FeatureDecorator.f_1181768,
                new CountWithExtraChanceDecoratorConfiguration(10, 0.1F, 1)
            )
        );
    }

    public static void m_2482652(Biome biome) {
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
                FeatureDecorator.f_1181768,
                new CountWithExtraChanceDecoratorConfiguration(10, 0.1F, 1)
            )
        );
    }

    public static void m_7548793(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.JUNGLE_GRASS, Configuration.NONE, FeatureDecorator.f_0467156, new CountDecoratorConfiguration(25))
        );
    }

    public static void m_0393745(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.DOUBLE_PLANT,
                new DoublePlantConfiguration(Blocks.TALL_GRASS.defaultState()),
                FeatureDecorator.f_1116800,
                new CountDecoratorConfiguration(7)
            )
        );
    }

    public static void m_1972824(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.GRASS, new GrassConfiguration(Blocks.GRASS.defaultState()), FeatureDecorator.f_0467156, new CountDecoratorConfiguration(5)
            )
        );
    }

    public static void m_2710491(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.GRASS, new GrassConfiguration(Blocks.GRASS.defaultState()), FeatureDecorator.f_0467156, new CountDecoratorConfiguration(20)
            )
        );
    }

    public static void m_5108288(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.GRASS, new GrassConfiguration(Blocks.GRASS.defaultState()), FeatureDecorator.f_0467156, new CountDecoratorConfiguration(1)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.DEAD_BUSH, Configuration.NONE, FeatureDecorator.f_0467156, new CountDecoratorConfiguration(20))
        );
    }

    public static void m_1900179(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.RANDOM_RANDOM_SELECTOR,
                new RandomRandomSelectorConfiguration(
                    new Feature[]{Feature.DOUBLE_PLANT, Feature.DOUBLE_PLANT, Feature.DOUBLE_PLANT, Feature.f_1359788},
                    new Configuration[]{
                        new DoublePlantConfiguration(Blocks.LILAC.defaultState()),
                        new DoublePlantConfiguration(Blocks.ROSE_BUSH.defaultState()),
                        new DoublePlantConfiguration(Blocks.PEONY.defaultState()),
                        Configuration.NONE
                    },
                    0
                ),
                FeatureDecorator.f_1116800,
                new CountDecoratorConfiguration(5)
            )
        );
    }

    public static void m_6581245(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.GRASS, new GrassConfiguration(Blocks.GRASS.defaultState()), FeatureDecorator.f_0467156, new CountDecoratorConfiguration(2)
            )
        );
    }

    public static void m_1611430(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.SWAMP_TREE, Configuration.NONE, FeatureDecorator.f_1181768, new CountWithExtraChanceDecoratorConfiguration(2, 0.1F, 1)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.SWAMP_FLOWER, Configuration.NONE, FeatureDecorator.f_1116800, new CountDecoratorConfiguration(1))
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.GRASS, new GrassConfiguration(Blocks.GRASS.defaultState()), FeatureDecorator.f_0467156, new CountDecoratorConfiguration(5)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.DEAD_BUSH, Configuration.NONE, FeatureDecorator.f_0467156, new CountDecoratorConfiguration(1))
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.LILY_PAD, Configuration.NONE, FeatureDecorator.f_0467156, new CountDecoratorConfiguration(4))
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.BUSH,
                new BushConfiguration(Blocks.BROWN_MUSHROOM.defaultState()),
                FeatureDecorator.f_6342200,
                new CountChanceDecoratorConfiguration(8, 0.25F)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.BUSH,
                new BushConfiguration(Blocks.RED_MUSHROOM.defaultState()),
                FeatureDecorator.f_7235401,
                new CountChanceDecoratorConfiguration(8, 0.125F)
            )
        );
    }

    public static void m_9154869(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.RANDOM_BOOLEAN_SELECTOR,
                new RandomBooleanSelectorConfiguration(Feature.HUGE_RED_MUSHROOM, Configuration.NONE, Feature.HUGE_BROWN_MUSHROOM, Configuration.NONE),
                FeatureDecorator.f_0340796,
                new CountDecoratorConfiguration(1)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.BUSH,
                new BushConfiguration(Blocks.BROWN_MUSHROOM.defaultState()),
                FeatureDecorator.f_6342200,
                new CountChanceDecoratorConfiguration(1, 0.25F)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.BUSH,
                new BushConfiguration(Blocks.RED_MUSHROOM.defaultState()),
                FeatureDecorator.f_7235401,
                new CountChanceDecoratorConfiguration(1, 0.125F)
            )
        );
    }

    public static void m_4436433(Biome biome) {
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
                FeatureDecorator.f_1181768,
                new CountWithExtraChanceDecoratorConfiguration(0, 0.05F, 1)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.PLAIN_FLOWER, Configuration.NONE, FeatureDecorator.f_0087368, new NoiseDecoratorConfiguration(-0.8, 15, 4))
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.GRASS, new GrassConfiguration(Blocks.GRASS.defaultState()), FeatureDecorator.f_7751086, new NoiseDecoratorConfiguration(-0.8, 5, 10)
            )
        );
    }

    public static void m_0725660(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.DEAD_BUSH, Configuration.NONE, FeatureDecorator.f_0467156, new CountDecoratorConfiguration(2))
        );
    }

    public static void m_5266646(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.TAIGA_GRASS, Configuration.NONE, FeatureDecorator.f_0467156, new CountDecoratorConfiguration(7))
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.DEAD_BUSH, Configuration.NONE, FeatureDecorator.f_0467156, new CountDecoratorConfiguration(1))
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.BUSH,
                new BushConfiguration(Blocks.BROWN_MUSHROOM.defaultState()),
                FeatureDecorator.f_6342200,
                new CountChanceDecoratorConfiguration(3, 0.25F)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.BUSH,
                new BushConfiguration(Blocks.RED_MUSHROOM.defaultState()),
                FeatureDecorator.f_7235401,
                new CountChanceDecoratorConfiguration(3, 0.125F)
            )
        );
    }

    public static void m_4178229(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.DEFAULT_FLOWER, Configuration.NONE, FeatureDecorator.f_1116800, new CountDecoratorConfiguration(2))
        );
    }

    public static void m_2114092(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.DEFAULT_FLOWER, Configuration.NONE, FeatureDecorator.f_1116800, new CountDecoratorConfiguration(4))
        );
    }

    public static void m_1217114(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.GRASS, new GrassConfiguration(Blocks.GRASS.defaultState()), FeatureDecorator.f_0467156, new CountDecoratorConfiguration(1)
            )
        );
    }

    public static void m_4094175(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.TAIGA_GRASS, Configuration.NONE, FeatureDecorator.f_0467156, new CountDecoratorConfiguration(1))
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.BUSH,
                new BushConfiguration(Blocks.BROWN_MUSHROOM.defaultState()),
                FeatureDecorator.f_6342200,
                new CountChanceDecoratorConfiguration(1, 0.25F)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.BUSH,
                new BushConfiguration(Blocks.RED_MUSHROOM.defaultState()),
                FeatureDecorator.f_7235401,
                new CountChanceDecoratorConfiguration(1, 0.125F)
            )
        );
    }

    public static void m_5080160(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.DOUBLE_PLANT,
                new DoublePlantConfiguration(Blocks.TALL_GRASS.defaultState()),
                FeatureDecorator.f_0087368,
                new NoiseDecoratorConfiguration(-0.8, 0, 7)
            )
        );
    }

    public static void m_9333235(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.BUSH, new BushConfiguration(Blocks.BROWN_MUSHROOM.defaultState()), FeatureDecorator.f_1582764, new ChanceDecoratorConfiguration(4)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.BUSH, new BushConfiguration(Blocks.RED_MUSHROOM.defaultState()), FeatureDecorator.f_1582764, new ChanceDecoratorConfiguration(8)
            )
        );
    }

    public static void m_1859333(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.SUGAR_CANE, Configuration.NONE, FeatureDecorator.f_0467156, new CountDecoratorConfiguration(10))
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.PUMPKIN_PATCH, Configuration.NONE, FeatureDecorator.f_1582764, new ChanceDecoratorConfiguration(32))
        );
    }

    public static void m_4672061(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.SUGAR_CANE, Configuration.NONE, FeatureDecorator.f_0467156, new CountDecoratorConfiguration(13))
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.PUMPKIN_PATCH, Configuration.NONE, FeatureDecorator.f_1582764, new ChanceDecoratorConfiguration(32))
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.CACTUS, Configuration.NONE, FeatureDecorator.f_0467156, new CountDecoratorConfiguration(5))
        );
    }

    public static void m_1900617(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.MELON_PATCH, Configuration.NONE, FeatureDecorator.f_0467156, new CountDecoratorConfiguration(1))
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.VINES, Configuration.NONE, FeatureDecorator.f_2043174, new CountDecoratorConfiguration(50))
        );
    }

    public static void m_4471136(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.SUGAR_CANE, Configuration.NONE, FeatureDecorator.f_0467156, new CountDecoratorConfiguration(60))
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.PUMPKIN_PATCH, Configuration.NONE, FeatureDecorator.f_1582764, new ChanceDecoratorConfiguration(32))
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.CACTUS, Configuration.NONE, FeatureDecorator.f_0467156, new CountDecoratorConfiguration(10))
        );
    }

    public static void m_5890307(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.SUGAR_CANE, Configuration.NONE, FeatureDecorator.f_0467156, new CountDecoratorConfiguration(20))
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.PUMPKIN_PATCH, Configuration.NONE, FeatureDecorator.f_1582764, new ChanceDecoratorConfiguration(32))
        );
    }

    public static void m_5991104(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            Biome.configureFeature(Feature.DESERT_WELL, Configuration.NONE, FeatureDecorator.f_7298459, new ChanceDecoratorConfiguration(1000))
        );
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_DECORATION,
            Biome.configureFeature(Feature.FOSSIL, Configuration.NONE, FeatureDecorator.f_7132911, new ChanceDecoratorConfiguration(64))
        );
    }

    public static void m_0398122(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.UNDERGROUND_DECORATION,
            Biome.configureFeature(Feature.FOSSIL, Configuration.NONE, FeatureDecorator.f_7132911, new ChanceDecoratorConfiguration(64))
        );
    }

    public static void m_6315756(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.KELP, Configuration.NONE, FeatureDecorator.f_8862290, new C_7604176(120, 80.0, 0.0, HeightMap.Type.OCEAN_FLOOR_WORLDGEN)
            )
        );
    }

    public static void m_8867100(Biome biome) {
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
                FeatureDecorator.f_5599137,
                new CarvingMaskDecoratorConfiguration(GenerationStep.Carving.LIQUID, 0.1F)
            )
        );
    }

    public static void m_9718825(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.SEA_GRASS, new NoiseCountDecoratorConfiguration(80, 0.3), FeatureDecorator.f_4720087, DecoratorConfiguration.NONE)
        );
    }

    public static void m_4036537(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(Feature.SEA_GRASS, new NoiseCountDecoratorConfiguration(80, 0.8), FeatureDecorator.f_4720087, DecoratorConfiguration.NONE)
        );
    }

    public static void m_0208493(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.KELP, Configuration.NONE, FeatureDecorator.f_8862290, new C_7604176(80, 80.0, 0.0, HeightMap.Type.OCEAN_FLOOR_WORLDGEN)
            )
        );
    }

    public static void m_9860673(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.LIQUID_FALL,
                new LiquidFallConfiguration(Fluids.WATER.defaultState()),
                FeatureDecorator.f_4792853,
                new CountRangeDecoratorConfiguration(50, 8, 8, 256)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            Biome.configureFeature(
                Feature.LIQUID_FALL,
                new LiquidFallConfiguration(Fluids.LAVA.defaultState()),
                FeatureDecorator.f_5659889,
                new CountRangeDecoratorConfiguration(20, 8, 16, 256)
            )
        );
    }

    public static void m_5039013(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.LOCAL_MODIFICATIONS,
            Biome.configureFeature(
                Feature.ICEBERG, new IcebergConfiguration(Blocks.PACKED_ICE.defaultState()), FeatureDecorator.f_8790824, new ChanceDecoratorConfiguration(16)
            )
        );
        biome.addFeature(
            GenerationStep.Decoration.LOCAL_MODIFICATIONS,
            Biome.configureFeature(
                Feature.ICEBERG, new IcebergConfiguration(Blocks.BLUE_ICE.defaultState()), FeatureDecorator.f_8790824, new ChanceDecoratorConfiguration(200)
            )
        );
    }

    public static void m_6038291(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            Biome.configureFeature(Feature.BLUE_ICE, Configuration.NONE, FeatureDecorator.f_6184945, new CountRangeDecoratorConfiguration(20, 30, 32, 64))
        );
    }

    public static void m_9392421(Biome biome) {
        biome.addFeature(
            GenerationStep.Decoration.TOP_LAYER_MODIFICATION,
            Biome.configureFeature(Feature.FREEZE_TOP_LAYER, Configuration.NONE, FeatureDecorator.f_7270920, DecoratorConfiguration.NONE)
        );
    }
}

