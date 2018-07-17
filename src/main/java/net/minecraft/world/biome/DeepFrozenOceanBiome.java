package net.minecraft.world.biome;

import com.google.common.collect.Lists;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.fluid.Fluids;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.BushConfiguration;
import net.minecraft.world.gen.feature.DiskConfiguration;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.GrassConfiguration;
import net.minecraft.world.gen.feature.IcebergConfiguration;
import net.minecraft.world.gen.feature.LakeConfiguration;
import net.minecraft.world.gen.feature.LiquidFallConfiguration;
import net.minecraft.world.gen.feature.ProbabilityFeatureConfiguration;
import net.minecraft.world.gen.feature.RandomSelectorConfiguration;
import net.minecraft.world.gen.feature.VeinConfiguration;
import net.minecraft.world.gen.feature.decorator.ChanceDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.CountDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.CountDepthDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.CountRangeDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.CountWithExtraChanceDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.DecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.DungeonsDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.LakeChanceDecoratorConfiguration;
import net.minecraft.world.gen.noise.PerlinSimplexNoise;
import net.minecraft.world.gen.structure.MineshaftConfiguration;
import net.minecraft.world.gen.structure.MineshaftStructure;
import net.minecraft.world.gen.structure.OceanMonumentConfiguration;
import net.minecraft.world.gen.structure.OceanRuinConfiguration;
import net.minecraft.world.gen.structure.OceanRuinStructure;
import net.minecraft.world.gen.structure.ShipwreckConfiguration;
import net.minecraft.world.gen.surface.ConfiguredSurfaceBuilder;

public class DeepFrozenOceanBiome extends Biome {
    protected static final PerlinSimplexNoise FROZEN_TEMPERATURE_NOISE = new PerlinSimplexNoise(new Random(3456L), 3);

