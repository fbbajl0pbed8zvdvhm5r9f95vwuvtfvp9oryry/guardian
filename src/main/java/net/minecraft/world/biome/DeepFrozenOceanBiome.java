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
import net.minecraft.world.gen.carver.AbstractWorldCarver;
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
import net.minecraft.world.gen.feature.decorator.FeatureDecorator;
import net.minecraft.world.gen.feature.decorator.LakeChanceDecoratorConfiguration;
import net.minecraft.world.gen.noise.PerlinSimplexNoise;
import net.minecraft.world.gen.structure.MineshaftConfiguration;
import net.minecraft.world.gen.structure.MineshaftStructure;
import net.minecraft.world.gen.structure.OceanRuinConfiguration;
import net.minecraft.world.gen.structure.OceanRuinStructure;
import net.minecraft.world.gen.structure.ShipwreckConfiguration;
import net.minecraft.world.gen.surface.SurfaceBuilder;

public class DeepFrozenOceanBiome extends Biome {
    protected static final PerlinSimplexNoise FROZEN_TEMPERATURE_NOISE = new PerlinSimplexNoise(new Random(3456L), 3);

    public DeepFrozenOceanBiome() {
        super(
            new Biome.Builder()
                .m_6265081(SurfaceBuilder.f_5502787, SurfaceBuilder.f_9995706)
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
        this.addStructure(Feature.OCEAN_MONUMENT, Configuration.NONE);
        this.addStructure(Feature.MINESHAFT, new MineshaftConfiguration(0.004, MineshaftStructure.Variant.NORMAL));
        this.addStructure(Feature.SHIPWRECK, new ShipwreckConfiguration(false));
        this.addCarver(GenerationStep.Carving.AIR, configureCarver(AbstractWorldCarver.f_6096565, new ProbabilityFeatureConfiguration(0.06666667F)));
        this.addCarver(GenerationStep.Carving.AIR, configureCarver(AbstractWorldCarver.f_1474452, new ProbabilityFeatureConfiguration(0.02F)));
        this.addCarver(GenerationStep.Carving.LIQUID, configureCarver(AbstractWorldCarver.f_5525661, new ProbabilityFeatureConfiguration(0.02F)));
        this.addCarver(GenerationStep.Carving.LIQUID, configureCarver(AbstractWorldCarver.f_7529188, new ProbabilityFeatureConfiguration(0.06666667F)));
        this.addDefaultFeatures();
        this.addFeature(
            GenerationStep.Decoration.LOCAL_MODIFICATIONS,
            configureFeature(
                Feature.LAKE, new LakeConfiguration(Blocks.WATER.defaultState()), FeatureDecorator.f_8273670, new LakeChanceDecoratorConfiguration(4)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.LOCAL_MODIFICATIONS,
            configureFeature(
                Feature.LAKE, new LakeConfiguration(Blocks.LAVA.defaultState()), FeatureDecorator.f_9202305, new LakeChanceDecoratorConfiguration(80)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.LOCAL_MODIFICATIONS,
            configureFeature(
                Feature.ICEBERG, new IcebergConfiguration(Blocks.PACKED_ICE.defaultState()), FeatureDecorator.f_8790824, new ChanceDecoratorConfiguration(16)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.LOCAL_MODIFICATIONS,
            configureFeature(
                Feature.ICEBERG, new IcebergConfiguration(Blocks.BLUE_ICE.defaultState()), FeatureDecorator.f_8790824, new ChanceDecoratorConfiguration(200)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_STRUCTURES,
            configureFeature(Feature.DUNGEON, Configuration.NONE, FeatureDecorator.f_3524014, new DungeonsDecoratorConfiguration(8))
        );
        this.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            configureFeature(Feature.BLUE_ICE, Configuration.NONE, FeatureDecorator.f_6184945, new CountRangeDecoratorConfiguration(20, 30, 32, 64))
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_0315627.f_5266490, Blocks.DIRT.defaultState(), 33),
                FeatureDecorator.f_2263920,
                new CountRangeDecoratorConfiguration(10, 0, 0, 256)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_0315627.f_5266490, Blocks.GRAVEL.defaultState(), 33),
                FeatureDecorator.f_2263920,
                new CountRangeDecoratorConfiguration(8, 0, 0, 256)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_0315627.f_5266490, Blocks.GRANITE.defaultState(), 33),
                FeatureDecorator.f_2263920,
                new CountRangeDecoratorConfiguration(10, 0, 0, 80)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_0315627.f_5266490, Blocks.DIORITE.defaultState(), 33),
                FeatureDecorator.f_2263920,
                new CountRangeDecoratorConfiguration(10, 0, 0, 80)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_0315627.f_5266490, Blocks.ANDESITE.defaultState(), 33),
                FeatureDecorator.f_2263920,
                new CountRangeDecoratorConfiguration(10, 0, 0, 80)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_0315627.f_5266490, Blocks.COAL_ORE.defaultState(), 17),
                FeatureDecorator.f_2263920,
                new CountRangeDecoratorConfiguration(20, 0, 0, 128)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_0315627.f_5266490, Blocks.IRON_ORE.defaultState(), 9),
                FeatureDecorator.f_2263920,
                new CountRangeDecoratorConfiguration(20, 0, 0, 64)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_0315627.f_5266490, Blocks.GOLD_ORE.defaultState(), 9),
                FeatureDecorator.f_2263920,
                new CountRangeDecoratorConfiguration(2, 0, 0, 32)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_0315627.f_5266490, Blocks.REDSTONE_ORE.defaultState(), 8),
                FeatureDecorator.f_2263920,
                new CountRangeDecoratorConfiguration(8, 0, 0, 16)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_0315627.f_5266490, Blocks.DIAMOND_ORE.defaultState(), 8),
                FeatureDecorator.f_2263920,
                new CountRangeDecoratorConfiguration(1, 0, 0, 16)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.ORE_VEIN,
                new VeinConfiguration(VeinConfiguration.C_0315627.f_5266490, Blocks.LAPIS_ORE.defaultState(), 7),
                FeatureDecorator.f_3609193,
                new CountDepthDecoratorConfiguration(1, 16, 16)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.DISK,
                new DiskConfiguration(Blocks.SAND.defaultState(), 7, 2, Lists.newArrayList(Blocks.DIRT.defaultState(), Blocks.GRASS_BLOCK.defaultState())),
                FeatureDecorator.f_9797737,
                new CountDecoratorConfiguration(3)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.DISK,
                new DiskConfiguration(Blocks.CLAY.defaultState(), 4, 1, Lists.newArrayList(Blocks.DIRT.defaultState(), Blocks.CLAY.defaultState())),
                FeatureDecorator.f_9797737,
                new CountDecoratorConfiguration(1)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_ORES,
            configureFeature(
                Feature.DISK,
                new DiskConfiguration(Blocks.GRAVEL.defaultState(), 6, 2, Lists.newArrayList(Blocks.DIRT.defaultState(), Blocks.GRASS_BLOCK.defaultState())),
                FeatureDecorator.f_9797737,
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
                FeatureDecorator.f_1181768,
                new CountWithExtraChanceDecoratorConfiguration(0, 0.1F, 1)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(Feature.DEFAULT_FLOWER, Configuration.NONE, FeatureDecorator.f_1116800, new CountDecoratorConfiguration(2))
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(Feature.GRASS, new GrassConfiguration(Blocks.GRASS.defaultState()), FeatureDecorator.f_0467156, new CountDecoratorConfiguration(1))
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(
                Feature.BUSH, new BushConfiguration(Blocks.BROWN_MUSHROOM.defaultState()), FeatureDecorator.f_1582764, new ChanceDecoratorConfiguration(4)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(
                Feature.BUSH, new BushConfiguration(Blocks.RED_MUSHROOM.defaultState()), FeatureDecorator.f_1582764, new ChanceDecoratorConfiguration(8)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(Feature.SUGAR_CANE, Configuration.NONE, FeatureDecorator.f_0467156, new CountDecoratorConfiguration(10))
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(Feature.PUMPKIN_PATCH, Configuration.NONE, FeatureDecorator.f_1582764, new ChanceDecoratorConfiguration(32))
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(
                Feature.LIQUID_FALL,
                new LiquidFallConfiguration(Fluids.WATER.defaultState()),
                FeatureDecorator.f_4792853,
                new CountRangeDecoratorConfiguration(50, 8, 8, 256)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            configureFeature(
                Feature.LIQUID_FALL,
                new LiquidFallConfiguration(Fluids.LAVA.defaultState()),
                FeatureDecorator.f_5659889,
                new CountRangeDecoratorConfiguration(20, 8, 16, 256)
            )
        );
        this.addFeature(
            GenerationStep.Decoration.TOP_LAYER_MODIFICATION,
            configureFeature(Feature.FREEZE_TOP_LAYER, Configuration.NONE, FeatureDecorator.f_7270920, DecoratorConfiguration.NONE)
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

