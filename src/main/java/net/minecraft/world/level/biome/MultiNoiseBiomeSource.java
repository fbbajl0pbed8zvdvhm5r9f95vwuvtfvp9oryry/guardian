package net.minecraft.world.level.biome;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.LongFunction;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public class MultiNoiseBiomeSource extends BiomeSource {
    public static final MapCodec<MultiNoiseBiomeSource> DIRECT_CODEC = RecordCodecBuilder.mapCodec((instance) -> {
        return instance.group(Codec.LONG.fieldOf("seed").forGetter((multiNoiseBiomeSource) -> {
            return multiNoiseBiomeSource.seed;
        }), RecordCodecBuilder.create((instancex) -> {
            return instancex.group(Biome.ClimateParameters.CODEC.fieldOf("parameters").forGetter(Pair::getFirst), Biome.CODEC.fieldOf("biome").forGetter(Pair::getSecond)).apply(instancex, (BiFunction)(Pair::of));
        }).listOf().fieldOf("biomes").forGetter((multiNoiseBiomeSource) -> {
            return multiNoiseBiomeSource.parameters;
        })).apply(instance, (BiFunction)(MultiNoiseBiomeSource::new));
    });
    public static final Codec<MultiNoiseBiomeSource> CODEC;
    private final NormalNoise temperatureNoise;
    private final NormalNoise humidityNoise;
    private final NormalNoise altitudeNoise;
    private final NormalNoise weirdnessNoise;
    private final List<Pair<Biome.ClimateParameters, Supplier<Biome>>> parameters;
    private final boolean useY;
    private final long seed;
    private final Optional<Preset> preset;

    private MultiNoiseBiomeSource(long l, List<Pair<Biome.ClimateParameters, Supplier<Biome>>> list) {
        this(l, list, Optional.empty());
    }

    public MultiNoiseBiomeSource(long l, List<Pair<Biome.ClimateParameters, Supplier<Biome>>> list, Optional<Preset> optional) {
        super((List)list.stream().map(Pair::getSecond).map(Supplier::get).collect(Collectors.toList()));
        this.seed = l;
        this.preset = optional;
        IntStream intStream = IntStream.rangeClosed(-7, -6);
        IntStream intStream2 = IntStream.rangeClosed(-7, -6);
        IntStream intStream3 = IntStream.rangeClosed(-7, -6);
        IntStream intStream4 = IntStream.rangeClosed(-7, -6);
        this.temperatureNoise = new NormalNoise(new WorldgenRandom(l), intStream);
        this.humidityNoise = new NormalNoise(new WorldgenRandom(l + 1L), intStream2);
        this.altitudeNoise = new NormalNoise(new WorldgenRandom(l + 2L), intStream3);
        this.weirdnessNoise = new NormalNoise(new WorldgenRandom(l + 3L), intStream4);
        this.parameters = list;
        this.useY = false;
    }

    private static MultiNoiseBiomeSource defaultNether(long l) {
        return new MultiNoiseBiomeSource(l, ImmutableList.of(Pair.of(new Biome.ClimateParameters(0.0F, 0.0F, 0.0F, 0.0F, 0.0F), () -> {
            return Biomes.NETHER_WASTES;
        }), Pair.of(new Biome.ClimateParameters(0.0F, -0.5F, 0.0F, 0.0F, 0.0F), () -> {
            return Biomes.SOUL_SAND_VALLEY;
        }), Pair.of(new Biome.ClimateParameters(0.4F, 0.0F, 0.0F, 0.0F, 0.0F), () -> {
            return Biomes.CRIMSON_FOREST;
        }), Pair.of(new Biome.ClimateParameters(0.0F, 0.5F, 0.0F, 0.0F, 0.375F), () -> {
            return Biomes.WARPED_FOREST;
        }), Pair.of(new Biome.ClimateParameters(-0.5F, 0.0F, 0.0F, 0.0F, 0.175F), () -> {
            return Biomes.BASALT_DELTAS;
        })), Optional.of(MultiNoiseBiomeSource.Preset.NETHER));
    }

    protected Codec<? extends BiomeSource> codec() {
        return CODEC;
    }

    @Environment(EnvType.CLIENT)
    public BiomeSource withSeed(long l) {
        return new MultiNoiseBiomeSource(l, this.parameters, this.preset);
    }

    public Biome getNoiseBiome(int i, int j, int k) {
        int l = this.useY ? j : 0;
        Biome.ClimateParameters climateParameters = new Biome.ClimateParameters((float)this.temperatureNoise.getValue((double)i, (double)l, (double)k), (float)this.humidityNoise.getValue((double)i, (double)l, (double)k), (float)this.altitudeNoise.getValue((double)i, (double)l, (double)k), (float)this.weirdnessNoise.getValue((double)i, (double)l, (double)k), 0.0F);
        return (Biome)this.parameters.stream().min(Comparator.comparing((pair) -> {
            return ((Biome.ClimateParameters)pair.getFirst()).fitness(climateParameters);
        })).map(Pair::getSecond).map(Supplier::get).orElse(Biomes.THE_VOID);
    }

    public boolean stable(long l) {
        return this.seed == l && Objects.equals(this.preset, Optional.of(MultiNoiseBiomeSource.Preset.NETHER));
    }

    static {
        CODEC = Codec.mapEither(MultiNoiseBiomeSource.Preset.CODEC, DIRECT_CODEC).xmap((either) -> {
            return (MultiNoiseBiomeSource)either.map((pair) -> {
                return ((Preset)pair.getFirst()).biomeSource((Long)pair.getSecond());
            }, Function.identity());
        }, (multiNoiseBiomeSource) -> {
            return (Either)multiNoiseBiomeSource.preset.map((preset) -> {
                return Either.left(Pair.of(preset, multiNoiseBiomeSource.seed));
            }).orElseGet(() -> {
                return Either.right(multiNoiseBiomeSource);
            });
        }).codec();
    }

    public static class Preset {
        private static final Map<ResourceLocation, Preset> BY_NAME = Maps.newHashMap();
        public static final MapCodec<Pair<Preset, Long>> CODEC;
        public static final Preset NETHER;
        private final ResourceLocation name;
        private final LongFunction<MultiNoiseBiomeSource> biomeSource;

        public Preset(ResourceLocation resourceLocation, LongFunction<MultiNoiseBiomeSource> longFunction) {
            this.name = resourceLocation;
            this.biomeSource = longFunction;
            BY_NAME.put(resourceLocation, this);
        }

        public MultiNoiseBiomeSource biomeSource(long l) {
            return (MultiNoiseBiomeSource)this.biomeSource.apply(l);
        }

        static {
            CODEC = Codec.mapPair(ResourceLocation.CODEC.flatXmap((resourceLocation) -> {
                return (DataResult)Optional.ofNullable(BY_NAME.get(resourceLocation)).map(DataResult::success).orElseGet(() -> {
                    return DataResult.error("Unknown preset: " + resourceLocation);
                });
            }, (preset) -> {
                return DataResult.success(preset.name);
            }).fieldOf("preset"), Codec.LONG.fieldOf("seed")).stable();
            NETHER = new Preset(new ResourceLocation("nether"), (l) -> {
                return MultiNoiseBiomeSource.defaultNether(l);
            });
        }
    }
}

