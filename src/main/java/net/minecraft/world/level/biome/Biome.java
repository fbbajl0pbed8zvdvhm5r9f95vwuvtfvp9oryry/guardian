package net.minecraft.world.level.biome;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.longs.Long2FloatLinkedOpenHashMap;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.data.BuiltinRegistries;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.surfacebuilders.ConfiguredSurfaceBuilder;
import net.minecraft.world.level.levelgen.synth.PerlinSimplexNoise;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class Biome {
    public static final Logger LOGGER = LogManager.getLogger();
    public static final Codec<Biome> DIRECT_CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                Biome.ClimateSettings.CODEC.forGetter(biome -> biome.climateSettings),
                Biome.BiomeCategory.CODEC.fieldOf("category").forGetter(biome -> biome.biomeCategory),
                Codec.FLOAT.fieldOf("depth").forGetter(biome -> biome.depth),
                Codec.FLOAT.fieldOf("scale").forGetter(biome -> biome.scale),
                BiomeSpecialEffects.CODEC.fieldOf("effects").forGetter(biome -> biome.specialEffects),
                BiomeGenerationSettings.CODEC.forGetter(biome -> biome.generationSettings),
                MobSpawnSettings.CODEC.forGetter(biome -> biome.mobSettings)
            )
            .apply(instance, Biome::new)
    );
    public static final Codec<Biome> NETWORK_CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                Biome.ClimateSettings.CODEC.forGetter(biome -> biome.climateSettings),
                Biome.BiomeCategory.CODEC.fieldOf("category").forGetter(biome -> biome.biomeCategory),
                Codec.FLOAT.fieldOf("depth").forGetter(biome -> biome.depth),
                Codec.FLOAT.fieldOf("scale").forGetter(biome -> biome.scale),
                BiomeSpecialEffects.CODEC.fieldOf("effects").forGetter(biome -> biome.specialEffects)
            )
            .apply(
                instance,
                (climateSettings, biomeCategory, float_, float_2, biomeSpecialEffects) -> new Biome(
                    climateSettings, biomeCategory, float_, float_2, biomeSpecialEffects, BiomeGenerationSettings.EMPTY, MobSpawnSettings.EMPTY
                )
            )
    );
    public static final Codec<Supplier<Biome>> CODEC = RegistryFileCodec.create(Registry.BIOME_REGISTRY, DIRECT_CODEC);
    public static final Codec<List<Supplier<Biome>>> LIST_CODEC = RegistryFileCodec.homogeneousList(Registry.BIOME_REGISTRY, DIRECT_CODEC);
    private final Map<Integer, List<StructureFeature<?>>> structuresByStep = Registry.STRUCTURE_FEATURE
        .stream()
        .collect(Collectors.groupingBy(structureFeature -> structureFeature.step().ordinal()));
    private static final PerlinSimplexNoise TEMPERATURE_NOISE = new PerlinSimplexNoise(new WorldgenRandom(1234L), ImmutableList.of(0));
    static final PerlinSimplexNoise FROZEN_TEMPERATURE_NOISE = new PerlinSimplexNoise(new WorldgenRandom(3456L), ImmutableList.of(-2, -1, 0));
    public static final PerlinSimplexNoise BIOME_INFO_NOISE = new PerlinSimplexNoise(new WorldgenRandom(2345L), ImmutableList.of(0));
    private static final int TEMPERATURE_CACHE_SIZE = 1024;
    private final Biome.ClimateSettings climateSettings;
    private final BiomeGenerationSettings generationSettings;
    private final MobSpawnSettings mobSettings;
    private final float depth;
    private final float scale;
    private final Biome.BiomeCategory biomeCategory;
    private final BiomeSpecialEffects specialEffects;
    private final ThreadLocal<Long2FloatLinkedOpenHashMap> temperatureCache = ThreadLocal.withInitial(() -> Util.make(() -> {
        Long2FloatLinkedOpenHashMap long2FloatLinkedOpenHashMap = new Long2FloatLinkedOpenHashMap(1024, 0.25F) {
            @Override
            protected void rehash(int i) {
            }
        };
        long2FloatLinkedOpenHashMap.defaultReturnValue(Float.NaN);
        return long2FloatLinkedOpenHashMap;
    }));

    Biome(
        Biome.ClimateSettings climateSettings,
        Biome.BiomeCategory biomeCategory,
        float depth,
        float scale,
        BiomeSpecialEffects specialEffects,
        BiomeGenerationSettings generationSettings,
        MobSpawnSettings mobSettings
    ) {
        this.climateSettings = climateSettings;
        this.generationSettings = generationSettings;
        this.mobSettings = mobSettings;
        this.biomeCategory = biomeCategory;
        this.depth = depth;
        this.scale = scale;
        this.specialEffects = specialEffects;
    }

    public int getSkyColor() {
        return this.specialEffects.getSkyColor();
    }

    public MobSpawnSettings getMobSettings() {
        return this.mobSettings;
    }

    public Biome.Precipitation getPrecipitation() {
        return this.climateSettings.precipitation;
    }

    /**
     * Checks to see if the rainfall level of the biome is extremely high
     */
    public boolean isHumid() {
        return this.getDownfall() > 0.85F;
    }

    private float getHeightAdjustedTemperature(BlockPos pos) {
        float f = this.climateSettings.temperatureModifier.modifyTemperature(pos, this.getBaseTemperature());
        if (pos.getY() > 64) {
            float g = (float)(TEMPERATURE_NOISE.getValue(pos.getX() / 8.0F, pos.getZ() / 8.0F, false) * 4.0);
            return f - (g + pos.getY() - 64.0F) * 0.05F / 30.0F;
        } else {
            return f;
        }
    }

    public final float getTemperature(BlockPos pos) {
        long l = pos.asLong();
        Long2FloatLinkedOpenHashMap long2FloatLinkedOpenHashMap = this.temperatureCache.get();
        float f = long2FloatLinkedOpenHashMap.get(l);
        if (!Float.isNaN(f)) {
            return f;
        }

        float g = this.getHeightAdjustedTemperature(pos);
        if (long2FloatLinkedOpenHashMap.size() == 1024) {
            long2FloatLinkedOpenHashMap.removeFirstFloat();
        }

        long2FloatLinkedOpenHashMap.put(l, g);
        return g;
    }

    public boolean shouldFreeze(LevelReader level, BlockPos pos) {
        return this.shouldFreeze(level, pos, true);
    }

    public boolean shouldFreeze(LevelReader level, BlockPos water, boolean mustBeAtEdge) {
        if (this.getTemperature(water) >= 0.15F) {
            return false;
        }

        if (water.getY() >= level.getMinBuildHeight() && water.getY() < level.getMaxBuildHeight() && level.getBrightness(LightLayer.BLOCK, water) < 10) {
            BlockState blockState = level.getBlockState(water);
            FluidState fluidState = level.getFluidState(water);
            if (fluidState.getType() == Fluids.WATER && blockState.getBlock() instanceof LiquidBlock) {
                if (!mustBeAtEdge) {
                    return true;
                }

                boolean bl = level.isWaterAt(water.west()) && level.isWaterAt(water.east()) && level.isWaterAt(water.north()) && level.isWaterAt(water.south());
                if (!bl) {
                    return true;
                }
            }
        }

        return false;
    }

    public boolean isColdEnoughToSnow(BlockPos pos) {
        return this.getTemperature(pos) < 0.15F;
    }

    public boolean shouldSnow(LevelReader level, BlockPos pos) {
        if (!this.isColdEnoughToSnow(pos)) {
            return false;
        }

        if (pos.getY() >= level.getMinBuildHeight() && pos.getY() < level.getMaxBuildHeight() && level.getBrightness(LightLayer.BLOCK, pos) < 10) {
            BlockState blockState = level.getBlockState(pos);
            if (blockState.isAir() && Blocks.SNOW.defaultBlockState().canSurvive(level, pos)) {
                return true;
            }
        }

        return false;
    }

    public BiomeGenerationSettings getGenerationSettings() {
        return this.generationSettings;
    }

    public void generate(
        StructureFeatureManager structureManager, ChunkGenerator chunkGenerator, WorldGenRegion levelGenRegion, long seed, WorldgenRandom random, BlockPos pos
    ) {
        List<List<Supplier<ConfiguredFeature<?, ?>>>> list = this.generationSettings.features();
        Registry<ConfiguredFeature<?, ?>> registry = levelGenRegion.registryAccess().registryOrThrow(Registry.CONFIGURED_FEATURE_REGISTRY);
        Registry<StructureFeature<?>> registry2 = levelGenRegion.registryAccess().registryOrThrow(Registry.STRUCTURE_FEATURE_REGISTRY);
        int i = GenerationStep.Decoration.values().length;

        for (int j = 0; j < i; j++) {
            int k = 0;
            if (structureManager.shouldGenerateFeatures()) {
                for (StructureFeature<?> structureFeature : this.structuresByStep.getOrDefault(j, Collections.emptyList())) {
                    random.setFeatureSeed(seed, k, j);
                    int l = SectionPos.blockToSectionCoord(pos.getX());
                    int m = SectionPos.blockToSectionCoord(pos.getZ());
                    int n = SectionPos.sectionToBlockCoord(l);
                    int o = SectionPos.sectionToBlockCoord(m);
                    Supplier<String> supplier = () -> registry2.getResourceKey(structureFeature).map(Object::toString).orElseGet(structureFeature::toString);

                    try {
                        int p = levelGenRegion.getMinBuildHeight() + 1;
                        int q = levelGenRegion.getMaxBuildHeight() - 1;
                        levelGenRegion.setCurrentlyGenerating(supplier);
                        structureManager.startsForFeature(SectionPos.of(pos), structureFeature)
                            .forEach(
                                structureStart -> structureStart.placeInChunk(
                                    levelGenRegion, structureManager, chunkGenerator, random, new BoundingBox(n, p, o, n + 15, q, o + 15), new ChunkPos(l, m)
                                )
                            );
                    } catch (Exception exception) {
                        CrashReport crashReport = CrashReport.forThrowable(exception, "Feature placement");
                        crashReport.addCategory("Feature").setDetail("Description", supplier::get);
                        throw new ReportedException(crashReport);
                    }

                    k++;
                }
            }

            if (list.size() > j) {
                for (Supplier<ConfiguredFeature<?, ?>> supplier2 : list.get(j)) {
                    ConfiguredFeature<?, ?> configuredFeature = supplier2.get();
                    Supplier<String> supplier3 = () -> registry.getResourceKey(configuredFeature).map(Object::toString).orElseGet(configuredFeature::toString);
                    random.setFeatureSeed(seed, k, j);

                    try {
                        levelGenRegion.setCurrentlyGenerating(supplier3);
                        configuredFeature.place(levelGenRegion, chunkGenerator, random, pos);
                    } catch (Exception exception2) {
                        CrashReport crashReport2 = CrashReport.forThrowable(exception2, "Feature placement");
                        crashReport2.addCategory("Feature").setDetail("Description", supplier3::get);
                        throw new ReportedException(crashReport2);
                    }

                    k++;
                }
            }
        }

        levelGenRegion.setCurrentlyGenerating(null);
    }

    public int getFogColor() {
        return this.specialEffects.getFogColor();
    }

    public int getGrassColor(double posX, double posZ) {
        int i = this.specialEffects.getGrassColorOverride().orElseGet(this::getGrassColorFromTexture);
        return this.specialEffects.getGrassColorModifier().modifyColor(posX, posZ, i);
    }

    private int getGrassColorFromTexture() {
        double d = Mth.clamp(this.climateSettings.temperature, 0.0F, 1.0F);
        double e = Mth.clamp(this.climateSettings.downfall, 0.0F, 1.0F);
        return GrassColor.get(d, e);
    }

    public int getFoliageColor() {
        return this.specialEffects.getFoliageColorOverride().orElseGet(this::getFoliageColorFromTexture);
    }

    private int getFoliageColorFromTexture() {
        double d = Mth.clamp(this.climateSettings.temperature, 0.0F, 1.0F);
        double e = Mth.clamp(this.climateSettings.downfall, 0.0F, 1.0F);
        return FoliageColor.get(d, e);
    }

    public void buildSurfaceAt(
        Random random,
        ChunkAccess chunk,
        int x,
        int z,
        int height,
        double noise,
        BlockState defaultBlock,
        BlockState defaultFluid,
        int seaLevel,
        int minSurfaceLevel,
        long seed
    ) {
        ConfiguredSurfaceBuilder<?> configuredSurfaceBuilder = this.generationSettings.getSurfaceBuilder().get();
        configuredSurfaceBuilder.initNoise(seed);
        configuredSurfaceBuilder.apply(random, chunk, this, x, z, height, noise, defaultBlock, defaultFluid, seaLevel, minSurfaceLevel, seed);
    }

    public final float getDepth() {
        return this.depth;
    }

    /**
     * Gets a floating point representation of this biome's rainfall
     */
    public final float getDownfall() {
        return this.climateSettings.downfall;
    }

    public final float getScale() {
        return this.scale;
    }

    public final float getBaseTemperature() {
        return this.climateSettings.temperature;
    }

    public BiomeSpecialEffects getSpecialEffects() {
        return this.specialEffects;
    }

    public final int getWaterColor() {
        return this.specialEffects.getWaterColor();
    }

    public final int getWaterFogColor() {
        return this.specialEffects.getWaterFogColor();
    }

    public Optional<AmbientParticleSettings> getAmbientParticle() {
        return this.specialEffects.getAmbientParticleSettings();
    }

    public Optional<SoundEvent> getAmbientLoop() {
        return this.specialEffects.getAmbientLoopSoundEvent();
    }

    public Optional<AmbientMoodSettings> getAmbientMood() {
        return this.specialEffects.getAmbientMoodSettings();
    }

    public Optional<AmbientAdditionsSettings> getAmbientAdditions() {
        return this.specialEffects.getAmbientAdditionsSettings();
    }

    public Optional<Music> getBackgroundMusic() {
        return this.specialEffects.getBackgroundMusic();
    }

    public final Biome.BiomeCategory getBiomeCategory() {
        return this.biomeCategory;
    }

    @Override
    public String toString() {
        ResourceLocation resourceLocation = BuiltinRegistries.BIOME.getKey(this);
        return resourceLocation == null ? super.toString() : resourceLocation.toString();
    }

    public static class BiomeBuilder {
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
        private Biome.TemperatureModifier temperatureModifier = Biome.TemperatureModifier.NONE;
        @Nullable
        private Float downfall;
        @Nullable
        private BiomeSpecialEffects specialEffects;
        @Nullable
        private MobSpawnSettings mobSpawnSettings;
        @Nullable
        private BiomeGenerationSettings generationSettings;

        public Biome.BiomeBuilder precipitation(Biome.Precipitation precipitation) {
            this.precipitation = precipitation;
            return this;
        }

        public Biome.BiomeBuilder biomeCategory(Biome.BiomeCategory biomeCategory) {
            this.biomeCategory = biomeCategory;
            return this;
        }

        public Biome.BiomeBuilder depth(float depth) {
            this.depth = depth;
            return this;
        }

        public Biome.BiomeBuilder scale(float scale) {
            this.scale = scale;
            return this;
        }

        public Biome.BiomeBuilder temperature(float temperature) {
            this.temperature = temperature;
            return this;
        }

        public Biome.BiomeBuilder downfall(float downfall) {
            this.downfall = downfall;
            return this;
        }

        public Biome.BiomeBuilder specialEffects(BiomeSpecialEffects effects) {
            this.specialEffects = effects;
            return this;
        }

        public Biome.BiomeBuilder mobSpawnSettings(MobSpawnSettings mobSpawnSettings) {
            this.mobSpawnSettings = mobSpawnSettings;
            return this;
        }

        public Biome.BiomeBuilder generationSettings(BiomeGenerationSettings generationSettings) {
            this.generationSettings = generationSettings;
            return this;
        }

        public Biome.BiomeBuilder temperatureAdjustment(Biome.TemperatureModifier temperatureSettings) {
            this.temperatureModifier = temperatureSettings;
            return this;
        }

        public Biome build() {
            if (this.precipitation != null
                && this.biomeCategory != null
                && this.depth != null
                && this.scale != null
                && this.temperature != null
                && this.downfall != null
                && this.specialEffects != null
                && this.mobSpawnSettings != null
                && this.generationSettings != null) {
                return new Biome(
                    new Biome.ClimateSettings(this.precipitation, this.temperature, this.temperatureModifier, this.downfall),
                    this.biomeCategory,
                    this.depth,
                    this.scale,
                    this.specialEffects,
                    this.generationSettings,
                    this.mobSpawnSettings
                );
            } else {
                throw new IllegalStateException("You are missing parameters to build a proper biome\n" + this);
            }
        }

        @Override
        public String toString() {
            return "BiomeBuilder{\nprecipitation="
                + this.precipitation
                + ",\nbiomeCategory="
                + this.biomeCategory
                + ",\ndepth="
                + this.depth
                + ",\nscale="
                + this.scale
                + ",\ntemperature="
                + this.temperature
                + ",\ntemperatureModifier="
                + this.temperatureModifier
                + ",\ndownfall="
                + this.downfall
                + ",\nspecialEffects="
                + this.specialEffects
                + ",\nmobSpawnSettings="
                + this.mobSpawnSettings
                + ",\ngenerationSettings="
                + this.generationSettings
                + ",\n}";
        }
    }

    public enum BiomeCategory implements StringRepresentable {
        NONE("none"),
        TAIGA("taiga"),
        EXTREME_HILLS("extreme_hills"),
        JUNGLE("jungle"),
        MESA("mesa"),
        PLAINS("plains"),
        SAVANNA("savanna"),
        ICY("icy"),
        THEEND("the_end"),
        BEACH("beach"),
        FOREST("forest"),
        OCEAN("ocean"),
        DESERT("desert"),
        RIVER("river"),
        SWAMP("swamp"),
        MUSHROOM("mushroom"),
        NETHER("nether"),
        UNDERGROUND("underground");

        public static final Codec<Biome.BiomeCategory> CODEC = StringRepresentable.fromEnum(Biome.BiomeCategory::values, Biome.BiomeCategory::byName);
        private static final Map<String, Biome.BiomeCategory> BY_NAME = Arrays.stream(values())
            .collect(Collectors.toMap(Biome.BiomeCategory::getName, biomeCategory -> (Biome.BiomeCategory)biomeCategory));
        private final String name;

        BiomeCategory(String name) {
            this.name = name;
        }

        public String getName() {
            return this.name;
        }

        public static Biome.BiomeCategory byName(String name) {
            return BY_NAME.get(name);
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    public static class ClimateParameters {
        public static final Codec<Biome.ClimateParameters> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Codec.floatRange(-2.0F, 2.0F).fieldOf("temperature").forGetter(climateParameters -> climateParameters.temperature),
                    Codec.floatRange(-2.0F, 2.0F).fieldOf("humidity").forGetter(climateParameters -> climateParameters.humidity),
                    Codec.floatRange(-2.0F, 2.0F).fieldOf("altitude").forGetter(climateParameters -> climateParameters.altitude),
                    Codec.floatRange(-2.0F, 2.0F).fieldOf("weirdness").forGetter(climateParameters -> climateParameters.weirdness),
                    Codec.floatRange(0.0F, 1.0F).fieldOf("offset").forGetter(climateParameters -> climateParameters.offset)
                )
                .apply(instance, Biome.ClimateParameters::new)
        );
        private final float temperature;
        private final float humidity;
        private final float altitude;
        private final float weirdness;
        private final float offset;

        public ClimateParameters(float temperature, float humidity, float altitude, float weirdness, float offset) {
            this.temperature = temperature;
            this.humidity = humidity;
            this.altitude = altitude;
            this.weirdness = weirdness;
            this.offset = offset;
        }

        @Override
        public String toString() {
            return "temp: "
                + this.temperature
                + ", hum: "
                + this.humidity
                + ", alt: "
                + this.altitude
                + ", weird: "
                + this.weirdness
                + ", offset: "
                + this.offset;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }

            if (other != null && this.getClass() == other.getClass()) {
                Biome.ClimateParameters climateParameters = (Biome.ClimateParameters)other;
                if (Float.compare(climateParameters.temperature, this.temperature) != 0) {
                    return false;
                } else if (Float.compare(climateParameters.humidity, this.humidity) != 0) {
                    return false;
                } else {
                    return Float.compare(climateParameters.altitude, this.altitude) != 0
                        ? false
                        : Float.compare(climateParameters.weirdness, this.weirdness) == 0;
                }
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            int i = this.temperature != 0.0F ? Float.floatToIntBits(this.temperature) : 0;
            i = 31 * i + (this.humidity != 0.0F ? Float.floatToIntBits(this.humidity) : 0);
            i = 31 * i + (this.altitude != 0.0F ? Float.floatToIntBits(this.altitude) : 0);
            return 31 * i + (this.weirdness != 0.0F ? Float.floatToIntBits(this.weirdness) : 0);
        }

        public float fitness(Biome.ClimateParameters attributes) {
            return (this.temperature - attributes.temperature) * (this.temperature - attributes.temperature)
                + (this.humidity - attributes.humidity) * (this.humidity - attributes.humidity)
                + (this.altitude - attributes.altitude) * (this.altitude - attributes.altitude)
                + (this.weirdness - attributes.weirdness) * (this.weirdness - attributes.weirdness)
                + (this.offset - attributes.offset) * (this.offset - attributes.offset);
        }
    }

    static class ClimateSettings {
        public static final MapCodec<Biome.ClimateSettings> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    Biome.Precipitation.CODEC.fieldOf("precipitation").forGetter(climateSettings -> climateSettings.precipitation),
                    Codec.FLOAT.fieldOf("temperature").forGetter(climateSettings -> climateSettings.temperature),
                    Biome.TemperatureModifier.CODEC
                        .optionalFieldOf("temperature_modifier", Biome.TemperatureModifier.NONE)
                        .forGetter(climateSettings -> climateSettings.temperatureModifier),
                    Codec.FLOAT.fieldOf("downfall").forGetter(climateSettings -> climateSettings.downfall)
                )
                .apply(instance, Biome.ClimateSettings::new)
        );
        final Biome.Precipitation precipitation;
        final float temperature;
        final Biome.TemperatureModifier temperatureModifier;
        final float downfall;

        ClimateSettings(Biome.Precipitation precipitation, float temperature, Biome.TemperatureModifier temperatureModifier, float downfall) {
            this.precipitation = precipitation;
            this.temperature = temperature;
            this.temperatureModifier = temperatureModifier;
            this.downfall = downfall;
        }
    }

    public enum Precipitation implements StringRepresentable {
        NONE("none"),
        RAIN("rain"),
        SNOW("snow");

        public static final Codec<Biome.Precipitation> CODEC = StringRepresentable.fromEnum(Biome.Precipitation::values, Biome.Precipitation::byName);
        private static final Map<String, Biome.Precipitation> BY_NAME = Arrays.stream(values())
            .collect(Collectors.toMap(Biome.Precipitation::getName, precipitation -> (Biome.Precipitation)precipitation));
        private final String name;

        Precipitation(String name) {
            this.name = name;
        }

        public String getName() {
            return this.name;
        }

        public static Biome.Precipitation byName(String name) {
            return BY_NAME.get(name);
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    public enum TemperatureModifier implements StringRepresentable {
        NONE("none") {
            @Override
            public float modifyTemperature(BlockPos pos, float temperature) {
                return temperature;
            }
        },
        FROZEN("frozen") {
            @Override
            public float modifyTemperature(BlockPos pos, float temperature) {
                double d = Biome.FROZEN_TEMPERATURE_NOISE.getValue(pos.getX() * 0.05, pos.getZ() * 0.05, false) * 7.0;
                double e = Biome.BIOME_INFO_NOISE.getValue(pos.getX() * 0.2, pos.getZ() * 0.2, false);
                double f = d + e;
                if (f < 0.3) {
                    double g = Biome.BIOME_INFO_NOISE.getValue(pos.getX() * 0.09, pos.getZ() * 0.09, false);
                    if (g < 0.8) {
                        return 0.2F;
                    }
                }

                return temperature;
            }
        };

        private final String name;
        public static final Codec<Biome.TemperatureModifier> CODEC = StringRepresentable.fromEnum(
            Biome.TemperatureModifier::values, Biome.TemperatureModifier::byName
        );
        private static final Map<String, Biome.TemperatureModifier> BY_NAME = Arrays.stream(values())
            .collect(Collectors.toMap(Biome.TemperatureModifier::getName, temperatureModifier -> (Biome.TemperatureModifier)temperatureModifier));

        public abstract float modifyTemperature(BlockPos pos, float temperature);

        TemperatureModifier(String name) {
            this.name = name;
        }

        public String getName() {
            return this.name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }

        public static Biome.TemperatureModifier byName(String name) {
            return BY_NAME.get(name);
        }
    }
}

