package net.minecraft.world.level.biome;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.RegistryLookupCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public class MultiNoiseBiomeSource extends BiomeSource {
    private static final MultiNoiseBiomeSource.NoiseParameters DEFAULT_NOISE_PARAMETERS = new MultiNoiseBiomeSource.NoiseParameters(
        -7, ImmutableList.of(1.0, 1.0)
    );
    public static final MapCodec<MultiNoiseBiomeSource> DIRECT_CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                Codec.LONG.fieldOf("seed").forGetter(multiNoiseBiomeSource -> multiNoiseBiomeSource.seed),
                RecordCodecBuilder.<Pair<Biome.ClimateParameters, Supplier<Biome>>>create(
                        instancex -> instancex.group(
                                Biome.ClimateParameters.CODEC.fieldOf("parameters").forGetter(Pair::getFirst),
                                Biome.CODEC.fieldOf("biome").forGetter(Pair::getSecond)
                            )
                            .apply(instancex, Pair::of)
                    )
                    .listOf()
                    .fieldOf("biomes")
                    .forGetter(multiNoiseBiomeSource -> multiNoiseBiomeSource.parameters),
                MultiNoiseBiomeSource.NoiseParameters.CODEC
                    .fieldOf("temperature_noise")
                    .forGetter(multiNoiseBiomeSource -> multiNoiseBiomeSource.temperatureParams),
                MultiNoiseBiomeSource.NoiseParameters.CODEC.fieldOf("humidity_noise").forGetter(multiNoiseBiomeSource -> multiNoiseBiomeSource.humidityParams),
                MultiNoiseBiomeSource.NoiseParameters.CODEC.fieldOf("altitude_noise").forGetter(multiNoiseBiomeSource -> multiNoiseBiomeSource.altitudeParams),
                MultiNoiseBiomeSource.NoiseParameters.CODEC
                    .fieldOf("weirdness_noise")
                    .forGetter(multiNoiseBiomeSource -> multiNoiseBiomeSource.weirdnessParams)
            )
            .apply(instance, MultiNoiseBiomeSource::new)
    );
    public static final Codec<MultiNoiseBiomeSource> CODEC = Codec.mapEither(MultiNoiseBiomeSource.PresetInstance.CODEC, DIRECT_CODEC)
        .xmap(
            either -> either.map(MultiNoiseBiomeSource.PresetInstance::biomeSource, Function.identity()),
            multiNoiseBiomeSource -> multiNoiseBiomeSource.preset().map(Either::left).orElseGet(() -> Either.right(multiNoiseBiomeSource))
        )
        .codec();
    private final MultiNoiseBiomeSource.NoiseParameters temperatureParams;
    private final MultiNoiseBiomeSource.NoiseParameters humidityParams;
    private final MultiNoiseBiomeSource.NoiseParameters altitudeParams;
    private final MultiNoiseBiomeSource.NoiseParameters weirdnessParams;
    private final NormalNoise temperatureNoise;
    private final NormalNoise humidityNoise;
    private final NormalNoise altitudeNoise;
    private final NormalNoise weirdnessNoise;
    private final List<Pair<Biome.ClimateParameters, Supplier<Biome>>> parameters;
    private final boolean useY;
    private final long seed;
    private final Optional<Pair<Registry<Biome>, MultiNoiseBiomeSource.Preset>> preset;

    public MultiNoiseBiomeSource(long seed, List<Pair<Biome.ClimateParameters, Supplier<Biome>>> parameters) {
        this(seed, parameters, Optional.empty());
    }

    MultiNoiseBiomeSource(
        long seed, List<Pair<Biome.ClimateParameters, Supplier<Biome>>> parameters, Optional<Pair<Registry<Biome>, MultiNoiseBiomeSource.Preset>> preset
    ) {
        this(seed, parameters, DEFAULT_NOISE_PARAMETERS, DEFAULT_NOISE_PARAMETERS, DEFAULT_NOISE_PARAMETERS, DEFAULT_NOISE_PARAMETERS, preset);
    }

    private MultiNoiseBiomeSource(
        long seed,
        List<Pair<Biome.ClimateParameters, Supplier<Biome>>> parameters,
        MultiNoiseBiomeSource.NoiseParameters temperatureParams,
        MultiNoiseBiomeSource.NoiseParameters humidityParams,
        MultiNoiseBiomeSource.NoiseParameters altitudeParams,
        MultiNoiseBiomeSource.NoiseParameters weirdnessParams
    ) {
        this(seed, parameters, temperatureParams, humidityParams, altitudeParams, weirdnessParams, Optional.empty());
    }

    private MultiNoiseBiomeSource(
        long seed,
        List<Pair<Biome.ClimateParameters, Supplier<Biome>>> parameters,
        MultiNoiseBiomeSource.NoiseParameters temperatureParams,
        MultiNoiseBiomeSource.NoiseParameters humidityParams,
        MultiNoiseBiomeSource.NoiseParameters altitudeParams,
        MultiNoiseBiomeSource.NoiseParameters weirdnessParams,
        Optional<Pair<Registry<Biome>, MultiNoiseBiomeSource.Preset>> preset
    ) {
        super(parameters.stream().map(Pair::getSecond));
        this.seed = seed;
        this.preset = preset;
        this.temperatureParams = temperatureParams;
        this.humidityParams = humidityParams;
        this.altitudeParams = altitudeParams;
        this.weirdnessParams = weirdnessParams;
        this.temperatureNoise = NormalNoise.create(new WorldgenRandom(seed), temperatureParams.firstOctave(), temperatureParams.amplitudes());
        this.humidityNoise = NormalNoise.create(new WorldgenRandom(seed + 1L), humidityParams.firstOctave(), humidityParams.amplitudes());
        this.altitudeNoise = NormalNoise.create(new WorldgenRandom(seed + 2L), altitudeParams.firstOctave(), altitudeParams.amplitudes());
        this.weirdnessNoise = NormalNoise.create(new WorldgenRandom(seed + 3L), weirdnessParams.firstOctave(), weirdnessParams.amplitudes());
        this.parameters = parameters;
        this.useY = false;
    }

    public static MultiNoiseBiomeSource overworld(Registry<Biome> biomes, long seed) {
        ImmutableList<Pair<Biome.ClimateParameters, Supplier<Biome>>> immutableList = parameters(biomes);
        MultiNoiseBiomeSource.NoiseParameters noiseParameters = new MultiNoiseBiomeSource.NoiseParameters(-9, 1.0, 0.0, 3.0, 3.0, 3.0, 3.0);
        MultiNoiseBiomeSource.NoiseParameters noiseParameters2 = new MultiNoiseBiomeSource.NoiseParameters(-7, 1.0, 2.0, 4.0, 4.0);
        MultiNoiseBiomeSource.NoiseParameters noiseParameters3 = new MultiNoiseBiomeSource.NoiseParameters(-9, 1.0, 0.0, 0.0, 1.0, 1.0, 0.0);
        MultiNoiseBiomeSource.NoiseParameters noiseParameters4 = new MultiNoiseBiomeSource.NoiseParameters(-8, 1.2, 0.6, 0.0, 0.0, 1.0, 0.0);
        return new MultiNoiseBiomeSource(seed, immutableList, noiseParameters, noiseParameters2, noiseParameters3, noiseParameters4, Optional.empty());
    }

    @Override
    protected Codec<? extends BiomeSource> codec() {
        return CODEC;
    }

    @Override
    public BiomeSource withSeed(long seed) {
        return new MultiNoiseBiomeSource(
            seed, this.parameters, this.temperatureParams, this.humidityParams, this.altitudeParams, this.weirdnessParams, this.preset
        );
    }

    private Optional<MultiNoiseBiomeSource.PresetInstance> preset() {
        return this.preset.map(pair -> new MultiNoiseBiomeSource.PresetInstance(pair.getSecond(), pair.getFirst(), this.seed));
    }

    /**
     * Gets the biome at the given quart positions.
     * Note that the coordinates passed into this method are 1/4 the scale of block coordinates. The noise biome is then used by the {@link net.minecraft.world.level.biome.BiomeZoomer} to produce a biome for each unique position, whilst only saving the biomes once per each 4x4x4 cube.
     */
    @Override
    public Biome getNoiseBiome(int x, int y, int z) {
        int i = this.useY ? y : 0;
        Biome.ClimateParameters climateParameters = new Biome.ClimateParameters(
            (float)this.temperatureNoise.getValue(x, i, z),
            (float)this.humidityNoise.getValue(x, i, z),
            (float)this.altitudeNoise.getValue(x, i, z),
            (float)this.weirdnessNoise.getValue(x, i, z),
            0.0F
        );
        return this.parameters
            .stream()
            .min(Comparator.comparing(pair -> pair.getFirst().fitness(climateParameters)))
            .map(Pair::getSecond)
            .map(Supplier::get)
            .orElse(net.minecraft.data.worldgen.biome.Biomes.THE_VOID);
    }

    public static ImmutableList<Pair<Biome.ClimateParameters, Supplier<Biome>>> parameters(Registry<Biome> registry) {
        return ImmutableList.of(Pair.of(new Biome.ClimateParameters(0.0F, 0.0F, 0.0F, 0.0F, 0.0F), () -> registry.getOrThrow(Biomes.PLAINS)));
    }

    public boolean stable(long seed) {
        return this.seed == seed && this.preset.isPresent() && Objects.equals(this.preset.get().getSecond(), MultiNoiseBiomeSource.Preset.NETHER);
    }

    static class NoiseParameters {
        private final int firstOctave;
        private final DoubleList amplitudes;
        public static final Codec<MultiNoiseBiomeSource.NoiseParameters> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Codec.INT.fieldOf("firstOctave").forGetter(MultiNoiseBiomeSource.NoiseParameters::firstOctave),
                    Codec.DOUBLE.listOf().fieldOf("amplitudes").forGetter(MultiNoiseBiomeSource.NoiseParameters::amplitudes)
                )
                .apply(instance, MultiNoiseBiomeSource.NoiseParameters::new)
        );

        public NoiseParameters(int firstOctave, List<Double> amplitudes) {
            this.firstOctave = firstOctave;
            this.amplitudes = new DoubleArrayList(amplitudes);
        }

        public NoiseParameters(int firstOctave, double... amplitudes) {
            this.firstOctave = firstOctave;
            this.amplitudes = new DoubleArrayList(amplitudes);
        }

        public int firstOctave() {
            return this.firstOctave;
        }

        public DoubleList amplitudes() {
            return this.amplitudes;
        }
    }

    public static class Preset {
        static final Map<ResourceLocation, MultiNoiseBiomeSource.Preset> BY_NAME = Maps.newHashMap();
        public static final MultiNoiseBiomeSource.Preset NETHER = new MultiNoiseBiomeSource.Preset(
            new ResourceLocation("nether"),
            (preset, registry, long_) -> new MultiNoiseBiomeSource(
                long_,
                ImmutableList.of(
                    Pair.of(new Biome.ClimateParameters(0.0F, 0.0F, 0.0F, 0.0F, 0.0F), () -> registry.getOrThrow(Biomes.NETHER_WASTES)),
                    Pair.of(new Biome.ClimateParameters(0.0F, -0.5F, 0.0F, 0.0F, 0.0F), () -> registry.getOrThrow(Biomes.SOUL_SAND_VALLEY)),
                    Pair.of(new Biome.ClimateParameters(0.4F, 0.0F, 0.0F, 0.0F, 0.0F), () -> registry.getOrThrow(Biomes.CRIMSON_FOREST)),
                    Pair.of(new Biome.ClimateParameters(0.0F, 0.5F, 0.0F, 0.0F, 0.375F), () -> registry.getOrThrow(Biomes.WARPED_FOREST)),
                    Pair.of(new Biome.ClimateParameters(-0.5F, 0.0F, 0.0F, 0.0F, 0.175F), () -> registry.getOrThrow(Biomes.BASALT_DELTAS))
                ),
                Optional.of(Pair.of(registry, preset))
            )
        );
        final ResourceLocation name;
        private final Function3<MultiNoiseBiomeSource.Preset, Registry<Biome>, Long, MultiNoiseBiomeSource> biomeSource;

        public Preset(ResourceLocation name, Function3<MultiNoiseBiomeSource.Preset, Registry<Biome>, Long, MultiNoiseBiomeSource> biomeSource) {
            this.name = name;
            this.biomeSource = biomeSource;
            BY_NAME.put(name, this);
        }

        public MultiNoiseBiomeSource biomeSource(Registry<Biome> lookupRegistry, long seed) {
            return this.biomeSource.apply(this, lookupRegistry, seed);
        }
    }

    static final class PresetInstance {
        public static final MapCodec<MultiNoiseBiomeSource.PresetInstance> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    ResourceLocation.CODEC
                        .flatXmap(
                            resourceLocation -> Optional.ofNullable(MultiNoiseBiomeSource.Preset.BY_NAME.get(resourceLocation))
                                .map(DataResult::success)
                                .orElseGet(() -> DataResult.error("Unknown preset: " + resourceLocation)),
                            preset -> DataResult.success(preset.name)
                        )
                        .fieldOf("preset")
                        .stable()
                        .forGetter(MultiNoiseBiomeSource.PresetInstance::preset),
                    RegistryLookupCodec.create(Registry.BIOME_REGISTRY).forGetter(MultiNoiseBiomeSource.PresetInstance::biomes),
                    Codec.LONG.fieldOf("seed").stable().forGetter(MultiNoiseBiomeSource.PresetInstance::seed)
                )
                .apply(instance, instance.stable(MultiNoiseBiomeSource.PresetInstance::new))
        );
        private final MultiNoiseBiomeSource.Preset preset;
        private final Registry<Biome> biomes;
        private final long seed;

        PresetInstance(MultiNoiseBiomeSource.Preset preset, Registry<Biome> biomes, long seed) {
            this.preset = preset;
            this.biomes = biomes;
            this.seed = seed;
        }

        public MultiNoiseBiomeSource.Preset preset() {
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

