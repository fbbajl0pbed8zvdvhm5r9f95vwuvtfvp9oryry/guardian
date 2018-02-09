package net.minecraft.world.biome;

import com.google.common.collect.Lists;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.BushConfiguration;
import net.minecraft.world.gen.feature.DiskConfiguration;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.GrassConfiguration;
import net.minecraft.world.gen.feature.LakeConfiguration;
import net.minecraft.world.gen.feature.LiquidFallConfiguration;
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

public final class SwampBiome extends Biome {
    protected SwampBiome() {
        this.surfaceBlock = Blocks.GRASS_BLOCK.defaultState();
        this.subsurfaceBlock = Blocks.DIRT.defaultState();
        this.surfaceBuilder = SWAMP_SURFACE_BUILDER;
        this.biomeCategory = Biome.BiomeCategory.SWAMP;
        this.name = "Swampland";
        this.depth = -0.2F;
        this.scale = 0.1F;
        this.temperature = 0.8F;
        this.downfall = 0.9F;
        this.waterFogColor = 14745518;
        this.addStructure(Feature.WITCH_HUT, new MansionConfiguration());
        this.addStructure(Feature.MINESHAFT, new MineshaftConfiguration(0.004, MineshaftStructure.Variant.NORMAL));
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
                new DiskConfiguration(Blocks.CLAY, 4, 1, Lists.newArrayList(Blocks.DIRT, Blocks.CLAY)),
                COUNT_TOP_SOLID_DECORATOR,
                new CountDecoratorConfiguration(1)
            )
        );
        this.addFeature(
            GenerationStep.VEGETAL_DECORATION,
            configureFeature(
                Feature.SWAMP_TREE, Configuration.NONE, COUNT_EXTRA_HEIGHT_MAP_DECORATOR, new CountWithExtraChanceDecoratorConfiguration(2, 0.1F, 1)
            )
        );
        this.addFeature(
            GenerationStep.VEGETAL_DECORATION, configureFlowerFeature(Feature.SWAMP_FLOWER, COUNT_HEIGHT_MAP_32_DECORATOR, new CountDecoratorConfiguration(1))
        );
        this.addFeature(
            GenerationStep.VEGETAL_DECORATION,
            configureFeature(
                Feature.GRASS, new GrassConfiguration(Blocks.GRASS.defaultState()), COUNT_HEIGHT_MAP_DOUBLE_DECORATOR, new CountDecoratorConfiguration(5)
            )
        );
        this.addFeature(
            GenerationStep.VEGETAL_DECORATION,
            configureFeature(Feature.DEAD_BUSH, Configuration.NONE, COUNT_HEIGHT_MAP_DOUBLE_DECORATOR, new CountDecoratorConfiguration(1))
        );
        this.addFeature(
            GenerationStep.VEGETAL_DECORATION,
            configureFeature(Feature.LILY_PAD, Configuration.NONE, COUNT_HEIGHT_MAP_DOUBLE_DECORATOR, new CountDecoratorConfiguration(4))
        );
        this.addFeature(
            GenerationStep.VEGETAL_DECORATION,
            configureFeature(
                Feature.BUSH, new BushConfiguration(Blocks.BROWN_MUSHROOM), COUNT_CHANCE_HEIGHT_MAP_DECORATOR, new CountChanceDecoratorConfiguration(8, 0.25F)
            )
        );
        this.addFeature(
            GenerationStep.VEGETAL_DECORATION,
            configureFeature(
                Feature.BUSH,
                new BushConfiguration(Blocks.RED_MUSHROOM),
                COUNT_CHANCE_HEIGHT_MAP_DOUBLE_DECORATOR,
                new CountChanceDecoratorConfiguration(8, 0.125F)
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
            configureFeature(Feature.SUGAR_CANE, Configuration.NONE, COUNT_HEIGHT_MAP_DOUBLE_DECORATOR, new CountDecoratorConfiguration(20))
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
            GenerationStep.UNDERGROUND_DECORATION,
            configureFeature(Feature.FOSSIL, Configuration.NONE, CHANCE_PASSTHROUGH_DECORATOR, new ChanceDecoratorConfiguration(64))
        );
        this.addFeature(
            GenerationStep.TOP_LAYER_MODIFICATION, configureFeature(Feature.FREEZE_TOP_LAYER, Configuration.NONE, f_08660455, DecoratorConfiguration.NONE)
        );
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.SHEEP, 12, 4, 4));
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.PIG, 10, 4, 4));
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.CHICKEN, 10, 4, 4));
        this.addSpawnEntry(MobCategory.CREATURE, new Biome.SpawnEntry(EntityType.COW, 8, 4, 4));
        this.addSpawnEntry(MobCategory.WATER_CREATURE, new Biome.SpawnEntry(EntityType.SQUID, 10, 4, 4));
        this.addSpawnEntry(MobCategory.AMBIENT, new Biome.SpawnEntry(EntityType.BAT, 10, 8, 8));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.SPIDER, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ZOMBIE, 95, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ZOMBIE_VILLAGER, 5, 1, 1));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.SKELETON, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.CREEPER, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.SLIME, 100, 4, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.ENDERMAN, 10, 1, 4));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.WITCH, 5, 1, 1));
        this.addSpawnEntry(MobCategory.MONSTER, new Biome.SpawnEntry(EntityType.SLIME, 1, 1, 1));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getGrassColor(BlockPos blockPos) {
        double d = FOLIAGE_NOISE.getValue(blockPos.getX() * 0.0225, blockPos.getZ() * 0.0225);
        return d < -0.1 ? 5011004 : 6975545;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getFoliageColor(BlockPos blockPos) {
        return 6975545;
    }
}

