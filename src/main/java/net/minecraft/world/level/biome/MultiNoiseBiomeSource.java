package net.minecraft.world.level.biome;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Function9;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import java.text.DecimalFormat;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.RegistryLookupCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.NoiseSampler;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public class MultiNoiseBiomeSource extends BiomeSource {
    private static final NoiseParameters DEFAULT_NOISE_PARAMETERS = new NoiseParameters(-7, ImmutableList.of(1.0, 1.0));
    public static final MapCodec<MultiNoiseBiomeSource> DIRECT_CODEC = RecordCodecBuilder.mapCodec((instance) -> {
        return instance.group(Codec.LONG.fieldOf("seed").forGetter((multiNoiseBiomeSource) -> {
            return multiNoiseBiomeSource.seed;
        }), RecordCodecBuilder.create((instancex) -> {
            return instancex.group(Climate.ParameterPoint.CODEC.fieldOf("parameters").forGetter(Pair::getFirst), Biome.CODEC.fieldOf("biome").forGetter(Pair::getSecond)).apply(instancex, (BiFunction)(Pair::of));
        }).listOf().xmap(Climate.ParameterList::new, Climate.ParameterList::biomes).fieldOf("biomes").forGetter((multiNoiseBiomeSource) -> {
            return multiNoiseBiomeSource.parameters;
        }), MultiNoiseBiomeSource.NoiseParameters.CODEC.fieldOf("temperature_noise").forGetter((multiNoiseBiomeSource) -> {
            return multiNoiseBiomeSource.temperatureParams;
        }), MultiNoiseBiomeSource.NoiseParameters.CODEC.fieldOf("humidity_noise").forGetter((multiNoiseBiomeSource) -> {
            return multiNoiseBiomeSource.humidityParams;
        }), MultiNoiseBiomeSource.NoiseParameters.CODEC.fieldOf("continentalness_noise").forGetter((multiNoiseBiomeSource) -> {
            return multiNoiseBiomeSource.continentalnessParams;
        }), MultiNoiseBiomeSource.NoiseParameters.CODEC.fieldOf("erosion_noise").forGetter((multiNoiseBiomeSource) -> {
            return multiNoiseBiomeSource.erosionParams;
        }), MultiNoiseBiomeSource.NoiseParameters.CODEC.fieldOf("weirdness_noise").forGetter((multiNoiseBiomeSource) -> {
            return multiNoiseBiomeSource.weirdnessParams;
        }), Codec.INT.fieldOf("min_quart_y").forGetter((multiNoiseBiomeSource) -> {
            return multiNoiseBiomeSource.minQuartY;
        }), Codec.INT.fieldOf("max_quart_y").forGetter((multiNoiseBiomeSource) -> {
            return multiNoiseBiomeSource.maxQuartY;
        })).apply(instance, (Function9)(MultiNoiseBiomeSource::new));
    });
    public static final Codec<MultiNoiseBiomeSource> CODEC;
    private final NoiseParameters temperatureParams;
    private final NoiseParameters humidityParams;
    private final NoiseParameters continentalnessParams;
    private final NoiseParameters erosionParams;
    private final NoiseParameters weirdnessParams;
    private final NormalNoise temperatureNoise;
    private final NormalNoise humidityNoise;
    private final NormalNoise continentalnessNoise;
    private final NormalNoise erosionNoise;
    private final NormalNoise weirdnessNoise;
    private final NormalNoise offsetNoise;
    private final TerrainShaper shaper;
    private final Climate.ParameterList<Biome> parameters;
    private final boolean useY;
    private final int minQuartY;
    private final int maxQuartY;
    private final long seed;
    private final Optional<Pair<Registry<Biome>, Preset>> preset;

    public MultiNoiseBiomeSource(long l, Climate.ParameterList parameterList, Optional<Pair<Registry<Biome>, Preset>> optional) {
        this(l, parameterList, DEFAULT_NOISE_PARAMETERS, DEFAULT_NOISE_PARAMETERS, DEFAULT_NOISE_PARAMETERS, DEFAULT_NOISE_PARAMETERS, DEFAULT_NOISE_PARAMETERS, 0, 32, false, optional);
    }

    private MultiNoiseBiomeSource(long l, Climate.ParameterList parameterList, NoiseParameters noiseParameters, NoiseParameters noiseParameters2, NoiseParameters noiseParameters3, NoiseParameters noiseParameters4, NoiseParameters noiseParameters5, int i, int j) {
        this(l, parameterList, noiseParameters, noiseParameters2, noiseParameters3, noiseParameters4, noiseParameters5, i, j, false, Optional.empty());
    }

    public MultiNoiseBiomeSource(long l, Climate.ParameterList<Biome> parameterList, NoiseParameters noiseParameters, NoiseParameters noiseParameters2, NoiseParameters noiseParameters3, NoiseParameters noiseParameters4, NoiseParameters noiseParameters5, int i, int j, boolean bl, Optional<Pair<Registry<Biome>, Preset>> optional) {
        super(parameterList.biomes().stream().map(Pair::getSecond));
        this.shaper = new TerrainShaper();
        this.seed = l;
        this.erosionParams = noiseParameters4;
        this.preset = optional;
        this.temperatureParams = noiseParameters;
        this.humidityParams = noiseParameters2;
        this.continentalnessParams = noiseParameters3;
        this.weirdnessParams = noiseParameters5;
        this.temperatureNoise = NormalNoise.create(new WorldgenRandom(l), noiseParameters.firstOctave(), (DoubleList)noiseParameters.amplitudes());
        this.humidityNoise = NormalNoise.create(new WorldgenRandom(l + 1L), noiseParameters2.firstOctave(), (DoubleList)noiseParameters2.amplitudes());
        this.continentalnessNoise = NormalNoise.create(new WorldgenRandom(l + 2L), noiseParameters3.firstOctave(), (DoubleList)noiseParameters3.amplitudes());
        this.erosionNoise = NormalNoise.create(new WorldgenRandom(l + 3L), noiseParameters4.firstOctave(), (DoubleList)noiseParameters4.amplitudes());
        this.weirdnessNoise = NormalNoise.create(new WorldgenRandom(l + 4L), noiseParameters5.firstOctave(), (DoubleList)noiseParameters5.amplitudes());
        this.offsetNoise = NormalNoise.create(new WorldgenRandom(l + 5L), -3, (double[])(1.0, 1.0, 1.0, 0.0));
        this.parameters = parameterList;
        this.useY = bl;
        this.minQuartY = i;
        this.maxQuartY = j;
    }

    public static MultiNoiseBiomeSource overworld(Registry<Biome> registry, long l) {
        ImmutableList<Pair<Climate.ParameterPoint, Supplier<Biome>>> immutableList = parameters(registry);
        NoiseParameters noiseParameters = new NoiseParameters(-9, new double[]{1.5, 0.0, 1.0, 0.0, 0.0, 0.0});
        NoiseParameters noiseParameters2 = new NoiseParameters(-7, new double[]{1.0, 1.0, 0.0, 0.0, 0.0, 0.0});
        NoiseParameters noiseParameters3 = new NoiseParameters(-9, new double[]{1.0, 1.0, 2.0, 2.0, 2.0, 1.0, 1.0, 1.0, 1.0});
        NoiseParameters noiseParameters4 = new NoiseParameters(-9, new double[]{1.0, 1.0, 0.0, 1.0, 1.0});
        NoiseParameters noiseParameters5 = new NoiseParameters(-7, new double[]{1.0, 2.0, 1.0, 0.0, 0.0, 0.0});
        return new MultiNoiseBiomeSource(l, new Climate.ParameterList(immutableList), noiseParameters, noiseParameters2, noiseParameters3, noiseParameters4, noiseParameters5, -16, 48, false, Optional.empty());
    }

    protected Codec<? extends BiomeSource> codec() {
        return CODEC;
    }

    public BiomeSource withSeed(long l) {
        return new MultiNoiseBiomeSource(l, this.parameters, this.temperatureParams, this.humidityParams, this.continentalnessParams, this.erosionParams, this.weirdnessParams, this.minQuartY, this.maxQuartY, this.useY, this.preset);
    }

    private Optional<PresetInstance> preset() {
        return this.preset.map((pair) -> {
            return new PresetInstance((Preset)pair.getSecond(), (Registry)pair.getFirst(), this.seed);
        });
    }

    public boolean stable(long l) {
        return this.seed == l && this.preset.isPresent() && Objects.equals(((Pair)this.preset.get()).getSecond(), MultiNoiseBiomeSource.Preset.NETHER);
    }

    public Biome getNoiseBiome(int i, int j, int k) {
        double d = (double)i + this.getOffset(i, 0, k);
        double e = (double)j + this.getOffset(j, k, i);
        double f = (double)k + this.getOffset(k, i, 0);
        float g = (float)this.getContinentalness(d, 0.0, f);
        float h = (float)this.getErosion(d, 0.0, f);
        float l = (float)this.getWeirdness(d, 0.0, f);
        double m = (double)this.shaper.offset(this.shaper.makePoint(g, h, l));
        double n = 1.0;
        double o = -0.51875;
        double p = NoiseSampler.computeDimensionDensity(1.0, -0.51875, (double)(j * 4)) + m;
        Climate.TargetPoint targetPoint = Climate.target((float)this.getTemperature(d, e, f), (float)this.getHumidity(d, e, f), g, h, (float)p, l);
        return (Biome)this.parameters.findBiome(targetPoint, () -> {
            return net.minecraft.data.worldgen.biome.Biomes.THE_VOID;
        });
    }

    public BiomeSource.TerrainShape getTerrainShape(int i, int j) {
        double d = (double)i + this.getOffset(i, 0, j);
        double e = (double)j + this.getOffset(j, i, 0);
        float f = (float)this.getContinentalness(d, 0.0, e);
        float g = (float)this.getWeirdness(d, 0.0, e);
        float h = (float)this.getErosion(d, 0.0, e);
        TerrainShaper.Point point = this.shaper.makePoint(f, h, g);
        boolean bl = TerrainShaper.isNearWater(f, g);
        return new BiomeSource.TerrainShape((double)this.shaper.offset(point), (double)this.shaper.factor(point), bl, this.shaper.peaks(point));
    }

    public double getOffset(int i, int j, int k) {
        return this.offsetNoise.getValue((double)i, (double)j, (double)k) * 4.0;
    }

    public double getTemperature(double d, double e, double f) {
        return this.temperatureNoise.getValue(d, e, f);
    }

    public double getHumidity(double d, double e, double f) {
        return this.humidityNoise.getValue(d, e, f);
    }

    public double getContinentalness(double d, double e, double f) {
        double h;
        if (SharedConstants.DEBUG_GENERATE_SQUARE_TERRAIN_WITHOUT_NOISE) {
            if (SharedConstants.debugVoidTerrain((int)d * 4, (int)f * 4)) {
                return -1.0;
            } else {
                h = Mth.frac(d / 2048.0) * 2.0 - 1.0;
                return h * h * (double)(h < 0.0 ? -1 : 1);
            }
        } else if (SharedConstants.DEBUG_GENERATE_STRIPED_TERRAIN_WITHOUT_NOISE) {
            h = d * 0.005;
            return Math.sin(h + 0.5 * Math.sin(h));
        } else {
            return this.continentalnessNoise.getValue(d, e, f);
        }
    }

    public double getErosion(double d, double e, double f) {
        double h;
        if (SharedConstants.DEBUG_GENERATE_SQUARE_TERRAIN_WITHOUT_NOISE) {
            if (SharedConstants.debugVoidTerrain((int)d * 4, (int)f * 4)) {
                return -1.0;
            } else {
                h = Mth.frac(f / 256.0) * 2.0 - 1.0;
                return h * h * (double)(h < 0.0 ? -1 : 1);
            }
        } else if (SharedConstants.DEBUG_GENERATE_STRIPED_TERRAIN_WITHOUT_NOISE) {
            h = f * 0.005;
            return Math.sin(h + 0.5 * Math.sin(h));
        } else {
            return this.erosionNoise.getValue(d, e, f);
        }
    }

    public double getWeirdness(double d, double e, double f) {
        return this.weirdnessNoise.getValue(d, e, f);
    }

    public static ImmutableList<Pair<Climate.ParameterPoint, Supplier<Biome>>> parameters(Registry<Biome> registry) {
        ImmutableList.Builder<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> builder = ImmutableList.builder();
        (new OverworldBiomeBuilder()).addBiomes(builder);
        return (ImmutableList)builder.build().stream().map((pair) -> {
            return pair.mapSecond((resourceKey) -> {
                return () -> {
                    return (Biome)registry.getOrThrow(resourceKey);
                };
            });
        }).collect(ImmutableList.toImmutableList());
    }

    public void addMultinoiseDebugInfo(List<String> list, BlockPos blockPos) {
        int i = QuartPos.fromBlock(blockPos.getX());
        int j = QuartPos.fromBlock(blockPos.getY());
        int k = QuartPos.fromBlock(blockPos.getZ());
        double d = this.getContinentalness((double)i, 0.0, (double)k);
        double e = this.getErosion((double)i, 0.0, (double)k);
        double f = this.getTemperature((double)i, (double)j, (double)k);
        double g = this.getHumidity((double)i, (double)j, (double)k);
        double h = this.getWeirdness((double)i, 0.0, (double)k);
        double l = (double)TerrainShaper.peaksAndValleys((float)h);
        BiomeSource.TerrainShape terrainShape = this.getTerrainShape(i, k);
        DecimalFormat decimalFormat = new DecimalFormat("0.000");
        String var10001 = decimalFormat.format(d);
        list.add("Multinoise C: " + var10001 + " E: " + decimalFormat.format(e) + " T: " + decimalFormat.format(f) + " H: " + decimalFormat.format(g) + " W: " + decimalFormat.format(h));
        OverworldBiomeBuilder overworldBiomeBuilder = new OverworldBiomeBuilder();
        var10001 = OverworldBiomeBuilder.getDebugStringForPeaksAndValleys(l);
        list.add("Biome builder PV: " + var10001 + " C: " + overworldBiomeBuilder.getDebugStringForContinentalness(d) + " E: " + overworldBiomeBuilder.getDebugStringForErosion(e) + " T: " + overworldBiomeBuilder.getDebugStringForTemperature(f) + " H: " + overworldBiomeBuilder.getDebugStringForHumidity(g));
        var10001 = decimalFormat.format(l);
        list.add("Terrain PV: " + var10001 + " O: " + decimalFormat.format(terrainShape.offset) + " F: " + (int)terrainShape.factor + " P: " + (int)terrainShape.peaks + (terrainShape.nearWater ? " nearWater" : ""));
    }

    static {
        CODEC = Codec.mapEither(MultiNoiseBiomeSource.PresetInstance.CODEC, DIRECT_CODEC).xmap((either) -> {
            return (MultiNoiseBiomeSource)either.map(PresetInstance::biomeSource, Function.identity());
        }, (multiNoiseBiomeSource) -> {
            return (Either)multiNoiseBiomeSource.preset().map(Either::left).orElseGet(() -> {
                return Either.right(multiNoiseBiomeSource);
            });
        }).codec();
    }

    public static class NoiseParameters {
        private final int firstOctave;
        private final DoubleList amplitudes;
        public static final Codec<NoiseParameters> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(Codec.INT.fieldOf("firstOctave").forGetter(NoiseParameters::firstOctave), Codec.DOUBLE.listOf().fieldOf("amplitudes").forGetter(NoiseParameters::amplitudes)).apply(instance, (BiFunction)(NoiseParameters::new));
        });

        public NoiseParameters(int i, List<Double> list) {
            this.firstOctave = i;
            this.amplitudes = new DoubleArrayList(list);
        }

        public NoiseParameters(int i, double... ds) {
            this.firstOctave = i;
            this.amplitudes = new DoubleArrayList(ds);
        }

        public int firstOctave() {
            return this.firstOctave;
        }

        public DoubleList amplitudes() {
            return this.amplitudes;
        }
    }

    public static class Preset {
        static final Map<ResourceLocation, Preset> BY_NAME = Maps.newHashMap();
        public static final Preset NETHER = new Preset(new ResourceLocation("nether"), (preset, registry, long_) -> {
            return new MultiNoiseBiomeSource(long_, new Climate.ParameterList(ImmutableList.of(Pair.of(Climate.parameters(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F), () -> {
                return (Biome)registry.getOrThrow(Biomes.NETHER_WASTES);
            }), Pair.of(Climate.parameters(0.0F, -0.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F), () -> {
                return (Biome)registry.getOrThrow(Biomes.SOUL_SAND_VALLEY);
            }), Pair.of(Climate.parameters(0.4F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F), () -> {
                return (Biome)registry.getOrThrow(Biomes.CRIMSON_FOREST);
            }), Pair.of(Climate.parameters(0.0F, 0.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.375F), () -> {
                return (Biome)registry.getOrThrow(Biomes.WARPED_FOREST);
            }), Pair.of(Climate.parameters(-0.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.175F), () -> {
                return (Biome)registry.getOrThrow(Biomes.BASALT_DELTAS);
            }))), Optional.of(Pair.of(registry, preset)));
        });
        public static final Preset OVERWORLD = new Preset(new ResourceLocation("overworld"), (preset, registry, long_) -> {
            return MultiNoiseBiomeSource.overworld(registry, long_);
        });
        final ResourceLocation name;
        private final Function3<Preset, Registry<Biome>, Long, MultiNoiseBiomeSource> biomeSource;

        public Preset(ResourceLocation resourceLocation, Function3<Preset, Registry<Biome>, Long, MultiNoiseBiomeSource> function3) {
            this.name = resourceLocation;
            this.biomeSource = function3;
            BY_NAME.put(resourceLocation, this);
        }

        public MultiNoiseBiomeSource biomeSource(Registry<Biome> registry, long l) {
            return (MultiNoiseBiomeSource)this.biomeSource.apply(this, registry, l);
        }
    }

    static final class PresetInstance {
        public static final MapCodec<PresetInstance> CODEC = RecordCodecBuilder.mapCodec((instance) -> {
            return instance.group(ResourceLocation.CODEC.flatXmap((resourceLocation) -> {
                return (DataResult)Optional.ofNullable((Preset)MultiNoiseBiomeSource.Preset.BY_NAME.get(resourceLocation)).map(DataResult::success).orElseGet(() -> {
                    return DataResult.error("Unknown preset: " + resourceLocation);
                });
            }, (preset) -> {
                return DataResult.success(preset.name);
            }).fieldOf("preset").stable().forGetter(PresetInstance::preset), RegistryLookupCodec.create(Registry.BIOME_REGISTRY).forGetter(PresetInstance::biomes), Codec.LONG.fieldOf("seed").stable().forGetter(PresetInstance::seed)).apply(instance, (App)instance.stable(PresetInstance::new));
        });
        private final Preset preset;
        private final Registry<Biome> biomes;
        private final long seed;

        PresetInstance(Preset preset, Registry<Biome> registry, long l) {
            this.preset = preset;
            this.biomes = registry;
            this.seed = l;
        }

        public Preset preset() {
            return this.preset;
        }

        public Registry<Biome> biomes() {
            return this.biomes;
        }

        public long seed() {
            return this.seed;
        }

        public MultiNoiseBiomeSource biomeSource() {
            return this.preset.biomeSource(this.biomes, this.seed);
        }
    }
}

