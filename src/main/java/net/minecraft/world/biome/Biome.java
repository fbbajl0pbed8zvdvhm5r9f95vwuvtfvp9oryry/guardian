package net.minecraft.world.biome;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.world.color.FoliageColors;
import net.minecraft.client.world.color.GrassColors;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_86737639;
import net.minecraft.util.Id2ObjectBiMap;
import net.minecraft.util.WeightedPicker;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.IdRegistry;
import net.minecraft.world.LightType;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.ErodedBadlandsSurfaceBuilder;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.carver.AbstractWorldCarver;
import net.minecraft.world.gen.carver.CaveWorldCarver;
import net.minecraft.world.gen.carver.ConfiguredWorldCarver;
import net.minecraft.world.gen.carver.NetherCaveWorldCarver;
import net.minecraft.world.gen.carver.RavineWorldCarver;
import net.minecraft.world.gen.carver.UnderwaterCaveWorldCarver;
import net.minecraft.world.gen.carver.UnderwaterRavineWorldCarver;
import net.minecraft.world.gen.carver.WorldCarver;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.EmeraldOreDecorator;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.FlowerConfiguration;
import net.minecraft.world.gen.feature.FlowerFeature;
import net.minecraft.world.gen.feature.ProbabilityFeatureConfiguration;
import net.minecraft.world.gen.feature.decorator.ChanceDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.ChanceHeightMapDecorator;
import net.minecraft.world.gen.feature.decorator.ChanceHeightMapDoubleDecorator;
import net.minecraft.world.gen.feature.decorator.ChancePassthroughDecorator;
import net.minecraft.world.gen.feature.decorator.ChanceRangeDecorator;
import net.minecraft.world.gen.feature.decorator.ChanceRangeDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.ChanceTopSolidHeightMapDecorator;
import net.minecraft.world.gen.feature.decorator.ChorusPlantDecorator;
import net.minecraft.world.gen.feature.decorator.CountBiasedRangeDecorator;
import net.minecraft.world.gen.feature.decorator.CountChanceDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.CountChanceHeightMapDecorator;
import net.minecraft.world.gen.feature.decorator.CountChanceHeightMapDoubleDecorator;
import net.minecraft.world.gen.feature.decorator.CountDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.CountDepthAverageDecorator;
import net.minecraft.world.gen.feature.decorator.CountDepthDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.CountExtraHeightMapDecorator;
import net.minecraft.world.gen.feature.decorator.CountHeight64Decorator;
import net.minecraft.world.gen.feature.decorator.CountHeightMap32Decorator;
import net.minecraft.world.gen.feature.decorator.CountHeightMapDecorator;
import net.minecraft.world.gen.feature.decorator.CountHeightMapDoubleDecorator;
import net.minecraft.world.gen.feature.decorator.CountRangeDecorator;
import net.minecraft.world.gen.feature.decorator.CountRangeDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.CountTopSolidDecorator;
import net.minecraft.world.gen.feature.decorator.CountVeryBiasedRangeDecorator;
import net.minecraft.world.gen.feature.decorator.CountWithExtraChanceDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.DarkOakTreeDecorator;
import net.minecraft.world.gen.feature.decorator.DecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.DungeonsDecorator;
import net.minecraft.world.gen.feature.decorator.DungeonsDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.EndGatewayDecorator;
import net.minecraft.world.gen.feature.decorator.EndIslandDecorator;
import net.minecraft.world.gen.feature.decorator.FeatureDecorator;
import net.minecraft.world.gen.feature.decorator.ForestRockDecorator;
import net.minecraft.world.gen.feature.decorator.IcebergDecorator;
import net.minecraft.world.gen.feature.decorator.LakeChanceDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.LavaLakeDecorator;
import net.minecraft.world.gen.feature.decorator.LightGemChanceDecorator;
import net.minecraft.world.gen.feature.decorator.MagmaDecorator;
import net.minecraft.world.gen.feature.decorator.NetherFireDecorator;
import net.minecraft.world.gen.feature.decorator.NoiseCountDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.NoiseDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.NoiseHeightMap32Decorator;
import net.minecraft.world.gen.feature.decorator.NoiseHeightMapDoubleDecorator;
import net.minecraft.world.gen.feature.decorator.NoneDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.NopeDecorator;
import net.minecraft.world.gen.feature.decorator.RandomCountRangeDecorator;
import net.minecraft.world.gen.feature.decorator.RangeDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.SmallEndIslandDecorator;
import net.minecraft.world.gen.feature.decorator.TopSolidHeightMapDecorator;
import net.minecraft.world.gen.feature.decorator.TopSolidHeightMapNoiseBiasedDecorator;
import net.minecraft.world.gen.feature.decorator.TopSolidHeightMapRangeDecorator;
import net.minecraft.world.gen.feature.decorator.WaterLakeDecorator;
import net.minecraft.world.gen.noise.PerlinSimplexNoise;
import net.minecraft.world.gen.structure.BuriedTreasureConfiguration;
import net.minecraft.world.gen.structure.DesertTempleConfiguration;
import net.minecraft.world.gen.structure.IglooConfiguration;
import net.minecraft.world.gen.structure.JungleTempleConfiguration;
import net.minecraft.world.gen.structure.MansionConfiguration;
import net.minecraft.world.gen.structure.MineshaftConfiguration;
import net.minecraft.world.gen.structure.MineshaftStructure;
import net.minecraft.world.gen.structure.OceanMonumentConfiguration;
import net.minecraft.world.gen.structure.OceanRuinConfiguration;
import net.minecraft.world.gen.structure.OceanRuinStructure;
import net.minecraft.world.gen.structure.ShipwreckConfiguration;
import net.minecraft.world.gen.structure.StrongholdConfiguration;
import net.minecraft.world.gen.structure.StructureFeature;
import net.minecraft.world.gen.structure.VillageConfiguration;
import net.minecraft.world.gen.structure.VillagePieces;
import net.minecraft.world.gen.structure.WitchHutConfiguration;
import net.minecraft.world.gen.surface.BadlandsSurfaceBuilder;
import net.minecraft.world.gen.surface.DefaultSurfaceBuilder;
import net.minecraft.world.gen.surface.FrozenOceanSurfaceBuilder;
import net.minecraft.world.gen.surface.GiantTreeTaigaSurfaceBuilder;
import net.minecraft.world.gen.surface.GravellyMountainSurfaceBuilder;
import net.minecraft.world.gen.surface.MountainSurfaceBuilder;
import net.minecraft.world.gen.surface.NopeSurfaceBuilder;
import net.minecraft.world.gen.surface.ShatteredSavannaSurfaceBuilder;
import net.minecraft.world.gen.surface.SurfaceBuilder;
import net.minecraft.world.gen.surface.SurfaceBuilderConfiguration;
import net.minecraft.world.gen.surface.SwampSurfaceBuilder;
import net.minecraft.world.gen.surface.WoodedBadlandsSurfaceBuilder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class Biome {
    public static final Logger LOGGER = LogManager.getLogger();
    public static final AbstractWorldCarver<ProbabilityFeatureConfiguration> CAVE = new CaveWorldCarver();
    public static final AbstractWorldCarver<ProbabilityFeatureConfiguration> NETHER_CAVE = new NetherCaveWorldCarver();
    public static final AbstractWorldCarver<ProbabilityFeatureConfiguration> RAVINE = new RavineWorldCarver();
    public static final AbstractWorldCarver<ProbabilityFeatureConfiguration> UNDERWATER_RAVINE = new UnderwaterRavineWorldCarver();
    public static final AbstractWorldCarver<ProbabilityFeatureConfiguration> UNDERWATER_CAVE = new UnderwaterCaveWorldCarver();
    public static final FeatureDecorator<CountDecoratorConfiguration> COUNT_HEIGHT_MAP_DECORATOR = new CountHeightMapDecorator();
    public static final FeatureDecorator<CountDecoratorConfiguration> COUNT_TOP_SOLID_DECORATOR = new CountTopSolidDecorator();
    public static final FeatureDecorator<CountDecoratorConfiguration> COUNT_HEIGHT_MAP_32_DECORATOR = new CountHeightMap32Decorator();
    public static final FeatureDecorator<CountDecoratorConfiguration> COUNT_HEIGHT_MAP_DOUBLE_DECORATOR = new CountHeightMapDoubleDecorator();
    public static final FeatureDecorator<CountDecoratorConfiguration> COUNT_HEIGHT_64_DECORATOR = new CountHeight64Decorator();
    public static final FeatureDecorator<NoiseDecoratorConfiguration> NOISE_HEIGHT_MAP_32_DECORATOR = new NoiseHeightMap32Decorator();
    public static final FeatureDecorator<NoiseDecoratorConfiguration> NOISE_HEIGHT_MAP_DOUBLE_DECORATOR = new NoiseHeightMapDoubleDecorator();
    public static final FeatureDecorator<NoneDecoratorConfiguration> NOPE_DECORATOR = new NopeDecorator();
    public static final FeatureDecorator<NoneDecoratorConfiguration> f_08660455 = new C_86737639();
    public static final FeatureDecorator<ChanceDecoratorConfiguration> CHANCE_HEIGHT_MAP_DECORATOR = new ChanceHeightMapDecorator();
    public static final FeatureDecorator<ChanceDecoratorConfiguration> CHANCE_HEIGHT_MAP_DOUBLE_DECORATOR = new ChanceHeightMapDoubleDecorator();
    public static final FeatureDecorator<ChanceDecoratorConfiguration> CHANCE_PASSTHROUGH_DECORATOR = new ChancePassthroughDecorator();
    public static final FeatureDecorator<ChanceDecoratorConfiguration> CHANCE_TOP_SOLID_HEIGHT_MAP_DECORATOR = new ChanceTopSolidHeightMapDecorator();
    public static final FeatureDecorator<CountWithExtraChanceDecoratorConfiguration> COUNT_EXTRA_HEIGHT_MAP_DECORATOR = new CountExtraHeightMapDecorator();
    public static final FeatureDecorator<CountRangeDecoratorConfiguration> COUNT_RANGE_DECORATOR = new CountRangeDecorator();
    public static final FeatureDecorator<CountRangeDecoratorConfiguration> COUNT_BIASED_RANGE_DECORATOR = new CountBiasedRangeDecorator();
    public static final FeatureDecorator<CountRangeDecoratorConfiguration> COUNT_VERY_BIASED_RANGE_DECORATOR = new CountVeryBiasedRangeDecorator();
    public static final FeatureDecorator<CountRangeDecoratorConfiguration> RANDOM_COUNT_RANGE_DECORATOR = new RandomCountRangeDecorator();
    public static final FeatureDecorator<ChanceRangeDecoratorConfiguration> CHANCE_RANGE_DECORATOR = new ChanceRangeDecorator();
    public static final FeatureDecorator<CountChanceDecoratorConfiguration> COUNT_CHANCE_HEIGHT_MAP_DECORATOR = new CountChanceHeightMapDecorator();
    public static final FeatureDecorator<CountChanceDecoratorConfiguration> COUNT_CHANCE_HEIGHT_MAP_DOUBLE_DECORATOR = new CountChanceHeightMapDoubleDecorator();
    public static final FeatureDecorator<CountDepthDecoratorConfiguration> COUNT_DEPTH_AVERAGE_DECORATOR = new CountDepthAverageDecorator();
    public static final FeatureDecorator<NoneDecoratorConfiguration> TOP_SOLID_HEIGHT_MAP_DECORATOR = new TopSolidHeightMapDecorator();
    public static final FeatureDecorator<RangeDecoratorConfiguration> TOP_SOLID_HEIGHT_MAP_RANGE_DECORATOR = new TopSolidHeightMapRangeDecorator();
    public static final FeatureDecorator<NoiseCountDecoratorConfiguration> TOP_SOLID_HEIGHT_MAP_NOISE_BIASED_DECORATOR = new TopSolidHeightMapNoiseBiasedDecorator();
    public static final FeatureDecorator<CountDecoratorConfiguration> FOREST_ROCK_DECORATOR = new ForestRockDecorator();
    public static final FeatureDecorator<CountDecoratorConfiguration> NETHER_FIRE_DECORATOR = new NetherFireDecorator();
    public static final FeatureDecorator<CountDecoratorConfiguration> MAGMA_DECORATOR = new MagmaDecorator();
    public static final FeatureDecorator<NoneDecoratorConfiguration> EMERALD_ORE_DECORATOR = new EmeraldOreDecorator();
    public static final FeatureDecorator<LakeChanceDecoratorConfiguration> LAVA_LAKE_DECORATOR = new LavaLakeDecorator();
    public static final FeatureDecorator<LakeChanceDecoratorConfiguration> WATER_LAKE_DECORATOR = new WaterLakeDecorator();
    public static final FeatureDecorator<DungeonsDecoratorConfiguration> DUNGEONS_DECORATOR = new DungeonsDecorator();
    public static final FeatureDecorator<NoneDecoratorConfiguration> DARK_OAK_TREE_DECORATOR = new DarkOakTreeDecorator();
    public static final FeatureDecorator<ChanceDecoratorConfiguration> ICEBERG_DECORATOR = new IcebergDecorator();
    public static final FeatureDecorator<CountDecoratorConfiguration> LIGHT_GEM_CHANCE_DECORATOR = new LightGemChanceDecorator();
    public static final FeatureDecorator<NoneDecoratorConfiguration> END_ISLAND_DECORATOR = new EndIslandDecorator();
    public static final FeatureDecorator<NoneDecoratorConfiguration> SMALL_END_ISLAND_DECORATOR = new SmallEndIslandDecorator();
    public static final FeatureDecorator<NoneDecoratorConfiguration> CHORUS_PLANT_DECORATOR = new ChorusPlantDecorator();
    public static final FeatureDecorator<NoneDecoratorConfiguration> END_GATEWAY_DECORATOR = new EndGatewayDecorator();
    protected static final BlockState DIRT = Blocks.DIRT.defaultState();
    protected static final BlockState GRASS_BLOCK = Blocks.GRASS_BLOCK.defaultState();
    protected static final BlockState PODZOL = Blocks.PODZOL.defaultState();
    protected static final BlockState GRAVEL = Blocks.GRAVEL.defaultState();
    protected static final BlockState STONE = Blocks.STONE.defaultState();
    protected static final BlockState COARSE_DIRT = Blocks.COARSE_DIRT.defaultState();
    protected static final BlockState SAND = Blocks.SAND.defaultState();
    protected static final BlockState RED_SAND = Blocks.RED_SAND.defaultState();
    protected static final BlockState WHITE_TERRACOTTA = Blocks.WHITE_TERRACOTTA.defaultState();
    protected static final BlockState MYCELIUM = Blocks.MYCELIUM.defaultState();
    public static final SurfaceBuilderConfiguration DIRT_SURFACE_BUILDER_CONFIG = new SurfaceBuilderConfiguration(DIRT, DIRT, GRAVEL);
    public static final SurfaceBuilderConfiguration GRASS_SURFACE_BUILDER_CONFIG = new SurfaceBuilderConfiguration(GRASS_BLOCK, DIRT, GRAVEL);
    public static final SurfaceBuilderConfiguration STONE_SURFACE_BUILDER_CONFIG = new SurfaceBuilderConfiguration(STONE, STONE, GRAVEL);
    public static final SurfaceBuilderConfiguration GRAVEL_SURFACE_BUILDER_CONFIG = new SurfaceBuilderConfiguration(GRAVEL, GRAVEL, GRAVEL);
    public static final SurfaceBuilderConfiguration COARSE_DIRT_SURFACE_BUILDER_CONFIG = new SurfaceBuilderConfiguration(COARSE_DIRT, DIRT, GRAVEL);
    public static final SurfaceBuilderConfiguration PODZOL_SURFACE_BUILDER_CONFIG = new SurfaceBuilderConfiguration(PODZOL, DIRT, GRAVEL);
    public static final SurfaceBuilderConfiguration SAND_SURFACE_BUILDER_CONFIG = new SurfaceBuilderConfiguration(SAND, SAND, SAND);
    public static final SurfaceBuilderConfiguration OCEAN_SURFACE_BUILDER_CONFIG = new SurfaceBuilderConfiguration(GRASS_BLOCK, DIRT, SAND);
    public static final SurfaceBuilderConfiguration DESERT_SURFACE_BUILDER_CONFIG = new SurfaceBuilderConfiguration(SAND, SAND, GRAVEL);
    public static final SurfaceBuilderConfiguration BADLANDS_SURFACE_BUILDER_CONFIG = new SurfaceBuilderConfiguration(RED_SAND, WHITE_TERRACOTTA, GRAVEL);
    public static final SurfaceBuilderConfiguration MYCELIUM_SURFACE_BUILDER_CONFIG = new SurfaceBuilderConfiguration(MYCELIUM, DIRT, GRAVEL);
    public static final SurfaceBuilder<SurfaceBuilderConfiguration> DEFAULT_SURFACE_BUILDER = new DefaultSurfaceBuilder();
    public static final SurfaceBuilder<SurfaceBuilderConfiguration> MOUNTAIN_SURFACE_BUILDER = new MountainSurfaceBuilder();
    public static final SurfaceBuilder<SurfaceBuilderConfiguration> SHATTERED_SAVANNA_SURFACE_BUILDER = new ShatteredSavannaSurfaceBuilder();
    public static final SurfaceBuilder<SurfaceBuilderConfiguration> GRAVELLY_MOUNTAIN_SURFACE_BUILDER = new GravellyMountainSurfaceBuilder();
    public static final SurfaceBuilder<SurfaceBuilderConfiguration> GIANT_TREE_TAIGA_SURFACE_BUILDER = new GiantTreeTaigaSurfaceBuilder();
    public static final SurfaceBuilder<SurfaceBuilderConfiguration> SWAMP_SURFACE_BUILDER = new SwampSurfaceBuilder();
    public static final SurfaceBuilder<SurfaceBuilderConfiguration> BADLANDS_SURFACE_BUILDER = new BadlandsSurfaceBuilder();
    public static final SurfaceBuilder<SurfaceBuilderConfiguration> WOODED_BADLANDS_SURFACE_BUILDER = new WoodedBadlandsSurfaceBuilder();
    public static final SurfaceBuilder<SurfaceBuilderConfiguration> ERODED_BADLANDS_SURFACE_BUILDER = new ErodedBadlandsSurfaceBuilder();
    public static final SurfaceBuilder<SurfaceBuilderConfiguration> FROZEN_OCEAN_SURFACE_BUILDER = new FrozenOceanSurfaceBuilder();
    public static final SurfaceBuilder<SurfaceBuilderConfiguration> NOPE_SURFACE_BUILDER = new NopeSurfaceBuilder();
    public static final Set<Biome> EXPLORABLE = Sets.newHashSet();
    public static final Id2ObjectBiMap<Biome> MUTATED_BIOMES = new Id2ObjectBiMap<>();
    protected static final PerlinSimplexNoise TEMPERATURE_NOISE = new PerlinSimplexNoise(new Random(1234L), 1);
    public static final PerlinSimplexNoise FOLIAGE_NOISE = new PerlinSimplexNoise(new Random(2345L), 1);
    public static final IdRegistry<Identifier, Biome> REGISTRY = new IdRegistry<>();
    protected String name;
    protected float depth;
    protected float scale;
    protected float temperature;
    protected float downfall;
    protected int waterColor;
    protected int waterFogColor;
    @Nullable
    protected String parent;
    protected SurfaceBuilder<?> surfaceBuilder = DEFAULT_SURFACE_BUILDER;
    protected SurfaceBuilderConfiguration surfaceBuilderConfig = DIRT_SURFACE_BUILDER_CONFIG;
    protected Biome.BiomeCategory biomeCategory;
    protected Biome.Precipitation precipitation = Biome.Precipitation.RAIN;
    protected boolean snowy;
    protected final Map<GenerationStep.Carving, List<ConfiguredWorldCarver<?>>> carvers = Maps.newHashMap();
    protected final Map<GenerationStep.Decoration, List<ConfiguredFeature<?, ?>>> features = Maps.newHashMap();
    protected final List<FlowerConfiguration<?>> flowers = Lists.newArrayList();
    protected final Map<StructureFeature<?>, Configuration> structureConfigs = Maps.newHashMap();
    private final Map<MobCategory, List<Biome.SpawnEntry>> spawnEntries = Maps.newHashMap();

    public static int getId(Biome biome) {
        return REGISTRY.getId(biome);
    }

    @Nullable
    public static Biome get(int i) {
        return REGISTRY.get(i);
    }

    @Nullable
    public static Biome getMutatedVariant(Biome biome) {
        return MUTATED_BIOMES.get(getId(biome));
    }

    public static <C extends Configuration> ConfiguredWorldCarver<C> configureCarver(WorldCarver<C> worldCarver, C configuration) {
        return new ConfiguredWorldCarver<>(worldCarver, configuration);
    }

    public static <F extends Configuration, D extends DecoratorConfiguration> ConfiguredFeature<F, D> configureFeature(
        Feature<F> feature, F configuration, FeatureDecorator<D> featureDecorator, D decoratorConfiguration
    ) {
        return new ConfiguredFeature<>(feature, configuration, featureDecorator, decoratorConfiguration);
    }

    public static <F extends Configuration, D extends DecoratorConfiguration> FlowerConfiguration<D> configureFlowerFeature(
        FlowerFeature flowerFeature, FeatureDecorator<D> featureDecorator, D decoratorConfiguration
    ) {
        return new FlowerConfiguration<>(flowerFeature, featureDecorator, decoratorConfiguration);
    }

    protected Biome() {
        for (GenerationStep.Decoration decoration : GenerationStep.Decoration.values()) {
            this.features.put(decoration, Lists.newArrayList());
        }

        for (MobCategory mobCategory : MobCategory.values()) {
            this.spawnEntries.put(mobCategory, Lists.newArrayList());
        }
    }

    protected void addDefaultFeatures() {
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_STRUCTURES,
            configureFeature(
                Feature.MINESHAFT, new MineshaftConfiguration(0.004F, MineshaftStructure.Variant.NORMAL), NOPE_DECORATOR, DecoratorConfiguration.NONE
            )
        );
        this.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            configureFeature(Feature.VILLAGE, new VillageConfiguration(0, VillagePieces.Variant.OAK), NOPE_DECORATOR, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_STRUCTURES,
            configureFeature(Feature.STRONGHOLD, new StrongholdConfiguration(), NOPE_DECORATOR, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            configureFeature(Feature.WITCH_HUT, new WitchHutConfiguration(), NOPE_DECORATOR, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            configureFeature(Feature.DESERT_TEMPLE, new DesertTempleConfiguration(), NOPE_DECORATOR, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            configureFeature(Feature.JUNGLE_TEMPLE, new JungleTempleConfiguration(), NOPE_DECORATOR, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            configureFeature(Feature.IGLOO, new IglooConfiguration(), NOPE_DECORATOR, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            configureFeature(Feature.SHIPWRECK, new ShipwreckConfiguration(false), NOPE_DECORATOR, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            configureFeature(Feature.OCEAN_MONUMENT, new OceanMonumentConfiguration(), NOPE_DECORATOR, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            configureFeature(Feature.MANSION, new MansionConfiguration(), NOPE_DECORATOR, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            configureFeature(
                Feature.OCEAN_RUIN, new OceanRuinConfiguration(OceanRuinStructure.Type.COLD, 0.3F, 0.9F), NOPE_DECORATOR, DecoratorConfiguration.NONE
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_STRUCTURES,
            configureFeature(Feature.BURIED_TREASURE, new BuriedTreasureConfiguration(0.01F), NOPE_DECORATOR, DecoratorConfiguration.NONE)
        );
    }

    public boolean isMutated() {
        return this.parent != null;
    }

    @Environment(EnvType.CLIENT)
    public int getSkyColor(float f) {
        f /= 3.0F;
        f = MathHelper.clamp(f, -1.0F, 1.0F);
        return MathHelper.toRgb(0.62222224F - f * 0.05F, 0.5F + f * 0.1F, 1.0F);
    }

    protected void addSpawnEntry(MobCategory mobCategory, Biome.SpawnEntry spawnEntry) {
        this.spawnEntries.get(mobCategory).add(spawnEntry);
    }

    public List<Biome.SpawnEntry> getSpawnEntries(MobCategory mobCategory) {
        return this.spawnEntries.get(mobCategory);
    }

    public Biome.Precipitation getPrecipitation() {
        return this.precipitation;
    }

    public boolean isHumid() {
        return this.getDownfall() > 0.85F;
    }

    public float getAnimalSpawnChance() {
        return 0.1F;
    }

    public float getTemperature(BlockPos blockPos) {
        if (blockPos.getY() > 64) {
            float f = (float)(TEMPERATURE_NOISE.getValue(blockPos.getX() / 8.0F, blockPos.getZ() / 8.0F) * 4.0);
            return this.getTemperature() - (f + blockPos.getY() - 64.0F) * 0.05F / 30.0F;
        } else {
            return this.getTemperature();
        }
    }

    public boolean isFreezing(WorldView worldView, BlockPos blockPos) {
        return this.isFreezing(worldView, blockPos, true);
    }

    public boolean isFreezing(WorldView worldView, BlockPos blockPos, boolean bl) {
        if (this.getTemperature(blockPos) >= 0.15F) {
            return false;
        }

        if (blockPos.getY() >= 0 && blockPos.getY() < 256 && worldView.getLight(LightType.BLOCK, blockPos) < 10) {
            BlockState blockState = worldView.getBlockState(blockPos);
            FluidState fluidState = blockState.getFluidState();
            if (fluidState.getFluid() == Fluids.EMPTY && fluidState.isFalling()) {
                if (!bl) {
                    return true;
                }

                boolean bl2 = worldView.isWater(blockPos.west())
                    && worldView.isWater(blockPos.east())
                    && worldView.isWater(blockPos.north())
                    && worldView.isWater(blockPos.south());
                if (!bl2) {
                    return true;
                }
            }
        }

        return false;
    }

    public boolean isSnowing(WorldView worldView, BlockPos blockPos) {
        if (this.getTemperature(blockPos) >= 0.15F) {
            return false;
        }

        if (blockPos.getY() >= 0 && blockPos.getY() < 256 && worldView.getLight(LightType.BLOCK, blockPos) < 10) {
            BlockState blockState = worldView.getBlockState(blockPos);
            if (blockState.isAir() && Blocks.SNOW_LAYER.defaultState().canSurvive(worldView, blockPos)) {
                return true;
            }
        }

        return false;
    }

    public void addFeature(GenerationStep.Decoration decoration, ConfiguredFeature<?, ?> configuredFeature) {
        if (configuredFeature instanceof FlowerConfiguration) {
            this.flowers.add((FlowerConfiguration<?>)configuredFeature);
        }

        this.features.get(decoration).add(configuredFeature);
    }

    public <C extends Configuration> void addCarver(GenerationStep.Carving carving, ConfiguredWorldCarver<C> configuredWorldCarver) {
        this.carvers.computeIfAbsent(carving, carvingx -> Lists.newArrayList()).add(configuredWorldCarver);
    }

    public List<ConfiguredWorldCarver<?>> getCarvers(GenerationStep.Carving carving) {
        return this.carvers.computeIfAbsent(carving, carvingx -> Lists.newArrayList());
    }

    public <C extends Configuration> void addStructure(StructureFeature<C> structureFeature, C configuration) {
        this.structureConfigs.put(structureFeature, configuration);
    }

    public <C extends Configuration> boolean hasStructure(StructureFeature<C> structureFeature) {
        return this.structureConfigs.containsKey(structureFeature);
    }

    @Nullable
    public <C extends Configuration> Configuration getStructureConfig(StructureFeature<C> structureFeature) {
        return this.structureConfigs.get(structureFeature);
    }

    public boolean isCold() {
        return this.snowy;
    }

    public List<FlowerConfiguration<?>> getFlowers() {
        return this.flowers;
    }

    public List<ConfiguredFeature<?, ?>> getFeatures(GenerationStep.Decoration decoration) {
        return this.features.get(decoration);
    }

    public void placeFeatures(
        GenerationStep.Decoration decoration,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        WorldAccess worldAccess,
        long l,
        WorldGenRandom worldGenRandom,
        BlockPos blockPos
    ) {
        int i = 0;

        for (ConfiguredFeature<?, ?> configuredFeature : this.features.get(decoration)) {
            worldGenRandom.setFeatureSeed(l, i, decoration.ordinal());
            configuredFeature.place(worldAccess, chunkGenerator, worldGenRandom, blockPos, Configuration.NONE);
            i++;
        }
    }

    public void buildSurfaces(Random random, ChunkAccess chunkAccess, int i, int j, int k, double d, int l, long m) {
        this.m_03720884(this.surfaceBuilder, random, chunkAccess, i, j, k, d, l, m, this.surfaceBuilderConfig);
    }

    @Environment(EnvType.CLIENT)
    public int getGrassColor(BlockPos blockPos) {
        double d = MathHelper.clamp(this.getTemperature(blockPos), 0.0F, 1.0F);
        double e = MathHelper.clamp(this.getDownfall(), 0.0F, 1.0F);
        return GrassColors.getColor(d, e);
    }

    @Environment(EnvType.CLIENT)
    public int getFoliageColor(BlockPos blockPos) {
        double d = MathHelper.clamp(this.getTemperature(blockPos), 0.0F, 1.0F);
        double e = MathHelper.clamp(this.getDownfall(), 0.0F, 1.0F);
        return FoliageColors.get(d, e);
    }

    private <C extends SurfaceBuilderConfiguration> void m_03720884(
        SurfaceBuilder<C> surfaceBuilder,
        Random random,
        ChunkAccess chunkAccess,
        int i,
        int j,
        int k,
        double d,
        int l,
        long m,
        SurfaceBuilderConfiguration surfaceBuilderConfiguration
    ) {
        surfaceBuilder.build(random, chunkAccess, this, i, j, k, d, l, m, (C)surfaceBuilderConfiguration);
    }

    public Biome.TemperatureCategory getTemperatureCategory() {
        if (this.biomeCategory == Biome.BiomeCategory.OCEAN) {
            return Biome.TemperatureCategory.OCEAN;
        } else if (this.getTemperature() < 0.2) {
            return Biome.TemperatureCategory.COLD;
        } else {
            return this.getTemperature() < 1.0 ? Biome.TemperatureCategory.MEDIUM : Biome.TemperatureCategory.WARM;
        }
    }

    @Nullable
    public static Biome byId(int i) {
        return get(i);
    }

    public static Biome byId(int i, Biome biome) {
        Biome biome2 = byId(i);
        return biome2 == null ? biome : biome2;
    }

    public boolean isValidSpawnBiome() {
        return false;
    }

    public final float getDepth() {
        return this.depth;
    }

    public final float getDownfall() {
        return this.downfall;
    }

    public final float getScale() {
        return this.scale;
    }

    @Environment(EnvType.CLIENT)
    public final String getName() {
        return this.name;
    }

    public final float getTemperature() {
        return this.temperature;
    }

    public final Biome.BiomeCategory getBiomeCategory() {
        return this.biomeCategory;
    }

    @Environment(EnvType.CLIENT)
    public final int getWaterColor() {
        return this.waterColor;
    }

    @Environment(EnvType.CLIENT)
    public final int getWaterFogColor() {
        return this.waterFogColor;
    }

    public final SurfaceBuilderConfiguration getSurfaceBuilderConfig() {
        return this.surfaceBuilderConfig;
    }

    public static void init() {
        register(0, "ocean", new OceanBiome());
        register(1, "plains", new PlainsBiome());
        register(2, "desert", new DesertBiome());
        register(3, "extreme_hills", new ExtremeHillsBiome());
        register(4, "forest", new ForestBiome());
        register(5, "taiga", new TaigaBiome());
        register(6, "swampland", new SwampBiome());
        register(7, "river", new RiverBiome());
        register(8, "hell", new HellBiome());
        register(9, "sky", new TheEndBiome());
        register(10, "frozen_ocean", new FrozenOceanBiome());
        register(11, "frozen_river", new FrozenRiverBiome());
        register(12, "ice_flats", new IceBiome());
        register(13, "ice_mountains", new SnowyMountainsBiome());
        register(14, "mushroom_island", new MushroomBiome());
        register(15, "mushroom_island_shore", new MushroomFieldShoreBiome());
        register(16, "beaches", new BeachBiome());
        register(17, "desert_hills", new DesertHillsBiome());
        register(18, "forest_hills", new WoodedHillsBiome());
        register(19, "taiga_hills", new TaigaHillsBiome());
        register(20, "smaller_extreme_hills", new MountainEdgeBiome());
        register(21, "jungle", new JungleBiome());
        register(22, "jungle_hills", new JungleHillsBiome());
        register(23, "jungle_edge", new JungleEdgeBiome());
        register(24, "deep_ocean", new DeepOceanBiome());
        register(25, "stone_beach", new StoneBeachBiome());
        register(26, "cold_beach", new SnowyBeachBiome());
        register(27, "birch_forest", new BirchForestBiome());
        register(28, "birch_forest_hills", new BirchForestHillsBiome());
        register(29, "roofed_forest", new DarkForestBiome());
        register(30, "taiga_cold", new SnowyTaigaBiome());
        register(31, "taiga_cold_hills", new SnowyTaigaHillsBiome());
        register(32, "redwood_taiga", new GiantTreeTaigaBiome());
        register(33, "redwood_taiga_hills", new GiantTreeTaigaHillsBiome());
        register(34, "extreme_hills_with_trees", new WoodedMountainsBiome());
        register(35, "savanna", new SavannaBiome());
        register(36, "savanna_rock", new SavannaPlateauBiome());
        register(37, "mesa", new MesaBiome());
        register(38, "mesa_rock", new WoodedBadlandsPlateauBiome());
        register(39, "mesa_clear_rock", new BadlandsPlateauBiome());
        register(40, "sky_island_low", new SmallEndIslandsBiome());
        register(41, "sky_island_medium", new EndMidlandsBiome());
        register(42, "sky_island_high", new EndHighlandsBiome());
        register(43, "sky_island_barren", new EndBarrensBiome());
        register(44, "warm_ocean", new WarmOceanBiome());
        register(45, "lukewarm_ocean", new LukewarmOceanBiome());
        register(46, "cold_ocean", new ColdOceanBiome());
        register(47, "warm_deep_ocean", new DeepWarmOceanBiome());
        register(48, "lukewarm_deep_ocean", new DeepLukewarmOceanBiome());
        register(49, "cold_deep_ocean", new DeepColdOceanBiome());
        register(50, "frozen_deep_ocean", new DeepFrozenOceanBiome());
        register(127, "void", new VoidBiome());
        register(129, "mutated_plains", new SunflowerPlainsBiome());
        register(130, "mutated_desert", new DesertLakesBiome());
        register(131, "mutated_extreme_hills", new GravellyMountainsBiome());
        register(132, "mutated_forest", new FlowerForestBiome());
        register(133, "mutated_taiga", new TaigaMountainsBiome());
        register(134, "mutated_swampland", new SwampHillsBiome());
        register(140, "mutated_ice_flats", new IceSpikesBiome());
        register(149, "mutated_jungle", new ModifiedJungleBiome());
        register(151, "mutated_jungle_edge", new ModifiedJungleEdgeBiome());
        register(155, "mutated_birch_forest", new TallBirchForestBiome());
        register(156, "mutated_birch_forest_hills", new TallBirchHillsBiome());
        register(157, "mutated_roofed_forest", new DarkForestHillsBiome());
        register(158, "mutated_taiga_cold", new SnowyTaigaMountainsBiome());
        register(160, "mutated_redwood_taiga", new GiantSpriuceTaigaBiome());
        register(161, "mutated_redwood_taiga_hills", new GiantSpruceTaigaHillsBiome());
        register(162, "mutated_extreme_hills_with_trees", new ModifiedGravellyMountainsBiome());
        register(163, "mutated_savanna", new ShatteredSavannaBiome());
        register(164, "mutated_savanna_rock", new ShatteredSavannaPlateauBiome());
        register(165, "mutated_mesa", new ErodedBadlandsBiome());
        register(166, "mutated_mesa_rock", new ModifiedWoodedBadlandsPlateauBiome());
        register(167, "mutated_mesa_clear_rock", new ModifiedBadlandsPlateauBiome());
        Collections.addAll(
            EXPLORABLE,
            Biomes.OCEAN,
            Biomes.PLAINS,
            Biomes.DESERT,
            Biomes.EXTREME_HILLS,
            Biomes.FOREST,
            Biomes.TAIGA,
            Biomes.SWAMPLAND,
            Biomes.RIVER,
            Biomes.FROZEN_RIVER,
            Biomes.ICE_FLATS,
            Biomes.ICE_MOUNTAINS,
            Biomes.MUSHROOM_ISLAND,
            Biomes.MUSHROOM_ISLAND_SHORE,
            Biomes.BEACHES,
            Biomes.DESERT_HILLS,
            Biomes.FOREST_HILLS,
            Biomes.TAIGA_HILLS,
            Biomes.JUNGLE,
            Biomes.JUNGLE_HILLS,
            Biomes.JUNGLE_EDGE,
            Biomes.DEEP_OCEAN,
            Biomes.STONE_BEACH,
            Biomes.COLD_BEACH,
            Biomes.BIRCH_FOREST,
            Biomes.BIRCH_FOREST_HILLS,
            Biomes.ROOFED_FOREST,
            Biomes.TAIGA_COLD,
            Biomes.TAIGA_COLD_HILLS,
            Biomes.REDWOOD_TAIGA,
            Biomes.REDWOOD_TAIGA_HILLS,
            Biomes.EXTREME_HILLS_WITH_TREES,
            Biomes.SAVANNA,
            Biomes.SAVANNA_ROCK,
            Biomes.MESA,
            Biomes.MESA_ROCK,
            Biomes.MESA_CLEAR_ROCK
        );
    }

    private static void register(int i, String string, Biome biome) {
        REGISTRY.register(i, new Identifier(string), biome);
        if (biome.isMutated()) {
            MUTATED_BIOMES.put(biome, getId(REGISTRY.get(new Identifier(biome.parent))));
        }
    }

    public enum BiomeCategory {
        NONE,
        TAIGA,
        MOUNTAINS,
        JUNGLE,
        BADLANDS,
        PLAINS,
        SAVANNA,
        ICY,
        END,
        BEACH,
        FOREST,
        OCEAN,
        DESERT,
        RIVER,
        SWAMP,
        MUSHROOM;
    }

    public enum Precipitation {
        NONE,
        RAIN,
        SNOW;
    }

    public static class SpawnEntry extends WeightedPicker.Entry {
        public EntityType<? extends MobEntity> type;
        public int minGroupSize;
        public int maxGroupSize;

        public SpawnEntry(EntityType<? extends MobEntity> entityType, int i, int j, int k) {
            super(i);
            this.type = entityType;
            this.minGroupSize = j;
            this.maxGroupSize = k;
        }

        @Override
        public String toString() {
            return EntityType.getKey(this.type) + "*(" + this.minGroupSize + "-" + this.maxGroupSize + "):" + this.weight;
        }
    }

    public enum TemperatureCategory {
        OCEAN,
        COLD,
        MEDIUM,
        WARM;
    }
}

