package net.minecraft.world.level.biome;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.data.BuiltinRegistries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.world.level.levelgen.NoiseRouterData;

public class MultiNoiseBiomeSource extends BiomeSource {
    public static final MapCodec<MultiNoiseBiomeSource> DIRECT_CODEC = RecordCodecBuilder.mapCodec(
        codec -> codec.group(
                ExtraCodecs.<Pair<Climate.ParameterPoint, T>>nonEmptyList(
                        RecordCodecBuilder.create(
                                codecx -> codecx.group(
                                        Climate.ParameterPoint.CODEC.fieldOf("parameters").forGetter(Pair::getFirst),
                                        Biome.CODEC.fieldOf("biome").forGetter(Pair::getSecond)
                                    )
                                    .apply(codecx, Pair::of)
                            )
                            .listOf()
                    )
                    .xmap(Climate.ParameterList::new, Climate.ParameterList::values)
                    .fieldOf("biomes")
                    .forGetter(multiSource -> multiSource.parameters)
            )
            .apply(codec, MultiNoiseBiomeSource::new)
    );
    public static final Codec<MultiNoiseBiomeSource> CODEC = Codec.mapEither(MultiNoiseBiomeSource.PresetInstance.CODEC, DIRECT_CODEC)
        .xmap(
            codec -> codec.map(MultiNoiseBiomeSource.PresetInstance::biomeSource, Function.identity()),
            codec -> codec.preset().map(Either::left).orElseGet(() -> Either.right(codec))
        )
        .codec();
    private final Climate.ParameterList<Holder<Biome>> parameters;
    private final Optional<MultiNoiseBiomeSource.PresetInstance> preset;

    private MultiNoiseBiomeSource(Climate.ParameterList<Holder<Biome>> parameters) {
        this(parameters, Optional.empty());
    }

    MultiNoiseBiomeSource(Climate.ParameterList<Holder<Biome>> parameters, Optional<MultiNoiseBiomeSource.PresetInstance> preset) {
        super(parameters.values().stream().map(Pair::getSecond));
        this.preset = preset;
        this.parameters = parameters;
    }

    @Override
    protected Codec<? extends BiomeSource> codec() {
        return CODEC;
    }

    private Optional<MultiNoiseBiomeSource.PresetInstance> preset() {
        return this.preset;
    }

    public boolean stable(MultiNoiseBiomeSource.Preset preset) {
        return this.preset.isPresent() && Objects.equals(this.preset.get().preset(), preset);
    }

    @Override
    public Holder<Biome> getNoiseBiome(int x, int y, int z, Climate.Sampler sampler) {
        return this.getNoiseBiome(sampler.sample(x, y, z));
    }

    @VisibleForDebug
    public Holder<Biome> getNoiseBiome(Climate.TargetPoint targetPoint) {
        return this.parameters.findValue(targetPoint);
    }

    @Override
    public void addDebugInfo(List<String> info, BlockPos pos, Climate.Sampler sampler) {
        int i = QuartPos.fromBlock(pos.getX());
        int j = QuartPos.fromBlock(pos.getY());
        int k = QuartPos.fromBlock(pos.getZ());
        Climate.TargetPoint targetPoint = sampler.sample(i, j, k);
        float f = Climate.unquantizeCoord(targetPoint.continentalness());
        float g = Climate.unquantizeCoord(targetPoint.erosion());
        float h = Climate.unquantizeCoord(targetPoint.temperature());
        float l = Climate.unquantizeCoord(targetPoint.humidity());
        float m = Climate.unquantizeCoord(targetPoint.weirdness());
        double d = NoiseRouterData.peaksAndValleys(m);
        OverworldBiomeBuilder overworldBiomeBuilder = new OverworldBiomeBuilder();
        info.add(
            "Biome builder PV: "
                + OverworldBiomeBuilder.getDebugStringForPeaksAndValleys(d)
                + " C: "
                + overworldBiomeBuilder.getDebugStringForContinentalness(f)
                + " E: "
                + overworldBiomeBuilder.getDebugStringForErosion(g)
                + " T: "
                + overworldBiomeBuilder.getDebugStringForTemperature(h)
                + " H: "
                + overworldBiomeBuilder.getDebugStringForHumidity(l)
        );
    }

