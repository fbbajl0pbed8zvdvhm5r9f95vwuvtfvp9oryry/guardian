package net.minecraft.world.level.biome;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.datafixers.util.Function15;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.util.Function5;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.longs.Long2FloatLinkedOpenHashMap;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.IdMapper;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.WeighedRandom;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.carver.CarverConfiguration;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.surfacebuilders.ConfiguredSurfaceBuilder;
import net.minecraft.world.level.levelgen.surfacebuilders.SurfaceBuilder;
import net.minecraft.world.level.levelgen.surfacebuilders.SurfaceBuilderConfiguration;
import net.minecraft.world.level.levelgen.synth.PerlinSimplexNoise;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Biome {
    public static final Logger LOGGER = LogManager.getLogger();
    public static final Codec<Biome> CODEC = RecordCodecBuilder.create((instance) -> {
        RecordCodecBuilder var10001 = Biome.Precipitation.CODEC.fieldOf("precipitation").forGetter((biome) -> {
            return biome.precipitation;
        });
        RecordCodecBuilder var10002 = Biome.BiomeCategory.CODEC.fieldOf("category").forGetter((biome) -> {
            return biome.biomeCategory;
        });
        RecordCodecBuilder var10003 = Codec.FLOAT.fieldOf("depth").forGetter((biome) -> {
            return biome.depth;
        });
        RecordCodecBuilder var10004 = Codec.FLOAT.fieldOf("scale").forGetter((biome) -> {
            return biome.scale;
        });
        RecordCodecBuilder var10005 = Codec.FLOAT.fieldOf("temperature").forGetter((biome) -> {
            return biome.temperature;
        });
        RecordCodecBuilder var10006 = Codec.FLOAT.fieldOf("downfall").forGetter((biome) -> {
            return biome.downfall;
        });
        RecordCodecBuilder var10007 = BiomeSpecialEffects.CODEC.fieldOf("effects").forGetter((biome) -> {
            return biome.specialEffects;
        });
        RecordCodecBuilder var10008 = Codec.INT.fieldOf("sky_color").forGetter((biome) -> {
            return biome.skyColor;
        });
        RecordCodecBuilder var10009 = ConfiguredSurfaceBuilder.CODEC.fieldOf("surface_builder").forGetter((biome) -> {
            return biome.surfaceBuilder;
        });
        Codec var10010 = GenerationStep.Carving.CODEC;
        Codec var10011 = ConfiguredWorldCarver.CODEC.listOf();
        Logger var10013 = LOGGER;
        var10013.getClass();
        RecordCodecBuilder var1 = Codec.simpleMap(var10010, var10011.promotePartial(Util.prefix("Carver: ", var10013::error)), StringRepresentable.keys(GenerationStep.Carving.values())).fieldOf("carvers").forGetter((biome) -> {
            return biome.carvers;
        });
        var10011 = GenerationStep.Decoration.CODEC;
        Codec var10012 = ConfiguredFeature.CODEC.listOf();
        Logger var10014 = LOGGER;
        var10014.getClass();
        RecordCodecBuilder var2 = Codec.simpleMap(var10011, var10012.promotePartial(Util.prefix("Feature: ", var10014::error)), StringRepresentable.keys(GenerationStep.Decoration.values())).fieldOf("features").forGetter((biome) -> {
            return biome.features;
        });
        var10012 = ConfiguredStructureFeature.CODEC.listOf();
        var10014 = LOGGER;
        var10014.getClass();
        RecordCodecBuilder var3 = var10012.promotePartial(Util.prefix("Structure start: ", var10014::error)).fieldOf("starts").forGetter((biome) -> {
            return (List)biome.validFeatureStarts.values().stream().sorted(Comparator.comparing((configuredStructureFeature) -> {
                return Registry.STRUCTURE_FEATURE.getKey(configuredStructureFeature.feature);
            })).collect(Collectors.toList());
        });
        Codec var4 = MobCategory.CODEC;
        Codec var5 = Biome.SpawnerData.CODEC.listOf();
        Logger var10016 = LOGGER;
        var10016.getClass();
        return instance.group(var10001, var10002, var10003, var10004, var10005, var10006, var10007, var10008, var10009, var1, var2, var3, Codec.simpleMap(var4, var5.promotePartial(Util.prefix("Spawn data: ", var10016::error)), StringRepresentable.keys(MobCategory.values())).fieldOf("spawners").forGetter((biome) -> {
            return biome.spawners;
        }), Biome.ClimateParameters.CODEC.listOf().fieldOf("climate_parameters").forGetter((biome) -> {
            return biome.optimalParameters;
        }), Codec.STRING.optionalFieldOf("parent").forGetter((biome) -> {
            return Optional.ofNullable(biome.parent);
        })).apply(instance, (Function15)(Biome::new));
    });
    public static final Set<Biome> EXPLORABLE_BIOMES = Sets.newHashSet();
    public static final IdMapper<Biome> MUTATED_BIOMES = new IdMapper();
    protected static final PerlinSimplexNoise TEMPERATURE_NOISE = new PerlinSimplexNoise(new WorldgenRandom(1234L), ImmutableList.of(0));
    public static final PerlinSimplexNoise BIOME_INFO_NOISE = new PerlinSimplexNoise(new WorldgenRandom(2345L), ImmutableList.of(0));
    @Nullable
    protected String descriptionId;
    protected final float depth;
    protected final float scale;
    protected final float temperature;
    protected final float downfall;
    private final int skyColor;
    @Nullable
    protected final String parent;
    protected final ConfiguredSurfaceBuilder<?> surfaceBuilder;
    protected final BiomeCategory biomeCategory;
    protected final Precipitation precipitation;
    protected final BiomeSpecialEffects specialEffects;
    protected final Map<GenerationStep.Carving, List<ConfiguredWorldCarver<?>>> carvers;
    protected final Map<GenerationStep.Decoration, List<ConfiguredFeature<?, ?>>> features;
    protected final List<ConfiguredFeature<?, ?>> flowerFeatures = Lists.newArrayList();
    private final Map<StructureFeature<?>, ConfiguredStructureFeature<?, ?>> validFeatureStarts;
    private final Map<MobCategory, List<SpawnerData>> spawners;
    private final Map<EntityType<?>, MobSpawnCost> mobSpawnCosts = Maps.newHashMap();
    private final List<ClimateParameters> optimalParameters;
    private final ThreadLocal<Long2FloatLinkedOpenHashMap> temperatureCache = ThreadLocal.withInitial(() -> {
        return (Long2FloatLinkedOpenHashMap)Util.make(() -> {
            Long2FloatLinkedOpenHashMap long2FloatLinkedOpenHashMap = new Long2FloatLinkedOpenHashMap(1024, 0.25F) {
                protected void rehash(int i) {
                }
            };
            long2FloatLinkedOpenHashMap.defaultReturnValue(Float.NaN);
            return long2FloatLinkedOpenHashMap;
        });
    });

    @Nullable
    public static Biome getMutatedVariant(Biome biome) {
        return (Biome)MUTATED_BIOMES.byId(Registry.BIOME.getId(biome));
    }

    public static <C extends CarverConfiguration> ConfiguredWorldCarver<C> makeCarver(WorldCarver<C> worldCarver, C carverConfiguration) {
        return new ConfiguredWorldCarver(worldCarver, carverConfiguration);
    }

    protected Biome(BiomeBuilder biomeBuilder) {
        if (biomeBuilder.surfaceBuilder != null && biomeBuilder.precipitation != null && biomeBuilder.biomeCategory != null && biomeBuilder.depth != null && biomeBuilder.scale != null && biomeBuilder.temperature != null && biomeBuilder.downfall != null && biomeBuilder.specialEffects != null) {
            this.surfaceBuilder = biomeBuilder.surfaceBuilder;
            this.precipitation = biomeBuilder.precipitation;
            this.biomeCategory = biomeBuilder.biomeCategory;
            this.depth = biomeBuilder.depth;
            this.scale = biomeBuilder.scale;
            this.temperature = biomeBuilder.temperature;
            this.downfall = biomeBuilder.downfall;
            this.skyColor = this.calculateSkyColor();
            this.parent = biomeBuilder.parent;
            this.optimalParameters = (List)(biomeBuilder.optimalParameters != null ? biomeBuilder.optimalParameters : ImmutableList.of());
            this.specialEffects = biomeBuilder.specialEffects;
            this.carvers = Maps.newHashMap();
            this.validFeatureStarts = Maps.newHashMap();
            this.features = Maps.newHashMap();
            GenerationStep.Decoration[] var2 = GenerationStep.Decoration.values();
            int var3 = var2.length;

            int var4;
            for(var4 = 0; var4 < var3; ++var4) {
                GenerationStep.Decoration decoration = var2[var4];
                this.features.put(decoration, Lists.newArrayList());
            }

            this.spawners = Maps.newHashMap();
            MobCategory[] var6 = MobCategory.values();
            var3 = var6.length;

            for(var4 = 0; var4 < var3; ++var4) {
                MobCategory mobCategory = var6[var4];
                this.spawners.put(mobCategory, Lists.newArrayList());
            }

        } else {
            throw new IllegalStateException("You are missing parameters to build a proper biome for " + this.getClass().getSimpleName() + "\n" + biomeBuilder);
        }
    }

    private Biome(Precipitation precipitation, BiomeCategory biomeCategory, float f, float g, float h, float i, BiomeSpecialEffects biomeSpecialEffects, int j, ConfiguredSurfaceBuilder<?> configuredSurfaceBuilder, Map<GenerationStep.Carving, List<ConfiguredWorldCarver<?>>> map, Map<GenerationStep.Decoration, List<ConfiguredFeature<?, ?>>> map2, List<ConfiguredStructureFeature<?, ?>> list, Map<MobCategory, List<SpawnerData>> map3, List<ClimateParameters> list2, Optional<String> optional) {
        this.precipitation = precipitation;
        this.biomeCategory = biomeCategory;
        this.depth = f;
        this.scale = g;
        this.temperature = h;
        this.downfall = i;
        this.specialEffects = biomeSpecialEffects;
        this.skyColor = j;
        this.surfaceBuilder = configuredSurfaceBuilder;
        this.carvers = map;
        this.features = map2;
        this.validFeatureStarts = (Map)list.stream().collect(Collectors.toMap((configuredStructureFeature) -> {
            return configuredStructureFeature.feature;
        }, Function.identity()));
        this.spawners = map3;
        this.optimalParameters = list2;
        this.parent = (String)optional.orElse((Object)null);
        Stream var10000 = map2.values().stream().flatMap(Collection::stream).filter((configuredFeature) -> {
            return configuredFeature.feature == Feature.DECORATED_FLOWER;
        });
        List var10001 = this.flowerFeatures;
        var10000.forEach(var10001::add);
    }

    public boolean isMutated() {
        return this.parent != null;
    }

    private int calculateSkyColor() {
        float f = this.temperature;
        f /= 3.0F;
        f = Mth.clamp(f, -1.0F, 1.0F);
        return Mth.hsvToRgb(0.62222224F - f * 0.05F, 0.5F + f * 0.1F, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    public int getSkyColor() {
        return this.skyColor;
    }

    protected void addSpawn(MobCategory mobCategory, SpawnerData spawnerData) {
        ((List)this.spawners.get(mobCategory)).add(spawnerData);
    }

    protected void addMobCharge(EntityType<?> entityType, double d, double e) {
        this.mobSpawnCosts.put(entityType, new MobSpawnCost(e, d));
    }

    public List<SpawnerData> getMobs(MobCategory mobCategory) {
        return (List)this.spawners.get(mobCategory);
    }

    @Nullable
    public MobSpawnCost getMobSpawnCost(EntityType<?> entityType) {
        return (MobSpawnCost)this.mobSpawnCosts.get(entityType);
    }

    public Precipitation getPrecipitation() {
        return this.precipitation;
    }

    public boolean isHumid() {
        return this.getDownfall() > 0.85F;
    }

    public float getCreatureProbability() {
        return 0.1F;
    }

    protected float getTemperatureNoCache(BlockPos blockPos) {
        if (blockPos.getY() > 64) {
            float f = (float)(TEMPERATURE_NOISE.getValue((double)((float)blockPos.getX() / 8.0F), (double)((float)blockPos.getZ() / 8.0F), false) * 4.0);
            return this.getTemperature() - (f + (float)blockPos.getY() - 64.0F) * 0.05F / 30.0F;
        } else {
            return this.getTemperature();
        }
    }

    public final float getTemperature(BlockPos blockPos) {
        long l = blockPos.asLong();
        Long2FloatLinkedOpenHashMap long2FloatLinkedOpenHashMap = (Long2FloatLinkedOpenHashMap)this.temperatureCache.get();
        float f = long2FloatLinkedOpenHashMap.get(l);
        if (!Float.isNaN(f)) {
            return f;
        } else {
            float g = this.getTemperatureNoCache(blockPos);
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

    public void addFeature(GenerationStep.Decoration decoration, ConfiguredFeature<?, ?> configuredFeature) {
        if (configuredFeature.feature == Feature.DECORATED_FLOWER) {
            this.flowerFeatures.add(configuredFeature);
        }

        ((List)this.features.get(decoration)).add(configuredFeature);
    }

    public <C extends CarverConfiguration> void addCarver(GenerationStep.Carving carving, ConfiguredWorldCarver<C> configuredWorldCarver) {
        ((List)this.carvers.computeIfAbsent(carving, (carvingx) -> {
            return Lists.newArrayList();
        })).add(configuredWorldCarver);
    }

    public List<ConfiguredWorldCarver<?>> getCarvers(GenerationStep.Carving carving) {
        return (List)this.carvers.computeIfAbsent(carving, (carvingx) -> {
            return Lists.newArrayList();
        });
    }

    public void addStructureStart(ConfiguredStructureFeature<?, ?> configuredStructureFeature) {
        this.validFeatureStarts.put(configuredStructureFeature.feature, configuredStructureFeature);
    }

    public boolean isValidStart(StructureFeature<?> structureFeature) {
        return this.validFeatureStarts.containsKey(structureFeature);
    }

    public Iterable<ConfiguredStructureFeature<?, ?>> structures() {
        return this.validFeatureStarts.values();
    }

    public ConfiguredStructureFeature<?, ?> withBiomeConfig(ConfiguredStructureFeature<?, ?> configuredStructureFeature) {
        return (ConfiguredStructureFeature)this.validFeatureStarts.getOrDefault(configuredStructureFeature.feature, configuredStructureFeature);
    }

    public List<ConfiguredFeature<?, ?>> getFlowerFeatures() {
        return this.flowerFeatures;
    }

    public List<ConfiguredFeature<?, ?>> getFeaturesForStep(GenerationStep.Decoration decoration) {
        return (List)this.features.get(decoration);
    }

    public void generate(GenerationStep.Decoration decoration, StructureFeatureManager structureFeatureManager, ChunkGenerator chunkGenerator, WorldGenLevel worldGenLevel, long l, WorldgenRandom worldgenRandom, BlockPos blockPos) {
        int i = 0;
        Iterator var10;
        if (structureFeatureManager.shouldGenerateFeatures()) {
            var10 = Registry.STRUCTURE_FEATURE.iterator();

            while(var10.hasNext()) {
                StructureFeature<?> structureFeature = (StructureFeature)var10.next();
                if (structureFeature.step() == decoration) {
                    worldgenRandom.setFeatureSeed(l, i, decoration.ordinal());
                    int j = blockPos.getX() >> 4;
                    int k = blockPos.getZ() >> 4;
                    int m = j << 4;
                    int n = k << 4;

                    try {
                        structureFeatureManager.startsForFeature(SectionPos.of(blockPos), structureFeature).forEach((structureStart) -> {
                            structureStart.placeInChunk(worldGenLevel, structureFeatureManager, chunkGenerator, worldgenRandom, new BoundingBox(m, n, m + 15, n + 15), new ChunkPos(j, k));
                        });
                    } catch (Exception var19) {
                        CrashReport crashReport = CrashReport.forThrowable(var19, "Feature placement");
                        crashReport.addCategory("Feature").setDetail("Id", (Object)Registry.STRUCTURE_FEATURE.getKey(structureFeature)).setDetail("Description", () -> {
                            return structureFeature.toString();
                        });
                        throw new ReportedException(crashReport);
                    }

                    ++i;
                }
            }
        }

        for(var10 = ((List)this.features.get(decoration)).iterator(); var10.hasNext(); ++i) {
            ConfiguredFeature<?, ?> configuredFeature = (ConfiguredFeature)var10.next();
            worldgenRandom.setFeatureSeed(l, i, decoration.ordinal());

            try {
                configuredFeature.place(worldGenLevel, structureFeatureManager, chunkGenerator, worldgenRandom, blockPos);
            } catch (Exception var18) {
                CrashReport crashReport2 = CrashReport.forThrowable(var18, "Feature placement");
                crashReport2.addCategory("Feature").setDetail("Id", (Object)Registry.FEATURE.getKey(configuredFeature.feature)).setDetail("Config", (Object)configuredFeature.config).setDetail("Description", () -> {
                    return configuredFeature.feature.toString();
                });
                throw new ReportedException(crashReport2);
            }
        }

    }

    @Environment(EnvType.CLIENT)
    public int getFogColor() {
        return this.specialEffects.getFogColor();
    }

    @Environment(EnvType.CLIENT)
    public int getGrassColor(double d, double e) {
        double f = (double)Mth.clamp(this.getTemperature(), 0.0F, 1.0F);
        double g = (double)Mth.clamp(this.getDownfall(), 0.0F, 1.0F);
        return GrassColor.get(f, g);
    }

    @Environment(EnvType.CLIENT)
    public int getFoliageColor() {
        double d = (double)Mth.clamp(this.getTemperature(), 0.0F, 1.0F);
        double e = (double)Mth.clamp(this.getDownfall(), 0.0F, 1.0F);
        return FoliageColor.get(d, e);
    }

    public void buildSurfaceAt(Random random, ChunkAccess chunkAccess, int i, int j, int k, double d, BlockState blockState, BlockState blockState2, int l, long m) {
        this.surfaceBuilder.initNoise(m);
        this.surfaceBuilder.apply(random, chunkAccess, this, i, j, k, d, blockState, blockState2, l, m);
    }

    public BiomeTempCategory getTemperatureCategory() {
        if (this.biomeCategory == Biome.BiomeCategory.OCEAN) {
            return Biome.BiomeTempCategory.OCEAN;
        } else if ((double)this.getTemperature() < 0.2) {
            return Biome.BiomeTempCategory.COLD;
        } else {
            return (double)this.getTemperature() < 1.0 ? Biome.BiomeTempCategory.MEDIUM : Biome.BiomeTempCategory.WARM;
        }
    }

    public final float getDepth() {
        return this.depth;
    }

    public final float getDownfall() {
        return this.downfall;
    }

    @Environment(EnvType.CLIENT)
    public Component getName() {
        return new TranslatableComponent(this.getDescriptionId());
    }

    public String getDescriptionId() {
        if (this.descriptionId == null) {
            this.descriptionId = Util.makeDescriptionId("biome", Registry.BIOME.getKey(this));
        }

        return this.descriptionId;
    }

    public final float getScale() {
        return this.scale;
    }

    public final float getTemperature() {
        return this.temperature;
    }

    public BiomeSpecialEffects getSpecialEffects() {
        return this.specialEffects;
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

    public final BiomeCategory getBiomeCategory() {
        return this.biomeCategory;
    }

    public ConfiguredSurfaceBuilder<?> getSurfaceBuilder() {
        return this.surfaceBuilder;
    }

    public SurfaceBuilderConfiguration getSurfaceBuilderConfig() {
        return this.surfaceBuilder.getSurfaceBuilderConfiguration();
    }

    public Stream<ClimateParameters> optimalParameters() {
        return this.optimalParameters.stream();
    }

    @Nullable
    public String getParent() {
        return this.parent;
    }

    public static class ClimateParameters {
        public static final Codec<ClimateParameters> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(Codec.FLOAT.fieldOf("temperature").forGetter((climateParameters) -> {
                return climateParameters.temperature;
            }), Codec.FLOAT.fieldOf("humidity").forGetter((climateParameters) -> {
                return climateParameters.humidity;
            }), Codec.FLOAT.fieldOf("altitude").forGetter((climateParameters) -> {
                return climateParameters.altitude;
            }), Codec.FLOAT.fieldOf("weirdness").forGetter((climateParameters) -> {
                return climateParameters.weirdness;
            }), Codec.FLOAT.fieldOf("offset").forGetter((climateParameters) -> {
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
        private ConfiguredSurfaceBuilder<?> surfaceBuilder;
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
        @Nullable
        private Float downfall;
        @Nullable
        private String parent;
        @Nullable
        private List<ClimateParameters> optimalParameters;
        @Nullable
        private BiomeSpecialEffects specialEffects;

        public <SC extends SurfaceBuilderConfiguration> BiomeBuilder surfaceBuilder(SurfaceBuilder<SC> surfaceBuilder, SC surfaceBuilderConfiguration) {
            this.surfaceBuilder = new ConfiguredSurfaceBuilder(surfaceBuilder, surfaceBuilderConfiguration);
            return this;
        }

        public BiomeBuilder surfaceBuilder(ConfiguredSurfaceBuilder<?> configuredSurfaceBuilder) {
            this.surfaceBuilder = configuredSurfaceBuilder;
            return this;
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

        public BiomeBuilder optimalParameters(List<ClimateParameters> list) {
            this.optimalParameters = list;
            return this;
        }

        public BiomeBuilder specialEffects(BiomeSpecialEffects biomeSpecialEffects) {
            this.specialEffects = biomeSpecialEffects;
            return this;
        }

        public String toString() {
            return "BiomeBuilder{\nsurfaceBuilder=" + this.surfaceBuilder + ",\nprecipitation=" + this.precipitation + ",\nbiomeCategory=" + this.biomeCategory + ",\ndepth=" + this.depth + ",\nscale=" + this.scale + ",\ntemperature=" + this.temperature + ",\ndownfall=" + this.downfall + ",\nspecialEffects=" + this.specialEffects + ",\nparent='" + this.parent + '\'' + "\n" + '}';
        }
    }

    public static class SpawnerData extends WeighedRandom.WeighedRandomItem {
        public static final Codec<SpawnerData> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(Registry.ENTITY_TYPE.fieldOf("type").forGetter((spawnerData) -> {
                return spawnerData.type;
            }), Codec.INT.fieldOf("weight").forGetter((spawnerData) -> {
                return spawnerData.weight;
            }), Codec.INT.fieldOf("minCount").forGetter((spawnerData) -> {
                return spawnerData.minCount;
            }), Codec.INT.fieldOf("maxCount").forGetter((spawnerData) -> {
                return spawnerData.maxCount;
            })).apply(instance, (Function4)(SpawnerData::new));
        });
        public final EntityType<?> type;
        public final int minCount;
        public final int maxCount;

        public SpawnerData(EntityType<?> entityType, int i, int j, int k) {
            super(i);
            this.type = entityType.getCategory() == MobCategory.MISC ? EntityType.PIG : entityType;
            this.minCount = j;
            this.maxCount = k;
        }

        public String toString() {
            return EntityType.getKey(this.type) + "*(" + this.minCount + "-" + this.maxCount + "):" + this.weight;
        }
    }

    public static class MobSpawnCost {
        private final double energyBudget;
        private final double charge;

        public MobSpawnCost(double d, double e) {
            this.energyBudget = d;
            this.charge = e;
        }

        public double getEnergyBudget() {
            return this.energyBudget;
        }

        public double getCharge() {
            return this.charge;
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

