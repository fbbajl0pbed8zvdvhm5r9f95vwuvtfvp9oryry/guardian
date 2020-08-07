package net.minecraft.world.biome.source;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4766$class_5487;
import net.minecraft.class_4766$class_5502;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.noise.DoublePerlinNoiseSampler;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.BuiltInBiomes;
import net.minecraft.world.gen.ChunkRandom;

public class MultiNoiseBiomeSource extends BiomeSource {
    private static final class_4766$class_5487 field_26433 = new class_4766$class_5487(-7, ImmutableList.of(1.0, 1.0));
    public static final MapCodec<MultiNoiseBiomeSource> field_24718 = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                Codec.LONG.fieldOf("seed").forGetter(multiNoiseBiomeSource -> multiNoiseBiomeSource.seed),
                RecordCodecBuilder.<Pair<Biome.MixedNoisePoint, Supplier<Biome>>>create(
                        instancex -> instancex.group(
                                Biome.MixedNoisePoint.CODEC.fieldOf("parameters").forGetter(Pair::getFirst),
                                Biome.REGISTRY_CODEC.fieldOf("biome").forGetter(Pair::getSecond)
                            )
                            .apply(instancex, Pair::of)
                    )
                    .listOf()
                    .fieldOf("biomes")
                    .forGetter(multiNoiseBiomeSource -> multiNoiseBiomeSource.biomePoints),
                class_4766$class_5487.field_26438.fieldOf("temperature_noise").forGetter(multiNoiseBiomeSource -> multiNoiseBiomeSource.field_26434),
                class_4766$class_5487.field_26438.fieldOf("humidity_noise").forGetter(multiNoiseBiomeSource -> multiNoiseBiomeSource.field_26435),
                class_4766$class_5487.field_26438.fieldOf("altitude_noise").forGetter(multiNoiseBiomeSource -> multiNoiseBiomeSource.field_26436),
                class_4766$class_5487.field_26438.fieldOf("weirdness_noise").forGetter(multiNoiseBiomeSource -> multiNoiseBiomeSource.field_26437)
            )
            .apply(instance, MultiNoiseBiomeSource::new)
    );
    public static final Codec<MultiNoiseBiomeSource> CODEC = Codec.mapEither(class_4766$class_5502.field_26694, field_24718)
        .xmap(
            either -> either.map(class_4766$class_5502::method_31101, Function.identity()),
            multiNoiseBiomeSource -> multiNoiseBiomeSource.method_31085().map(Either::left).orElseGet(() -> Either.right(multiNoiseBiomeSource))
        )
        .codec();
    private final class_4766$class_5487 field_26434;
    private final class_4766$class_5487 field_26435;
    private final class_4766$class_5487 field_26436;
    private final class_4766$class_5487 field_26437;
    private final DoublePerlinNoiseSampler temperatureNoise;
    private final DoublePerlinNoiseSampler humidityNoise;
    private final DoublePerlinNoiseSampler altitudeNoise;
    private final DoublePerlinNoiseSampler weirdnessNoise;
    private final List<Pair<Biome.MixedNoisePoint, Supplier<Biome>>> biomePoints;
    private final boolean threeDimensionalSampling;
    private final long seed;
    private final Optional<Pair<Registry<Biome>, MultiNoiseBiomeSource.Preset>> field_24721;

    private MultiNoiseBiomeSource(
        long seed, List<Pair<Biome.MixedNoisePoint, Supplier<Biome>>> list, Optional<Pair<Registry<Biome>, MultiNoiseBiomeSource.Preset>> optional
    ) {
        this(seed, list, field_26433, field_26433, field_26433, field_26433, optional);
    }

    private MultiNoiseBiomeSource(
        long l,
        List<Pair<Biome.MixedNoisePoint, Supplier<Biome>>> list,
        class_4766$class_5487 lvt4,
        class_4766$class_5487 lvt5,
        class_4766$class_5487 lvt6,
        class_4766$class_5487 lvt7
    ) {
        this(l, list, lvt4, lvt5, lvt6, lvt7, Optional.empty());
    }

    private MultiNoiseBiomeSource(
        long seed,
        List<Pair<Biome.MixedNoisePoint, Supplier<Biome>>> list,
        class_4766$class_5487 lvt4,
        class_4766$class_5487 lvt5,
        class_4766$class_5487 lvt6,
        class_4766$class_5487 lvt7,
        Optional<Pair<Registry<Biome>, MultiNoiseBiomeSource.Preset>> optional
    ) {
        super(list.stream().map(Pair::getSecond));
        this.seed = seed;
        this.field_24721 = optional;
        this.field_26434 = lvt4;
        this.field_26435 = lvt5;
        this.field_26436 = lvt6;
        this.field_26437 = lvt7;
        this.temperatureNoise = DoublePerlinNoiseSampler.method_30846(new ChunkRandom(seed), lvt4.method_30832(), lvt4.method_30834());
        this.humidityNoise = DoublePerlinNoiseSampler.method_30846(new ChunkRandom(seed + 1L), lvt5.method_30832(), lvt5.method_30834());
        this.altitudeNoise = DoublePerlinNoiseSampler.method_30846(new ChunkRandom(seed + 2L), lvt6.method_30832(), lvt6.method_30834());
        this.weirdnessNoise = DoublePerlinNoiseSampler.method_30846(new ChunkRandom(seed + 3L), lvt7.method_30832(), lvt7.method_30834());
        this.biomePoints = list;
        this.threeDimensionalSampling = false;
    }

    @Override
    protected Codec<? extends BiomeSource> getCodec() {
        return CODEC;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BiomeSource withSeed(long seed) {
        return new MultiNoiseBiomeSource(seed, this.biomePoints, this.field_26434, this.field_26435, this.field_26436, this.field_26437, this.field_24721);
    }

    private Optional<class_4766$class_5502> method_31085() {
        return this.field_24721.map(pair -> new class_4766$class_5502(pair.getSecond(), pair.getFirst(), this.seed));
    }

    @Override
    public Biome getBiomeForNoiseGen(int biomeX, int biomeY, int biomeZ) {
        int i = this.threeDimensionalSampling ? biomeY : 0;
        Biome.MixedNoisePoint mixedNoisePoint = new Biome.MixedNoisePoint(
            (float)this.temperatureNoise.sample(biomeX, i, biomeZ),
            (float)this.humidityNoise.sample(biomeX, i, biomeZ),
            (float)this.altitudeNoise.sample(biomeX, i, biomeZ),
            (float)this.weirdnessNoise.sample(biomeX, i, biomeZ),
            0.0F
        );
        return this.biomePoints
            .stream()
            .min(Comparator.comparing(pair -> pair.getFirst().calculateDistanceTo(mixedNoisePoint)))
            .map(Pair::getSecond)
            .map(Supplier::get)
            .orElse(Biomes.THE_VOID);
    }

    public boolean method_28462(long l) {
        return this.seed == l && this.field_24721.isPresent() && Objects.equals(this.field_24721.get().getSecond(), MultiNoiseBiomeSource.Preset.NETHER);
    }

    public static class Preset {
        private static final Map<Identifier, MultiNoiseBiomeSource.Preset> field_24724 = Maps.newHashMap();
        public static final MultiNoiseBiomeSource.Preset NETHER = new MultiNoiseBiomeSource.Preset(
            new Identifier("nether"),
            (preset, registry, long_) -> new MultiNoiseBiomeSource(
                long_,
                ImmutableList.of(
                    Pair.of(new Biome.MixedNoisePoint(0.0F, 0.0F, 0.0F, 0.0F, 0.0F), () -> registry.method_31140(BuiltInBiomes.NETHER_WASTES)),
                    Pair.of(new Biome.MixedNoisePoint(0.0F, -0.5F, 0.0F, 0.0F, 0.0F), () -> registry.method_31140(BuiltInBiomes.SOUL_SAND_VALLEY)),
                    Pair.of(new Biome.MixedNoisePoint(0.4F, 0.0F, 0.0F, 0.0F, 0.0F), () -> registry.method_31140(BuiltInBiomes.CRIMSON_FOREST)),
                    Pair.of(new Biome.MixedNoisePoint(0.0F, 0.5F, 0.0F, 0.0F, 0.375F), () -> registry.method_31140(BuiltInBiomes.WARPED_FOREST)),
                    Pair.of(new Biome.MixedNoisePoint(-0.5F, 0.0F, 0.0F, 0.0F, 0.175F), () -> registry.method_31140(BuiltInBiomes.BASALT_DELTAS))
                ),
                Optional.of(Pair.of(registry, preset))
            )
        );
        private final Identifier id;
        private final Function3<MultiNoiseBiomeSource.Preset, Registry<Biome>, Long, MultiNoiseBiomeSource> biomeSourceFunction;

        public Preset(Identifier id, Function3<MultiNoiseBiomeSource.Preset, Registry<Biome>, Long, MultiNoiseBiomeSource> function3) {
            this.id = id;
            this.biomeSourceFunction = function3;
            field_24724.put(id, this);
        }

        public MultiNoiseBiomeSource getBiomeSource(Registry<Biome> registry, long l) {
            return this.biomeSourceFunction.apply(this, registry, l);
        }
    }
}