    public DeepFrozenOceanBiome() {
        super(
            new Biome.Builder()
                .setSurfaceBuilder(new ConfiguredSurfaceBuilder<>(FROZEN_OCEAN_SURFACE_BUILDER, GRASS_SURFACE_BUILDER_CONFIG))
                .setPrecipitation(Biome.Precipitation.RAIN)
                .setBiomeCategory(Biome.BiomeCategory.OCEAN)
                .setDepth(-1.8F)
                .setScale(0.1F)
                .setTemperature(0.5F)
                .setDownfall(0.5F)
                .setWaterColor(3750089)
                .setWaterFogColor(329011)
                .setParent(null)
        );
        this.addStructure(Feature.OCEAN_RUIN, new OceanRuinConfiguration(OceanRuinStructure.Type.COLD, 0.3F, 0.9F));
        this.addStructure(Feature.OCEAN_MONUMENT, new OceanMonumentConfiguration());
        this.addStructure(Feature.MINESHAFT, new MineshaftConfiguration(0.004, MineshaftStructure.Variant.NORMAL));
        this.addStructure(Feature.SHIPWRECK, new ShipwreckConfiguration(false));
        this.addCarver(GenerationStep.Carving.AIR, configureCarver(CAVE, new ProbabilityFeatureConfiguration(0.06666667F)));
        this.addCarver(GenerationStep.Carving.AIR, configureCarver(RAVINE, new ProbabilityFeatureConfiguration(0.02F)));
        this.addCarver(GenerationStep.Carving.LIQUID, configureCarver(UNDERWATER_RAVINE, new ProbabilityFeatureConfiguration(0.02F)));
        this.addCarver(GenerationStep.Carving.LIQUID, configureCarver(UNDERWATER_CAVE, new ProbabilityFeatureConfiguration(0.06666667F)));
        this.addDefaultFeatures();
        this.addFeature(
            GenerationStep.Decoration.LOCAL_MODIFICATIONS,
            configureFeature(Feature.LAKE, new LakeConfiguration(Blocks.WATER), WATER_LAKE_DECORATOR, new LakeChanceDecoratorConfiguration(4))
        );
        this.addFeature(
            GenerationStep.Decoration.LOCAL_MODIFICATIONS,
            configureFeature(Feature.LAKE, new LakeConfiguration(Blocks.LAVA), LAVA_LAKE_DECORATOR, new LakeChanceDecoratorConfiguration(80))
        );
        this.addFeature(
            GenerationStep.Decoration.LOCAL_MODIFICATIONS,
            configureFeature(
                Feature.ICEBERG, new IcebergConfiguration(Blocks.PACKED_ICE.defaultState()), ICEBERG_DECORATOR, new ChanceDecoratorConfiguration(16)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.LOCAL_MODIFICATIONS,
            configureFeature(
                Feature.ICEBERG, new IcebergConfiguration(Blocks.BLUE_ICE.defaultState()), ICEBERG_DECORATOR, new ChanceDecoratorConfiguration(200)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_STRUCTURES,
            configureFeature(Feature.DUNGEON, Configuration.NONE, DUNGEONS_DECORATOR, new DungeonsDecoratorConfiguration(8))
        );
        this.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            configureFeature(Feature.BLUE_ICE, Configuration.NONE, RANDOM_COUNT_RANGE_DECORATOR, new CountRangeDecoratorConfiguration(20, 30, 32, 64))
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.DEFAULT_REPLACE_PREDICATE, Blocks.DIRT.defaultState(), 33),
                COUNT_RANGE_DECORATOR,
                new CountRangeDecoratorConfiguration(10, 0, 0, 256)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.DEFAULT_REPLACE_PREDICATE, Blocks.GRAVEL.defaultState(), 33),
                COUNT_RANGE_DECORATOR,
                new CountRangeDecoratorConfiguration(8, 0, 0, 256)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.DEFAULT_REPLACE_PREDICATE, Blocks.GRANITE.defaultState(), 33),
                COUNT_RANGE_DECORATOR,
                new CountRangeDecoratorConfiguration(10, 0, 0, 80)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.DEFAULT_REPLACE_PREDICATE, Blocks.DIORITE.defaultState(), 33),
                COUNT_RANGE_DECORATOR,
                new CountRangeDecoratorConfiguration(10, 0, 0, 80)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.DEFAULT_REPLACE_PREDICATE, Blocks.ANDESITE.defaultState(), 33),
                COUNT_RANGE_DECORATOR,
                new CountRangeDecoratorConfiguration(10, 0, 0, 80)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.DEFAULT_REPLACE_PREDICATE, Blocks.COAL_ORE.defaultState(), 17),
                COUNT_RANGE_DECORATOR,
                new CountRangeDecoratorConfiguration(20, 0, 0, 128)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.DEFAULT_REPLACE_PREDICATE, Blocks.IRON_ORE.defaultState(), 9),
                COUNT_RANGE_DECORATOR,
                new CountRangeDecoratorConfiguration(20, 0, 0, 64)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.DEFAULT_REPLACE_PREDICATE, Blocks.GOLD_ORE.defaultState(), 9),
                COUNT_RANGE_DECORATOR,
                new CountRangeDecoratorConfiguration(2, 0, 0, 32)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.DEFAULT_REPLACE_PREDICATE, Blocks.REDSTONE_ORE.defaultState(), 8),
                COUNT_RANGE_DECORATOR,
                new CountRangeDecoratorConfiguration(8, 0, 0, 16)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.DEFAULT_REPLACE_PREDICATE, Blocks.DIAMOND_ORE.defaultState(), 8),
                COUNT_RANGE_DECORATOR,
                new CountRangeDecoratorConfiguration(1, 0, 0, 16)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.DEFAULT_REPLACE_PREDICATE, Blocks.LAPIS_ORE.defaultState(), 7),
                COUNT_DEPTH_AVERAGE_DECORATOR,
                new CountDepthDecoratorConfiguration(1, 16, 16)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.DISK,
                new DiskConfiguration(Blocks.SAND, 7, 2, Lists.newArrayList(Blocks.DIRT, Blocks.GRASS_BLOCK)),
                COUNT_TOP_SOLID_DECORATOR,
                new CountDecoratorConfiguration(3)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.DISK,
                new DiskConfiguration(Blocks.CLAY, 4, 1, Lists.newArrayList(Blocks.DIRT, Blocks.CLAY)),
                COUNT_TOP_SOLID_DECORATOR,
                new CountDecoratorConfiguration(1)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.DISK,
                new DiskConfiguration(Blocks.GRAVEL, 6, 2, Lists.newArrayList(Blocks.DIRT, Blocks.GRASS_BLOCK)),
                COUNT_TOP_SOLID_DECORATOR,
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
                COUNT_EXTRA_HEIGHT_MAP_DECORATOR,
                new CountWithExtraChanceDecoratorConfiguration(0, 0.1F, 1)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFlowerFeature(Feature.DEFAULT_FLOWER, COUNT_HEIGHT_MAP_32_DECORATOR, new CountDecoratorConfiguration(2))
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(
                Feature.GRASS, new GrassConfiguration(Blocks.GRASS.defaultState()), COUNT_HEIGHT_MAP_DOUBLE_DECORATOR, new CountDecoratorConfiguration(1)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(
                Feature.BUSH, new BushConfiguration(Blocks.BROWN_MUSHROOM), CHANCE_HEIGHT_MAP_DOUBLE_DECORATOR, new ChanceDecoratorConfiguration(4)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(Feature.BUSH, new BushConfiguration(Blocks.RED_MUSHROOM), CHANCE_HEIGHT_MAP_DOUBLE_DECORATOR, new ChanceDecoratorConfiguration(8))
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(Feature.SUGAR_CANE, Configuration.NONE, COUNT_HEIGHT_MAP_DOUBLE_DECORATOR, new CountDecoratorConfiguration(10))
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(Feature.PUMPKIN_PATCH, Configuration.NONE, CHANCE_HEIGHT_MAP_DOUBLE_DECORATOR, new ChanceDecoratorConfiguration(32))
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(
                Feature.LIQUID_FALL,
                new LiquidFallConfiguration(Fluids.WATER),
                COUNT_BIASED_RANGE_DECORATOR,
                new CountRangeDecoratorConfiguration(50, 8, 8, 256)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(
                Feature.LIQUID_FALL,
                new LiquidFallConfiguration(Fluids.LAVA),
                COUNT_VERY_BIASED_RANGE_DECORATOR,
                new CountRangeDecoratorConfiguration(20, 8, 16, 256)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.TOP_LAYER_MODIFICATION,
            configureFeature(Feature.FREEZE_TOP_LAYER, Configuration.NONE, NOPE_DECORATOR, DecoratorConfiguration.NONE)
        );
        this.addSpawnEntry(MobCategory.WATER_CREATURE, new Biome.SpawnEntry(EntityType.SQUID, 1, 1, 4));
        this.addSpawnEntry(MobCategory.WATER_CREATURE, new Biome.SpawnEntry(EntityType.SALMON, 15, 1, 5));
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.POLAR_BEAR, 1, 1, 2));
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

    @Override
    public float getTemperature(BlockPos blockPos) {
        float f = this.getTemperature();
        double d = FROZEN_TEMPERATURE_NOISE.getValue(blockPos.getX() * 0.05, blockPos.getZ() * 0.05);
        double e = FOLIAGE_NOISE.getValue(blockPos.getX() * 0.2, blockPos.getZ() * 0.2);
        double g = d + e;
        if (g < 0.3) {
            double h = FOLIAGE_NOISE.getValue(blockPos.getX() * 0.09, blockPos.getZ() * 0.09);
            if (h < 0.8) {
                f = 0.2F;
            }
        }

        if (blockPos.getY() > 64) {
            float i = (float)(TEMPERATURE_NOISE.getValue(blockPos.getX() / 8.0F, blockPos.getZ() / 8.0F) * 4.0);
            return f - (i + blockPos.getY() - 64.0F) * 0.05F / 30.0F;
        } else {
            return f;
        }
    }
}