    public static class Preset {
        static final Map<ResourceLocation, MultiNoiseBiomeSource.Preset> BY_NAME = Maps.newHashMap();
        public static final MultiNoiseBiomeSource.Preset NETHER = new MultiNoiseBiomeSource.Preset(
            new ResourceLocation("nether"),
            paramSource -> new Climate.ParameterList<>(
                ImmutableList.of(
                    Pair.of(Climate.parameters(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F), paramSource.getOrCreateHolderOrThrow(Biomes.NETHER_WASTES)),
                    Pair.of(Climate.parameters(0.0F, -0.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F), paramSource.getOrCreateHolderOrThrow(Biomes.SOUL_SAND_VALLEY)),
                    Pair.of(Climate.parameters(0.4F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F), paramSource.getOrCreateHolderOrThrow(Biomes.CRIMSON_FOREST)),
                    Pair.of(Climate.parameters(0.0F, 0.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.375F), paramSource.getOrCreateHolderOrThrow(Biomes.WARPED_FOREST)),
                    Pair.of(Climate.parameters(-0.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.175F), paramSource.getOrCreateHolderOrThrow(Biomes.BASALT_DELTAS))
                )
            )
        );
        public static final MultiNoiseBiomeSource.Preset OVERWORLD = new MultiNoiseBiomeSource.Preset(new ResourceLocation("overworld"), paramSource -> {
            Builder<Pair<Climate.ParameterPoint, Holder<Biome>>> builder = ImmutableList.builder();
            new OverworldBiomeBuilder().addBiomes(consumer -> builder.add(consumer.mapSecond(paramSource::getOrCreateHolderOrThrow)));
            return new Climate.ParameterList<>(builder.build());
        });
        final ResourceLocation name;
        private final Function<Registry<Biome>, Climate.ParameterList<Holder<Biome>>> parameterSource;

        public Preset(ResourceLocation name, Function<Registry<Biome>, Climate.ParameterList<Holder<Biome>>> parameterSource) {
            this.name = name;
            this.parameterSource = parameterSource;
            BY_NAME.put(name, this);
        }

        @VisibleForDebug
        public static Stream<Pair<ResourceLocation, MultiNoiseBiomeSource.Preset>> getPresets() {
            return BY_NAME.entrySet().stream().map(entry -> Pair.of(entry.getKey(), entry.getValue()));
        }

        MultiNoiseBiomeSource biomeSource(MultiNoiseBiomeSource.PresetInstance presetInstance, boolean hasParams) {
            Climate.ParameterList<Holder<Biome>> parameterList = this.parameterSource.apply(presetInstance.biomes());
            return new MultiNoiseBiomeSource(parameterList, hasParams ? Optional.of(presetInstance) : Optional.empty());
        }

        public MultiNoiseBiomeSource biomeSource(Registry<Biome> biomes, boolean hasParams) {
            return this.biomeSource(new MultiNoiseBiomeSource.PresetInstance(this, biomes), hasParams);
        }

        public MultiNoiseBiomeSource biomeSource(Registry<Biome> registry) {
            return this.biomeSource(registry, true);
        }

        public Stream<ResourceKey<Biome>> possibleBiomes() {
            return this.biomeSource(BuiltinRegistries.BIOME).possibleBiomes().stream().flatMap(holder -> holder.unwrapKey().stream());
        }
    }

    record PresetInstance(MultiNoiseBiomeSource.Preset preset, Registry<Biome> biomes) {
        public static final MapCodec<MultiNoiseBiomeSource.PresetInstance> CODEC = RecordCodecBuilder.mapCodec(
            codec -> codec.group(
                    ResourceLocation.CODEC
                        .flatXmap(
                            id -> Optional.ofNullable(MultiNoiseBiomeSource.Preset.BY_NAME.get(id))
                                .map(DataResult::success)
                                .orElseGet(() -> DataResult.error("Unknown preset: " + id)),
                            data -> DataResult.success(data.name)
                        )
                        .fieldOf("preset")
                        .stable()
                        .forGetter(MultiNoiseBiomeSource.PresetInstance::preset),
                    RegistryOps.retrieveRegistry(Registry.BIOME_REGISTRY).forGetter(MultiNoiseBiomeSource.PresetInstance::biomes)
                )
                .apply(codec, codec.stable(MultiNoiseBiomeSource.PresetInstance::new))
        );

        public MultiNoiseBiomeSource biomeSource() {
            return this.preset.biomeSource(this, true);
        }
    }
}

