package net.minecraft.world.level.biome;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Sets;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.util.Function6;
import com.mojang.datafixers.util.Function8;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.longs.Long2FloatLinkedOpenHashMap;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
    public static final Codec<Biome> DIRECT_CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Biome.ClimateSettings.CODEC.forGetter((biome) -> {
            return biome.climateSettings;
        }), Biome.BiomeCategory.CODEC.fieldOf("category").forGetter((biome) -> {
            return biome.biomeCategory;
        }), Codec.FLOAT.fieldOf("depth").forGetter((biome) -> {
            return biome.depth;
        }), Codec.FLOAT.fieldOf("scale").forGetter((biome) -> {
            return biome.scale;
        }), BiomeSpecialEffects.CODEC.fieldOf("effects").forGetter((biome) -> {
            return biome.specialEffects;
        }), BiomeGenerationSettings.CODEC.forGetter((biome) -> {
            return biome.generationSettings;
        }), MobSpawnSettings.CODEC.forGetter((biome) -> {
            return biome.mobSettings;
        }), Codec.STRING.optionalFieldOf("parent").forGetter((biome) -> {
            return Optional.ofNullable(biome.parent);
        })).apply(instance, (Function8)(Biome::new));
    });
    public static final Codec<Biome> NETWORK_CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Biome.ClimateSettings.CODEC.forGetter((biome) -> {
            return biome.climateSettings;
        }), Biome.BiomeCategory.CODEC.fieldOf("category").forGetter((biome) -> {
            return biome.biomeCategory;
        }), Codec.FLOAT.fieldOf("depth").forGetter((biome) -> {
            return biome.depth;
        }), Codec.FLOAT.fieldOf("scale").forGetter((biome) -> {
            return biome.scale;
        }), BiomeSpecialEffects.CODEC.fieldOf("effects").forGetter((biome) -> {
            return biome.specialEffects;
        }), Codec.STRING.optionalFieldOf("parent").forGetter((biome) -> {
            return Optional.ofNullable(biome.parent);
        })).apply(instance, (Function6)((climateSettings, biomeCategory, float_, float_2, biomeSpecialEffects, optional) -> {
            return new Biome(climateSettings, biomeCategory, float_, float_2, biomeSpecialEffects, BiomeGenerationSettings.EMPTY, MobSpawnSettings.EMPTY, optional);
        }));
    });
    public static final Codec<Supplier<Biome>> CODEC;
    public static final Set<Biome> EXPLORABLE_BIOMES;
    private final Map<Integer, List<StructureFeature<?>>> structuresByStep;
    private static final PerlinSimplexNoise TEMPERATURE_NOISE;
    private static final PerlinSimplexNoise FROZEN_TEMPERATURE_NOISE;
    public static final PerlinSimplexNoise BIOME_INFO_NOISE;
    private final ClimateSettings climateSettings;
    private final BiomeGenerationSettings generationSettings;
    private final MobSpawnSettings mobSettings;
    private final float depth;
    private final float scale;
    @Nullable
    protected final String parent;
    private final BiomeCategory biomeCategory;
    private final BiomeSpecialEffects specialEffects;
    private final ThreadLocal<Long2FloatLinkedOpenHashMap> temperatureCache;

    private Biome(ClimateSettings climateSettings, BiomeCategory biomeCategory, float f, float g, BiomeSpecialEffects biomeSpecialEffects, BiomeGenerationSettings biomeGenerationSettings, MobSpawnSettings mobSpawnSettings, Optional<String> optional) {
        this.structuresByStep = (Map)Registry.STRUCTURE_FEATURE.stream().collect(Collectors.groupingBy((structureFeature) -> {
            return structureFeature.step().ordinal();
        }));
        this.temperatureCache = ThreadLocal.withInitial(() -> {
            return (Long2FloatLinkedOpenHashMap)Util.make(() -> {
                Long2FloatLinkedOpenHashMap long2FloatLinkedOpenHashMap = new Long2FloatLinkedOpenHashMap(1024, 0.25F) {
                    protected void rehash(int i) {
                    }
                };
                long2FloatLinkedOpenHashMap.defaultReturnValue(Float.NaN);
                return long2FloatLinkedOpenHashMap;
            });
        });
        this.climateSettings = climateSettings;
        this.generationSettings = biomeGenerationSettings;
        this.mobSettings = mobSpawnSettings;
        this.biomeCategory = biomeCategory;
        this.depth = f;
        this.scale = g;
        this.specialEffects = biomeSpecialEffects;
        this.parent = (String)optional.orElse((Object)null);
    }

    public boolean isMutated() {
        return this.parent != null;
    }

    @Environment(EnvType.CLIENT)
    public int getSkyColor() {
        return this.specialEffects.getSkyColor();
    }

    public MobSpawnSettings getMobSettings() {
        return this.mobSettings;
    }

    public Precipitation getPrecipitation() {
        return this.climateSettings.precipitation;
    }

    public boolean isHumid() {
        return this.getDownfall() > 0.85F;
    }

    private float getHeightAdjustedTemperature(BlockPos blockPos) {
        float f = this.climateSettings.temperatureModifier.modifyTemperature(blockPos, this.getBaseTemperature());
        if (blockPos.getY() > 64) {
            float g = (float)(TEMPERATURE_NOISE.getValue((double)((float)blockPos.getX() / 8.0F), (double)((float)blockPos.getZ() / 8.0F), false) * 4.0);
            return f - (g + (float)blockPos.getY() - 64.0F) * 0.05F / 30.0F;
        } else {
            return f;
        }
    }

    public final float getTemperature(BlockPos blockPos) {
        long l = blockPos.asLong();
        Long2FloatLinkedOpenHashMap long2FloatLinkedOpenHashMap = (Long2FloatLinkedOpenHashMap)this.temperatureCache.get();
        float f = long2FloatLinkedOpenHashMap.get(l);
        if (!Float.isNaN(f)) {
            return f;
        } else {
            float g = this.getHeightAdjustedTemperature(blockPos);
            if (long2FloatLinkedOpenHashMap.size() == 1024) {
                long2FloatLinkedOpenHashMap.removeFirstFloat();
            }

            long2FloatLinkedOpenHashMap.put(l, g);
            return g;
        }
    }

    public boolean shouldFreeze(LevelReader levelReader, BlockPos blockPos) {
        return this.shouldFreeze(levelReader, blockPos, true);
    }

    public boolean shouldFreeze(LevelReader levelReader, BlockPos blockPos, boolean bl) {
        if (this.getTemperature(blockPos) >= 0.15F) {
            return false;
        } else {
            if (blockPos.getY() >= 0 && blockPos.getY() < 256 && levelReader.getBrightness(LightLayer.BLOCK, blockPos) < 10) {
                BlockState blockState = levelReader.getBlockState(blockPos);
                FluidState fluidState = levelReader.getFluidState(blockPos);
                if (fluidState.getType() == Fluids.WATER && blockState.getBlock() instanceof LiquidBlock) {
                    if (!bl) {
                        return true;
                    }

                    boolean bl2 = levelReader.isWaterAt(blockPos.west()) && levelReader.isWaterAt(blockPos.east()) && levelReader.isWaterAt(blockPos.north()) && levelReader.isWaterAt(blockPos.south());
                    if (!bl2) {
                        return true;
                    }
                }
            }

            return false;
        }
    }

    public boolean shouldSnow(LevelReader levelReader, BlockPos blockPos) {
        if (this.getTemperature(blockPos) >= 0.15F) {
            return false;
        } else {
            if (blockPos.getY() >= 0 && blockPos.getY() < 256 && levelReader.getBrightness(LightLayer.BLOCK, blockPos) < 10) {
                BlockState blockState = levelReader.getBlockState(blockPos);
                if (blockState.isAir() && Blocks.SNOW.defaultBlockState().canSurvive(levelReader, blockPos)) {
                    return true;
                }
            }

            return false;
        }
    }

    public BiomeGenerationSettings getGenerationSettings() {
        return this.generationSettings;
    }

    public void generate(StructureFeatureManager structureFeatureManager, ChunkGenerator chunkGenerator, WorldGenRegion worldGenRegion, long l, WorldgenRandom worldgenRandom, BlockPos blockPos) {
        List<List<Supplier<ConfiguredFeature<?, ?>>>> list = this.generationSettings.features();
        int i = GenerationStep.Decoration.values().length;

        for(int j = 0; j < i; ++j) {
            int k = 0;
            if (structureFeatureManager.shouldGenerateFeatures()) {
                List<StructureFeature<?>> list2 = (List)this.structuresByStep.getOrDefault(j, Collections.emptyList());

                for(Iterator var13 = list2.iterator(); var13.hasNext(); ++k) {
                    StructureFeature<?> structureFeature = (StructureFeature)var13.next();
                    worldgenRandom.setFeatureSeed(l, k, j);
                    int m = blockPos.getX() >> 4;
                    int n = blockPos.getZ() >> 4;
                    int o = m << 4;
                    int p = n << 4;

                    try {
                        structureFeatureManager.startsForFeature(SectionPos.of(blockPos), structureFeature).forEach((structureStart) -> {
                            structureStart.placeInChunk(worldGenRegion, structureFeatureManager, chunkGenerator, worldgenRandom, new BoundingBox(o, p, o + 15, p + 15), new ChunkPos(m, n));
                        });
                    } catch (Exception var21) {
                        CrashReport crashReport = CrashReport.forThrowable(var21, "Feature placement");
                        crashReport.addCategory("Feature").setDetail("Id", (Object)Registry.STRUCTURE_FEATURE.getKey(structureFeature)).setDetail("Description", () -> {
                            return structureFeature.toString();
                        });
                        throw new ReportedException(crashReport);
                    }
                }
            }

            if (list.size() > j) {
                for(Iterator var23 = ((List)list.get(j)).iterator(); var23.hasNext(); ++k) {
                    Supplier<ConfiguredFeature<?, ?>> supplier = (Supplier)var23.next();
                    ConfiguredFeature<?, ?> configuredFeature = (ConfiguredFeature)supplier.get();
                    worldgenRandom.setFeatureSeed(l, k, j);

                    try {
                        configuredFeature.place(worldGenRegion, chunkGenerator, worldgenRandom, blockPos);
                    } catch (Exception var22) {
                        CrashReport crashReport2 = CrashReport.forThrowable(var22, "Feature placement");
                        crashReport2.addCategory("Feature").setDetail("Id", (Object)Registry.FEATURE.getKey(configuredFeature.feature)).setDetail("Config", (Object)configuredFeature.config).setDetail("Description", () -> {
                            return configuredFeature.feature.toString();
                        });
                        throw new ReportedException(crashReport2);
                    }
                }
            }
        }

    }

    @Environment(EnvType.CLIENT)
    public int getFogColor() {
        return this.specialEffects.getFogColor();
    }

    @Environment(EnvType.CLIENT)
    public int getGrassColor(double d, double e) {
        int i = (Integer)this.specialEffects.getGrassColorOverride().orElseGet(this::getGrassColorFromTexture);
        return this.specialEffects.getGrassColorModifier().modifyColor(d, e, i);
    }

    @Environment(EnvType.CLIENT)
    private int getGrassColorFromTexture() {
        double d = (double)Mth.clamp(this.climateSettings.temperature, 0.0F, 1.0F);
        double e = (double)Mth.clamp(this.climateSettings.downfall, 0.0F, 1.0F);
        return GrassColor.get(d, e);
    }

    @Environment(EnvType.CLIENT)
    public int getFoliageColor() {
        return (Integer)this.specialEffects.getFoliageColorOverride().orElseGet(this::getFoliageColorFromTexture);
    }

    @Environment(EnvType.CLIENT)
    private int getFoliageColorFromTexture() {
        double d = (double)Mth.clamp(this.climateSettings.temperature, 0.0F, 1.0F);
        double e = (double)Mth.clamp(this.climateSettings.downfall, 0.0F, 1.0F);
        return FoliageColor.get(d, e);
    }

    public void buildSurfaceAt(Random random, ChunkAccess chunkAccess, int i, int j, int k, double d, BlockState blockState, BlockState blockState2, int l, long m) {
        ConfiguredSurfaceBuilder<?> configuredSurfaceBuilder = (ConfiguredSurfaceBuilder)this.generationSettings.getSurfaceBuilder().get();
        configuredSurfaceBuilder.initNoise(m);
        configuredSurfaceBuilder.apply(random, chunkAccess, this, i, j, k, d, blockState, blockState2, l, m);
    }

    public BiomeTempCategory getTemperatureCategory() {
        if (this.biomeCategory == Biome.BiomeCategory.OCEAN) {
            return Biome.BiomeTempCategory.OCEAN;
        } else if ((double)this.getBaseTemperature() < 0.2) {
            return Biome.BiomeTempCategory.COLD;
        } else {
            return (double)this.getBaseTemperature() < 1.0 ? Biome.BiomeTempCategory.MEDIUM : Biome.BiomeTempCategory.WARM;
        }
    }

    public final float getDepth() {
        return this.depth;
    }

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

    public final BiomeCategory getBiomeCategory() {
        return this.biomeCategory;
    }

    @Environment(EnvType.CLIENT)
    public final int getWaterColor() {
        return this.specialEffects.getWaterColor();
    }

    @Environment(EnvType.CLIENT)
    public final int getWaterFogColor() {
        return this.specialEffects.getWaterFogColor();
    }

    @Environment(EnvType.CLIENT)
    public Optional<AmbientParticleSettings> getAmbientParticle() {
        return this.specialEffects.getAmbientParticleSettings();
    }

    @Environment(EnvType.CLIENT)
    public Optional<SoundEvent> getAmbientLoop() {
        return this.specialEffects.getAmbientLoopSoundEvent();
    }

    @Environment(EnvType.CLIENT)
    public Optional<AmbientMoodSettings> getAmbientMood() {
        return this.specialEffects.getAmbientMoodSettings();
    }

    @Environment(EnvType.CLIENT)
    public Optional<AmbientAdditionsSettings> getAmbientAdditions() {
        return this.specialEffects.getAmbientAdditionsSettings();
    }

    @Environment(EnvType.CLIENT)
    public Optional<Music> getBackgroundMusic() {
        return this.specialEffects.getBackgroundMusic();
    }

    @Nullable
    public String getParent() {
        return this.parent;
    }

    public String toString() {
        ResourceLocation resourceLocation = BuiltinRegistries.BIOME.getKey(this);
        return resourceLocation == null ? super.toString() : resourceLocation.toString();
    }

    static {
        CODEC = RegistryFileCodec.create(Registry.BIOME_REGISTRY, DIRECT_CODEC);
        EXPLORABLE_BIOMES = Sets.newHashSet();
        TEMPERATURE_NOISE = new PerlinSimplexNoise(new WorldgenRandom(1234L), ImmutableList.of(0));
        FROZEN_TEMPERATURE_NOISE = new PerlinSimplexNoise(new WorldgenRandom(3456L), ImmutableList.of(-2, -1, 0));
        BIOME_INFO_NOISE = new PerlinSimplexNoise(new WorldgenRandom(2345L), ImmutableList.of(0));
    }

    static class ClimateSettings {
        public static final MapCodec<ClimateSettings> CODEC = RecordCodecBuilder.mapCodec((instance) -> {
            return instance.group(Biome.Precipitation.CODEC.fieldOf("precipitation").forGetter((climateSettings) -> {
                return climateSettings.precipitation;
            }), Codec.FLOAT.fieldOf("temperature").forGetter((climateSettings) -> {
                return climateSettings.temperature;
            }), Biome.TemperatureModifier.CODEC.optionalFieldOf("temperature_modifier", Biome.TemperatureModifier.NONE).forGetter((climateSettings) -> {
                return climateSettings.temperatureModifier;
            }), Codec.FLOAT.fieldOf("downfall").forGetter((climateSettings) -> {
                return climateSettings.downfall;
            })).apply(instance, (Function4)(ClimateSettings::new));
        });
        private final Precipitation precipitation;
        private final float temperature;
        private final TemperatureModifier temperatureModifier;
        private final float downfall;

        private ClimateSettings(Precipitation precipitation, float f, TemperatureModifier temperatureModifier, float g) {
            this.precipitation = precipitation;
            this.temperature = f;
            this.temperatureModifier = temperatureModifier;
            this.downfall = g;
        }
    }

    public static class ClimateParameters {
        public static final Codec<ClimateParameters> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(Codec.floatRange(-2.0F, 2.0F).fieldOf("temperature").forGetter((climateParameters) -> {
                return climateParameters.temperature;
            }), Codec.floatRange(-2.0F, 2.0F).fieldOf("humidity").forGetter((climateParameters) -> {
                return climateParameters.humidity;
            }), Codec.floatRange(-2.0F, 2.0F).fieldOf("altitude").forGetter((climateParameters) -> {
                return climateParameters.altitude;
            }), Codec.floatRange(-2.0F, 2.0F).fieldOf("weirdness").forGetter((climateParameters) -> {
                return climateParameters.weirdness;
            }), Codec.floatRange(0.0F, 1.0F).fieldOf("offset").forGetter((climateParameters) -> {
                return climateParameters.offset;
            })).apply(instance, (Function5)(ClimateParameters::new));
        });
        private final float temperature;
        private final float humidity;
        private final float altitude;
        private final float weirdness;
        private final float offset;

        public ClimateParameters(float f, float g, float h, float i, float j) {
            this.temperature = f;
            this.humidity = g;
            this.altitude = h;
            this.weirdness = i;
            this.offset = j;
        }

        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                ClimateParameters climateParameters = (ClimateParameters)object;
                if (Float.compare(climateParameters.temperature, this.temperature) != 0) {
                    return false;
                } else if (Float.compare(climateParameters.humidity, this.humidity) != 0) {
                    return false;
                } else if (Float.compare(climateParameters.altitude, this.altitude) != 0) {
                    return false;
                } else {
                    return Float.compare(climateParameters.weirdness, this.weirdness) == 0;
                }
            } else {
                return false;
            }
        }

        public int hashCode() {
            int i = this.temperature != 0.0F ? Float.floatToIntBits(this.temperature) : 0;
            i = 31 * i + (this.humidity != 0.0F ? Float.floatToIntBits(this.humidity) : 0);
            i = 31 * i + (this.altitude != 0.0F ? Float.floatToIntBits(this.altitude) : 0);
            i = 31 * i + (this.weirdness != 0.0F ? Float.floatToIntBits(this.weirdness) : 0);
            return i;
        }

        public float fitness(ClimateParameters climateParameters) {
            return (this.temperature - climateParameters.temperature) * (this.temperature - climateParameters.temperature) + (this.humidity - climateParameters.humidity) * (this.humidity - climateParameters.humidity) + (this.altitude - climateParameters.altitude) * (this.altitude - climateParameters.altitude) + (this.weirdness - climateParameters.weirdness) * (this.weirdness - climateParameters.weirdness) + (this.offset - climateParameters.offset) * (this.offset - climateParameters.offset);
        }
    }

    public static class BiomeBuilder {
        @Nullable
        private Precipitation precipitation;
        @Nullable
        private BiomeCategory biomeCategory;
        @Nullable
        private Float depth;
        @Nullable
        private Float scale;
        @Nullable
        private Float temperature;
        private TemperatureModifier temperatureModifier;
        @Nullable
        private Float downfall;
        @Nullable
        private String parent;
        @Nullable
        private BiomeSpecialEffects specialEffects;
        @Nullable
        private MobSpawnSettings mobSpawnSettings;
        @Nullable
        private BiomeGenerationSettings generationSettings;

        public BiomeBuilder() {
            this.temperatureModifier = Biome.TemperatureModifier.NONE;
        }

        public BiomeBuilder precipitation(Precipitation precipitation) {
            this.precipitation = precipitation;
            return this;
        }

        public BiomeBuilder biomeCategory(BiomeCategory biomeCategory) {
            this.biomeCategory = biomeCategory;
            return this;
        }

        public BiomeBuilder depth(float f) {
            this.depth = f;
            return this;
        }

        public BiomeBuilder scale(float f) {
            this.scale = f;
            return this;
        }

        public BiomeBuilder temperature(float f) {
            this.temperature = f;
            return this;
        }

        public BiomeBuilder downfall(float f) {
            this.downfall = f;
            return this;
        }

        public BiomeBuilder parent(@Nullable String string) {
            this.parent = string;
            return this;
        }

        public BiomeBuilder specialEffects(BiomeSpecialEffects biomeSpecialEffects) {
            this.specialEffects = biomeSpecialEffects;
            return this;
        }

        public BiomeBuilder mobSpawnSettings(MobSpawnSettings mobSpawnSettings) {
            this.mobSpawnSettings = mobSpawnSettings;
            return this;
        }

        public BiomeBuilder generationSettings(BiomeGenerationSettings biomeGenerationSettings) {
            this.generationSettings = biomeGenerationSettings;
            return this;
        }

        public BiomeBuilder temperatureAdjustment(TemperatureModifier temperatureModifier) {
            this.temperatureModifier = temperatureModifier;
            return this;
        }

        public Biome build() {
            if (this.precipitation != null && this.biomeCategory != null && this.depth != null && this.scale != null && this.temperature != null && this.downfall != null && this.specialEffects != null && this.mobSpawnSettings != null && this.generationSettings != null) {
                return new Biome(new ClimateSettings(this.precipitation, this.temperature, this.temperatureModifier, this.downfall), this.biomeCategory, this.depth, this.scale, this.specialEffects, this.generationSettings, this.mobSpawnSettings, Optional.ofNullable(this.parent));
            } else {
                throw new IllegalStateException("You are missing parameters to build a proper biome\n" + this);
            }
        }

        public String toString() {
            return "BiomeBuilder{\nprecipitation=" + this.precipitation + ",\nbiomeCategory=" + this.biomeCategory + ",\ndepth=" + this.depth + ",\nscale=" + this.scale + ",\ntemperature=" + this.temperature + ",\ntemperatureModifier=" + this.temperatureModifier + ",\ndownfall=" + this.downfall + ",\nspecialEffects=" + this.specialEffects + ",\nmobSpawnSettings=" + this.mobSpawnSettings + ",\ngenerationSettings=" + this.generationSettings + ",\nparent='" + this.parent + '\'' + "\n" + '}';
        }
    }

    public static enum TemperatureModifier implements StringRepresentable {
        NONE("none") {
            public float modifyTemperature(BlockPos blockPos, float f) {
                return f;
            }
        },
        FROZEN("frozen") {
            public float modifyTemperature(BlockPos blockPos, float f) {
                double d = Biome.FROZEN_TEMPERATURE_NOISE.getValue((double)blockPos.getX() * 0.05, (double)blockPos.getZ() * 0.05, false) * 7.0;
                double e = Biome.BIOME_INFO_NOISE.getValue((double)blockPos.getX() * 0.2, (double)blockPos.getZ() * 0.2, false);
                double g = d + e;
                if (g < 0.3) {
                    double h = Biome.BIOME_INFO_NOISE.getValue((double)blockPos.getX() * 0.09, (double)blockPos.getZ() * 0.09, false);
                    if (h < 0.8) {
                        return 0.2F;
                    }
                }

                return f;
            }
        };

        private final String name;
        public static final Codec<TemperatureModifier> CODEC = StringRepresentable.fromEnum(TemperatureModifier::values, TemperatureModifier::byName);
        private static final Map<String, TemperatureModifier> BY_NAME = (Map)Arrays.stream(values()).collect(Collectors.toMap(TemperatureModifier::getName, (temperatureModifier) -> {
            return temperatureModifier;
        }));

        public abstract float modifyTemperature(BlockPos var1, float var2);

        private TemperatureModifier(String string) {
            this.name = string;
        }

        public String getName() {
            return this.name;
        }

        public String getSerializedName() {
            return this.name;
        }

        public static TemperatureModifier byName(String string) {
            return (TemperatureModifier)BY_NAME.get(string);
        }
    }

    public static enum Precipitation implements StringRepresentable {
        NONE("none"),
        RAIN("rain"),
        SNOW("snow");

        public static final Codec<Precipitation> CODEC = StringRepresentable.fromEnum(Precipitation::values, Precipitation::byName);
        private static final Map<String, Precipitation> BY_NAME = (Map)Arrays.stream(values()).collect(Collectors.toMap(Precipitation::getName, (precipitation) -> {
            return precipitation;
        }));
        private final String name;

        private Precipitation(String string) {
            this.name = string;
        }

        public String getName() {
            return this.name;
        }

        public static Precipitation byName(String string) {
            return (Precipitation)BY_NAME.get(string);
        }

        public String getSerializedName() {
            return this.name;
        }
    }

    public static enum BiomeCategory implements StringRepresentable {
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
        NETHER("nether");

        public static final Codec<BiomeCategory> CODEC = StringRepresentable.fromEnum(BiomeCategory::values, BiomeCategory::byName);
        private static final Map<String, BiomeCategory> BY_NAME = (Map)Arrays.stream(values()).collect(Collectors.toMap(BiomeCategory::getName, (biomeCategory) -> {
            return biomeCategory;
        }));
        private final String name;

        private BiomeCategory(String string) {
            this.name = string;
        }

        public String getName() {
            return this.name;
        }

        public static BiomeCategory byName(String string) {
            return (BiomeCategory)BY_NAME.get(string);
        }

        public String getSerializedName() {
            return this.name;
        }
    }

    public static enum BiomeTempCategory {
        OCEAN("ocean"),
        COLD("cold"),
        MEDIUM("medium"),
        WARM("warm");

        private static final Map<String, BiomeTempCategory> BY_NAME = (Map)Arrays.stream(values()).collect(Collectors.toMap(BiomeTempCategory::getName, (biomeTempCategory) -> {
            return biomeTempCategory;
        }));
        private final String name;

        private BiomeTempCategory(String string) {
            this.name = string;
        }

        public String getName() {
            return this.name;
        }
    }
}

