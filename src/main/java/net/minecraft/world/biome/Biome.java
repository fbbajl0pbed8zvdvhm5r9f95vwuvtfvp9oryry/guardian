package net.minecraft.world.biome;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.world.color.FoliageColors;
import net.minecraft.client.world.color.GrassColors;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_3146632;
import net.minecraft.unmapped.C_3152949;
import net.minecraft.unmapped.C_8814697;
import net.minecraft.unmapped.C_9291716;
import net.minecraft.util.Id2ObjectBiMap;
import net.minecraft.util.Utils;
import net.minecraft.util.WeightedPicker;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.LightType;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.carver.AbstractWorldCarver;
import net.minecraft.world.gen.carver.ConfiguredWorldCarver;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.FlowerFeature;
import net.minecraft.world.gen.feature.decorator.DecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.FeatureDecorator;
import net.minecraft.world.gen.noise.PerlinSimplexNoise;
import net.minecraft.world.gen.structure.BuriedTreasureConfiguration;
import net.minecraft.world.gen.structure.MineshaftConfiguration;
import net.minecraft.world.gen.structure.MineshaftStructure;
import net.minecraft.world.gen.structure.OceanRuinConfiguration;
import net.minecraft.world.gen.structure.OceanRuinStructure;
import net.minecraft.world.gen.structure.ShipwreckConfiguration;
import net.minecraft.world.gen.structure.StructureFeature;
import net.minecraft.world.gen.structure.VillageConfiguration;
import net.minecraft.world.gen.structure.VillagePieces;
import net.minecraft.world.gen.surface.ConfiguredSurfaceBuilder;
import net.minecraft.world.gen.surface.SurfaceBuilder;
import net.minecraft.world.gen.surface.SurfaceBuilderConfiguration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class Biome {
    public static final Logger LOGGER = LogManager.getLogger();
    public static final Set<Biome> f_4323757 = Sets.newHashSet();
    public static final Id2ObjectBiMap<Biome> MUTATED_BIOMES = new Id2ObjectBiMap<>();
    protected static final PerlinSimplexNoise TEMPERATURE_NOISE = new PerlinSimplexNoise(new Random(1234L), 1);
    public static final PerlinSimplexNoise FOLIAGE_NOISE = new PerlinSimplexNoise(new Random(2345L), 1);
    @Nullable
    protected String key;
    protected final float depth;
    protected final float scale;
    protected final float temperature;
    protected final float downfall;
    protected final int waterColor;
    protected final int waterFogColor;
    @Nullable
    protected final String parent;
    protected final ConfiguredSurfaceBuilder<?> surfaceBuilder;
    protected final Biome.BiomeCategory biomeCategory;
    protected final Biome.Precipitation precipitation;
    protected final Map<GenerationStep.Carving, List<ConfiguredWorldCarver<?>>> carvers = Maps.newHashMap();
    protected final Map<GenerationStep.Decoration, List<C_3152949<?>>> features = Maps.newHashMap();
    protected final List<C_3152949<?>> flowers = Lists.newArrayList();
    protected final Map<StructureFeature<?>, Configuration> structureConfigs = Maps.newHashMap();
    private final Map<MobCategory, List<Biome.SpawnEntry>> spawnEntries = Maps.newHashMap();

    @Nullable
    public static Biome getMutatedVariant(Biome biome) {
        return MUTATED_BIOMES.get(Registry.BIOME.getId(biome));
    }

    public static <C extends C_9291716> ConfiguredWorldCarver<C> configureCarver(AbstractWorldCarver<C> abstractWorldCarver, C c_9291716) {
        return new ConfiguredWorldCarver<>(abstractWorldCarver, c_9291716);
    }

    public static <F extends Configuration, D extends DecoratorConfiguration> C_3152949<?> configureFeature(
        Feature<F> feature, F configuration, FeatureDecorator<D> featureDecorator, D decoratorConfiguration
    ) {
        Feature<ConfiguredFeature> feature2 = feature instanceof FlowerFeature ? Feature.STRUCTURES : Feature.f_7116811;
        return new C_3152949<>(feature2, new ConfiguredFeature(feature, configuration, featureDecorator, decoratorConfiguration));
    }

    protected Biome(Biome.Builder builder) {
        if (builder.surfaceBuilder != null
            && builder.precipitation != null
            && builder.biomeCategory != null
            && builder.depth != null
            && builder.scale != null
            && builder.temperature != null
            && builder.downfall != null
            && builder.waterColor != null
            && builder.waterFogColor != null) {
            this.surfaceBuilder = builder.surfaceBuilder;
            this.precipitation = builder.precipitation;
            this.biomeCategory = builder.biomeCategory;
            this.depth = builder.depth;
            this.scale = builder.scale;
            this.temperature = builder.temperature;
            this.downfall = builder.downfall;
            this.waterColor = builder.waterColor;
            this.waterFogColor = builder.waterFogColor;
            this.parent = builder.parent;

            for (GenerationStep.Decoration decoration : GenerationStep.Decoration.values()) {
                this.features.put(decoration, Lists.newArrayList());
            }

            for (MobCategory mobCategory : MobCategory.values()) {
                this.spawnEntries.put(mobCategory, Lists.newArrayList());
            }
        } else {
            throw new IllegalStateException("You are missing parameters to build a proper biome for " + this.getClass().getSimpleName() + "\n" + builder);
        }
    }

    protected void addDefaultFeatures() {
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_STRUCTURES,
            configureFeature(
                Feature.MINESHAFT,
                new MineshaftConfiguration(0.004F, MineshaftStructure.Variant.NORMAL),
                FeatureDecorator.f_7270920,
                DecoratorConfiguration.NONE
            )
        );
        this.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            configureFeature(Feature.VILLAGE, new VillageConfiguration(0, VillagePieces.Variant.OAK), FeatureDecorator.f_7270920, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            configureFeature(Feature.f_1389645, new C_8814697(0.004), FeatureDecorator.f_7270920, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_STRUCTURES,
            configureFeature(Feature.STRONGHOLD, Configuration.NONE, FeatureDecorator.f_7270920, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            configureFeature(Feature.WITCH_HUT, Configuration.NONE, FeatureDecorator.f_7270920, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            configureFeature(Feature.DESERT_TEMPLE, Configuration.NONE, FeatureDecorator.f_7270920, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            configureFeature(Feature.JUNGLE_TEMPLE, Configuration.NONE, FeatureDecorator.f_7270920, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            configureFeature(Feature.IGLOO, Configuration.NONE, FeatureDecorator.f_7270920, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            configureFeature(Feature.SHIPWRECK, new ShipwreckConfiguration(false), FeatureDecorator.f_7270920, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            configureFeature(Feature.OCEAN_MONUMENT, Configuration.NONE, FeatureDecorator.f_7270920, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            configureFeature(Feature.MANSION, Configuration.NONE, FeatureDecorator.f_7270920, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            configureFeature(
                Feature.OCEAN_RUIN,
                new OceanRuinConfiguration(OceanRuinStructure.Type.COLD, 0.3F, 0.9F),
                FeatureDecorator.f_7270920,
                DecoratorConfiguration.NONE
            )
        );
        this.addFeature(
            GenerationStep.Decoration.UNDERGROUND_STRUCTURES,
            configureFeature(Feature.BURIED_TREASURE, new BuriedTreasureConfiguration(0.01F), FeatureDecorator.f_7270920, DecoratorConfiguration.NONE)
        );
        this.addFeature(
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            configureFeature(Feature.f_3430537, new C_3146632("village/plains/town_centers", 6), FeatureDecorator.f_7270920, DecoratorConfiguration.NONE)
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
            FluidState fluidState = worldView.getFluidState(blockPos);
            if (fluidState.getFluid() == Fluids.WATER && blockState.getBlock() instanceof LiquidBlock) {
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

    public void addFeature(GenerationStep.Decoration decoration, C_3152949<?> c_3152949) {
        if (c_3152949.f_9334621 == Feature.STRUCTURES) {
            this.flowers.add(c_3152949);
        }

        this.features.get(decoration).add(c_3152949);
    }

    public <C extends C_9291716> void addCarver(GenerationStep.Carving carving, ConfiguredWorldCarver<C> configuredWorldCarver) {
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
    public <C extends Configuration> C getStructureConfig(StructureFeature<C> structureFeature) {
        return (C)this.structureConfigs.get(structureFeature);
    }

    public List<C_3152949<?>> getFlowers() {
        return this.flowers;
    }

    public List<C_3152949<?>> getFeatures(GenerationStep.Decoration decoration) {
        return this.features.get(decoration);
    }

    public void placeFeatures(
        GenerationStep.Decoration decoration,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        WorldAccess worldAccess,
        long l,
        WorldGenRandom worldGenRandom,
        BlockPos blockPos
    ) {
        int i = 0;

        for (C_3152949<?> c_3152949 : this.features.get(decoration)) {
            worldGenRandom.setFeatureSeed(l, i, decoration.ordinal());
            c_3152949.m_4136252(worldAccess, abstractChunkGenerator, worldGenRandom, blockPos);
            i++;
        }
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

    public void buildSurfaces(
        Random random, ChunkAccess chunkAccess, int i, int j, int k, double d, BlockState blockState, BlockState blockState2, int l, long m
    ) {
        this.surfaceBuilder.m_4085107(m);
        this.surfaceBuilder.m_0504676(random, chunkAccess, this, i, j, k, d, blockState, blockState2, l, m);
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

    public final float getDepth() {
        return this.depth;
    }

    public final float getDownfall() {
        return this.downfall;
    }

    @Environment(EnvType.CLIENT)
    public Text getName() {
        return new TranslatableText(this.getTranslationKey());
    }

    public String getTranslationKey() {
        if (this.key == null) {
            this.key = Utils.makeTranslationKey("biome", Registry.BIOME.getKey(this));
        }

        return this.key;
    }

    public final float getScale() {
        return this.scale;
    }

    public final float getTemperature() {
        return this.temperature;
    }

    public final int getWaterColor() {
        return this.waterColor;
    }

    public final int getWaterFogColor() {
        return this.waterFogColor;
    }

    public final Biome.BiomeCategory getBiomeCategory() {
        return this.biomeCategory;
    }

    public ConfiguredSurfaceBuilder<?> getSurfaceBuilder() {
        return this.surfaceBuilder;
    }

    public SurfaceBuilderConfiguration getSurfaceBuilderConfig() {
        return this.surfaceBuilder.getConfig();
    }

    @Nullable
    public String getParent() {
        return this.parent;
    }

    public enum BiomeCategory {
        NONE("none"),
        TAIGA("taiga"),
        MOUNTAINS("extreme_hills"),
        JUNGLE("jungle"),
        BADLANDS("mesa"),
        PLAINS("plains"),
        SAVANNA("savanna"),
        ICY("icy"),
        END("the_end"),
        BEACH("beach"),
        FOREST("forest"),
        OCEAN("ocean"),
        DESERT("desert"),
        RIVER("river"),
        SWAMP("swamp"),
        MUSHROOM("mushroom"),
        HELL("nether");

        private static final Map<String, Biome.BiomeCategory> f_6978793 = Arrays.stream(values())
            .collect(Collectors.toMap(Biome.BiomeCategory::m_1155296, biomeCategory -> (Biome.BiomeCategory)biomeCategory));
        private final String f_7601369;

        BiomeCategory(String string) {
            this.f_7601369 = string;
        }

        public String m_1155296() {
            return this.f_7601369;
        }
    }

    public static class Builder {
        @Nullable
        private ConfiguredSurfaceBuilder<?> surfaceBuilder;
        @Nullable
        private Biome.Precipitation precipitation;
        @Nullable
        private Biome.BiomeCategory biomeCategory;
        @Nullable
        private Float depth;
        @Nullable
        private Float scale;
        @Nullable
        private Float temperature;
        @Nullable
        private Float downfall;
        @Nullable
        private Integer waterColor;
        @Nullable
        private Integer waterFogColor;
        @Nullable
        private String parent;

        public <SC extends SurfaceBuilderConfiguration> Biome.Builder m_6265081(SurfaceBuilder<SC> surfaceBuilder, SC surfaceBuilderConfiguration) {
            this.surfaceBuilder = new ConfiguredSurfaceBuilder<>(surfaceBuilder, surfaceBuilderConfiguration);
            return this;
        }

        public Biome.Builder setSurfaceBuilder(ConfiguredSurfaceBuilder<?> configuredSurfaceBuilder) {
            this.surfaceBuilder = configuredSurfaceBuilder;
            return this;
        }

        public Biome.Builder setPrecipitation(Biome.Precipitation precipitation) {
            this.precipitation = precipitation;
            return this;
        }

        public Biome.Builder setBiomeCategory(Biome.BiomeCategory biomeCategory) {
            this.biomeCategory = biomeCategory;
            return this;
        }

        public Biome.Builder setDepth(float f) {
            this.depth = f;
            return this;
        }

        public Biome.Builder setScale(float f) {
            this.scale = f;
            return this;
        }

        public Biome.Builder setTemperature(float f) {
            this.temperature = f;
            return this;
        }

        public Biome.Builder setDownfall(float f) {
            this.downfall = f;
            return this;
        }

        public Biome.Builder setWaterColor(int i) {
            this.waterColor = i;
            return this;
        }

        public Biome.Builder setWaterFogColor(int i) {
            this.waterFogColor = i;
            return this;
        }

        public Biome.Builder setParent(@Nullable String string) {
            this.parent = string;
            return this;
        }

        @Override
        public String toString() {
            return "BiomeBuilder{\nsurfaceBuilder="
                + this.surfaceBuilder
                + ",\nprecipitation="
                + this.precipitation
                + ",\nbiomeCategory="
                + this.biomeCategory
                + ",\ndepth="
                + this.depth
                + ",\nscale="
                + this.scale
                + ",\ntemperature="
                + this.temperature
                + ",\ndownfall="
                + this.downfall
                + ",\nwaterColor="
                + this.waterColor
                + ",\nwaterFogColor="
                + this.waterFogColor
                + ",\nparent='"
                + this.parent
                + '\''
                + "\n"
                + '}';
        }
    }

    public enum Precipitation {
        NONE("none"),
        RAIN("rain"),
        SNOW("snow");

        private static final Map<String, Biome.Precipitation> f_3848962 = Arrays.stream(values())
            .collect(Collectors.toMap(Biome.Precipitation::m_1055800, precipitation -> (Biome.Precipitation)precipitation));
        private final String f_8251398;

        Precipitation(String string) {
            this.f_8251398 = string;
        }

        public String m_1055800() {
            return this.f_8251398;
        }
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
        OCEAN("ocean"),
        COLD("cold"),
        MEDIUM("medium"),
        WARM("warm");

        private static final Map<String, Biome.TemperatureCategory> f_6354482 = Arrays.stream(values())
            .collect(Collectors.toMap(Biome.TemperatureCategory::m_8555691, temperatureCategory -> (Biome.TemperatureCategory)temperatureCategory));
        private final String f_4132969;

        TemperatureCategory(String string) {
            this.f_4132969 = string;
        }

        public String m_8555691() {
            return this.f_4132969;
        }
    }
}

