package net.minecraft.world.biome;

import com.google.common.collect.Lists;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.BlockVeinConfiguration;
import net.minecraft.world.gen.feature.BushConfiguration;
import net.minecraft.world.gen.feature.DiskConfiguration;
import net.minecraft.world.gen.feature.DoublePlantConfiguration;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.LakeConfiguration;
import net.minecraft.world.gen.feature.LiquidFallConfiguration;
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
import net.minecraft.world.gen.feature.decorator.LakeChanceDecoratorConfiguration;
import net.minecraft.world.gen.structure.DesertTempleConfiguration;
import net.minecraft.world.gen.structure.IglooConfiguration;
import net.minecraft.world.gen.structure.JungleTempleConfiguration;
import net.minecraft.world.gen.structure.MansionConfiguration;
import net.minecraft.world.gen.structure.MineshaftConfiguration;
import net.minecraft.world.gen.structure.MineshaftStructure;
import net.minecraft.world.gen.structure.OceanMonumentConfiguration;
import net.minecraft.world.gen.structure.StrongholdConfiguration;
import net.minecraft.world.gen.structure.VillageConfiguration;
import net.minecraft.world.gen.structure.VillagePieces;
import net.minecraft.world.gen.structure.WitchHutConfiguration;

public final class GiantTreeTaigaHillsBiome extends Biome {
    public GiantTreeTaigaHillsBiome() {
        this.surfaceBlock = Blocks.GRASS_BLOCK.defaultState();
        this.subsurfaceBlock = Blocks.DIRT.defaultState();
        this.surfaceBuilder = GIANT_TREE_TAIGA_SURFACE_BUILDER;
        this.biomeCategory = Biome.BiomeCategory.TAIGA;
        this.name = "Mega Taiga Hills";
        this.depth = 0.45F;
        this.scale = 0.3F;
        this.temperature = 0.3F;
        this.downfall = 0.8F;
        this.waterFogColor = 16777215;
        this.addStructure(Feature.MINESHAFT, new MineshaftConfiguration(0.004, MineshaftStructure.Variant.NORMAL));
        this.addStructure(Feature.STRONGHOLD, new StrongholdConfiguration());
        this.addCarver(CAVE);
        this.addCarver(RAVINE);
        this.addFeature(
            GenerationStep.UNDERGROUND_STRUCTURES,
            configureFeature(
                Feature.MINESHAFT, new MineshaftConfiguration(0.004, MineshaftStructure.Variant.NORMAL), NOPE_DECORATOR, DecoratorConfiguration.NONE
            )
        );
        this.addFeature(
            GenerationStep.SURFACE_STRUCTURES,
            configureFeature(Feature.VILLAGE, new VillageConfiguration(0, VillagePieces.Variant.OAK), NOPE_DECORATOR, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.UNDERGROUND_STRUCTURES,
            configureFeature(Feature.STRONGHOLD, new StrongholdConfiguration(), NOPE_DECORATOR, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.SURFACE_STRUCTURES, configureFeature(Feature.WITCH_HUT, new MansionConfiguration(), NOPE_DECORATOR, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.SURFACE_STRUCTURES,
            configureFeature(Feature.DESERT_TEMPLE, new DesertTempleConfiguration(), NOPE_DECORATOR, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.SURFACE_STRUCTURES,
            configureFeature(Feature.JUNGLE_TEMPLE, new JungleTempleConfiguration(), NOPE_DECORATOR, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.SURFACE_STRUCTURES, configureFeature(Feature.IGLOO, new IglooConfiguration(), NOPE_DECORATOR, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.SURFACE_STRUCTURES,
            configureFeature(Feature.OCEAN_MONUMENT, new OceanMonumentConfiguration(), NOPE_DECORATOR, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.SURFACE_STRUCTURES, configureFeature(Feature.MANSION, new WitchHutConfiguration(), NOPE_DECORATOR, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.LOCAL_MODIFICATIONS,
            configureFeature(Feature.LAKE, new LakeConfiguration(Blocks.WATER), WATER_LAKE_DECORATOR, new LakeChanceDecoratorConfiguration(4))
        );
        this.addFeature(
            GenerationStep.LOCAL_MODIFICATIONS,
            configureFeature(Feature.LAKE, new LakeConfiguration(Blocks.LAVA), LAVA_LAKE_DECORATOR, new LakeChanceDecoratorConfiguration(80))
        );
        this.addFeature(
            GenerationStep.UNDERGROUND_STRUCTURES,
            configureFeature(Feature.DUNGEON, Configuration.NONE, DUNGEONS_DECORATOR, new DungeonsDecoratorConfiguration(8))
        );
        this.addFeature(
            GenerationStep.LOCAL_MODIFICATIONS,
            configureFeature(
                Feature.FOREST_ROCK, new BlockVeinConfiguration(Blocks.MOSSY_COBBLESTONE, 0), FOREST_ROCK_DECORATOR, new CountDecoratorConfiguration(3)
            )
        );
        this.addFeature(
            GenerationStep.VEGETAL_DECORATION,
            configureFeature(
                Feature.DOUBLE_PLANT,
                new DoublePlantConfiguration(Blocks.LARGE_FERN.defaultState()),
                COUNT_HEIGHT_MAP_32_DECORATOR,
                new CountDecoratorConfiguration(7)
            )
        );
        this.addFeature(
            GenerationStep.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.DEFAULT_REPLACE_PREDICATE, Blocks.DIRT.defaultState(), 33),
                COUNT_RANGE_DECORATOR,
                new CountRangeDecoratorConfiguration(10, 0, 0, 256)
            )
        );
        this.addFeature(
            GenerationStep.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.DEFAULT_REPLACE_PREDICATE, Blocks.GRAVEL.defaultState(), 33),
                COUNT_RANGE_DECORATOR,
                new CountRangeDecoratorConfiguration(8, 0, 0, 256)
            )
        );
        this.addFeature(
            GenerationStep.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.DEFAULT_REPLACE_PREDICATE, Blocks.GRANITE.defaultState(), 33),
                COUNT_RANGE_DECORATOR,
                new CountRangeDecoratorConfiguration(10, 0, 0, 80)
            )
        );
        this.addFeature(
            GenerationStep.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.DEFAULT_REPLACE_PREDICATE, Blocks.DIORITE.defaultState(), 33),
                COUNT_RANGE_DECORATOR,
                new CountRangeDecoratorConfiguration(10, 0, 0, 80)
            )
        );
        this.addFeature(
            GenerationStep.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.DEFAULT_REPLACE_PREDICATE, Blocks.ANDESITE.defaultState(), 33),
                COUNT_RANGE_DECORATOR,
                new CountRangeDecoratorConfiguration(10, 0, 0, 80)
            )
        );
        this.addFeature(
            GenerationStep.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.DEFAULT_REPLACE_PREDICATE, Blocks.COAL_ORE.defaultState(), 17),
                COUNT_RANGE_DECORATOR,
                new CountRangeDecoratorConfiguration(20, 0, 0, 128)
            )
        );
        this.addFeature(
            GenerationStep.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.DEFAULT_REPLACE_PREDICATE, Blocks.IRON_ORE.defaultState(), 9),
                COUNT_RANGE_DECORATOR,
                new CountRangeDecoratorConfiguration(20, 0, 0, 64)
            )
        );
        this.addFeature(
            GenerationStep.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.DEFAULT_REPLACE_PREDICATE, Blocks.GOLD_ORE.defaultState(), 9),
                COUNT_RANGE_DECORATOR,
                new CountRangeDecoratorConfiguration(2, 0, 0, 32)
            )
        );
        this.addFeature(
            GenerationStep.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.DEFAULT_REPLACE_PREDICATE, Blocks.REDSTONE_ORE.defaultState(), 8),
                COUNT_RANGE_DECORATOR,
                new CountRangeDecoratorConfiguration(8, 0, 0, 16)
            )
        );
        this.addFeature(
            GenerationStep.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.DEFAULT_REPLACE_PREDICATE, Blocks.DIAMOND_ORE.defaultState(), 8),
                COUNT_RANGE_DECORATOR,
                new CountRangeDecoratorConfiguration(1, 0, 0, 16)
            )
        );
        this.addFeature(
            GenerationStep.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.DEFAULT_REPLACE_PREDICATE, Blocks.LAPIS_ORE.defaultState(), 7),
                COUNT_DEPTH_AVERAGE_DECORATOR,
                new CountDepthDecoratorConfiguration(1, 16, 16)
            )
        );
        this.addFeature(
            GenerationStep.UNDERGROUND_ORES,
            configureFeature(
                Feature.DISK,
                new DiskConfiguration(Blocks.SAND, 7, 2, Lists.newArrayList(Blocks.DIRT, Blocks.GRASS_BLOCK)),
                COUNT_TOP_SOLID_DECORATOR,
                new CountDecoratorConfiguration(3)
            )
        );
        this.addFeature(
            GenerationStep.UNDERGROUND_ORES,
            configureFeature(
                Feature.DISK,
                new DiskConfiguration(Blocks.CLAY, 4, 1, Lists.newArrayList(Blocks.DIRT, Blocks.CLAY)),
                COUNT_TOP_SOLID_DECORATOR,
                new CountDecoratorConfiguration(1)
            )
        );
        this.addFeature(
            GenerationStep.UNDERGROUND_ORES,
            configureFeature(
                Feature.DISK,
                new DiskConfiguration(Blocks.GRAVEL, 6, 2, Lists.newArrayList(Blocks.DIRT, Blocks.GRASS_BLOCK)),
                COUNT_TOP_SOLID_DECORATOR,
                new CountDecoratorConfiguration(1)
            )
        );
        this.addFeature(
            GenerationStep.VEGETAL_DECORATION,
            configureFeature(
                Feature.RANDOM_SELECTOR,
                new RandomSelectorConfiguration(
                    new Feature[]{Feature.GIANT_SPRUCE_TREE, Feature.GIANT_PINE_TREE, Feature.PINE_TREE},
                    new Configuration[]{Configuration.NONE, Configuration.NONE, Configuration.NONE},
                    new float[]{0.025641026F, 0.30769232F, 0.33333334F},
                    Feature.SPRUCE_TREE,
                    Configuration.NONE
                ),
                COUNT_EXTRA_HEIGHT_MAP_DECORATOR,
                new CountWithExtraChanceDecoratorConfiguration(10, 0.1F, 1)
            )
        );
        this.addFeature(
            GenerationStep.VEGETAL_DECORATION,
            configureFlowerFeature(Feature.DEFAULT_FLOWER, COUNT_HEIGHT_MAP_32_DECORATOR, new CountDecoratorConfiguration(2))
        );
        this.addFeature(
            GenerationStep.VEGETAL_DECORATION,
            configureFeature(Feature.TAIGA_GRASS, Configuration.NONE, COUNT_HEIGHT_MAP_DOUBLE_DECORATOR, new CountDecoratorConfiguration(7))
        );
        this.addFeature(
            GenerationStep.VEGETAL_DECORATION,
            configureFeature(Feature.DEAD_BUSH, Configuration.NONE, COUNT_HEIGHT_MAP_DOUBLE_DECORATOR, new CountDecoratorConfiguration(1))
        );
        this.addFeature(
            GenerationStep.VEGETAL_DECORATION,
            configureFeature(
                Feature.BUSH, new BushConfiguration(Blocks.BROWN_MUSHROOM), COUNT_CHANCE_HEIGHT_MAP_DECORATOR, new CountChanceDecoratorConfiguration(3, 0.25F)
            )
        );
        this.addFeature(
            GenerationStep.VEGETAL_DECORATION,
            configureFeature(
                Feature.BUSH,
                new BushConfiguration(Blocks.RED_MUSHROOM),
                COUNT_CHANCE_HEIGHT_MAP_DOUBLE_DECORATOR,
                new CountChanceDecoratorConfiguration(3, 0.125F)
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
            GenerationStep.VEGETAL_DECORATION,
            configureFeature(Feature.SUGAR_CANE, Configuration.NONE, COUNT_HEIGHT_MAP_DOUBLE_DECORATOR, new CountDecoratorConfiguration(10))
        );
        this.addFeature(
            GenerationStep.VEGETAL_DECORATION,
            configureFeature(Feature.PUMPKIN_PATCH, Configuration.NONE, CHANCE_HEIGHT_MAP_DOUBLE_DECORATOR, new ChanceDecoratorConfiguration(32))
        );
        this.addFeature(
            GenerationStep.VEGETAL_DECORATION,
            configureFeature(
                Feature.LIQUID_FALL,
                new LiquidFallConfiguration(Blocks.FLOWING_WATER),
                COUNT_BIASED_RANGE_DECORATOR,
                new CountRangeDecoratorConfiguration(50, 8, 8, 256)
            )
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
            GenerationStep.TOP_LAYER_MODIFICATION, configureFeature(Feature.FREEZE_TOP_LAYER, Configuration.NONE, f_08660455, DecoratorConfiguration.NONE)
        );
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.SHEEP, 12, 4, 4));
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.PIG, 10, 4, 4));
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.CHICKEN, 10, 4, 4));
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.COW, 8, 4, 4));
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.WOLF, 8, 4, 4));
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.RABBIT, 4, 2, 3));
        this.addSpawnEntry(MobCategory.WATER_CREATURE, new Biome.SpawnEntry(EntityType.SQUID, 10, 4, 4));
        this.addSpawnEntry(MobCategory.AMBIENT, new Biome.SpawnEntry(EntityType.BAT, 10, 8, 8));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.SPIDER, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ZOMBIE, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.SKELETON, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ZOMBIE_VILLAGER, 25, 1, 1));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.CREEPER, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.SLIME, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ENDERMAN, 10, 1, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.WITCH, 5, 1, 1));
    }
}

