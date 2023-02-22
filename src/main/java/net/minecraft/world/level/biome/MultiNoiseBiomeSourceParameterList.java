package net.minecraft.world.level.biome;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public class MultiNoiseBiomeSourceParameterList {
    public static final Codec<MultiNoiseBiomeSourceParameterList> DIRECT_CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(MultiNoiseBiomeSourceParameterList.Preset.CODEC.fieldOf("preset").forGetter((multiNoiseBiomeSourceParameterList) -> {
            return multiNoiseBiomeSourceParameterList.preset;
        }), RegistryOps.retrieveGetter(Registries.BIOME)).apply(instance, (BiFunction)(MultiNoiseBiomeSourceParameterList::new));
    });
    public static final Codec<Holder<MultiNoiseBiomeSourceParameterList>> CODEC;
    private final Preset preset;
    private final Climate.ParameterList<Holder<Biome>> parameters;

    public MultiNoiseBiomeSourceParameterList(Preset preset, HolderGetter<Biome> holderGetter) {
        this.preset = preset;
        Preset.SourceProvider var10001 = preset.provider;
        Objects.requireNonNull(holderGetter);
        this.parameters = var10001.apply(holderGetter::getOrThrow);
    }

    public Climate.ParameterList<Holder<Biome>> parameters() {
        return this.parameters;
    }

    public static Map<Preset, Climate.ParameterList<ResourceKey<Biome>>> knownPresets() {
        return (Map)MultiNoiseBiomeSourceParameterList.Preset.BY_NAME.values().stream().collect(Collectors.toMap((preset) -> {
            return preset;
        }, (preset) -> {
            return preset.provider().apply((resourceKey) -> {
                return resourceKey;
            });
        }));
    }

    static {
        CODEC = RegistryFileCodec.create(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST, DIRECT_CODEC);
    }

    public static record Preset(ResourceLocation id, SourceProvider provider) {
        public static final Preset NETHER = new Preset(new ResourceLocation("nether"), new SourceProvider() {
            public <T> Climate.ParameterList<T> apply(Function<ResourceKey<Biome>, T> function) {
                return new Climate.ParameterList(List.of(Pair.of(Climate.parameters(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F), function.apply(Biomes.NETHER_WASTES)), Pair.of(Climate.parameters(0.0F, -0.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F), function.apply(Biomes.SOUL_SAND_VALLEY)), Pair.of(Climate.parameters(0.4F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F), function.apply(Biomes.CRIMSON_FOREST)), Pair.of(Climate.parameters(0.0F, 0.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.375F), function.apply(Biomes.WARPED_FOREST)), Pair.of(Climate.parameters(-0.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.175F), function.apply(Biomes.BASALT_DELTAS))));
            }
        });
        public static final Preset OVERWORLD = new Preset(new ResourceLocation("overworld"), new SourceProvider() {
            public <T> Climate.ParameterList<T> apply(Function<ResourceKey<Biome>, T> function) {
                return MultiNoiseBiomeSourceParameterList.Preset.generateOverworldBiomes(function, OverworldBiomeBuilder.Modifier.NONE);
            }
        });
        public static final Preset OVERWORLD_UPDATE_1_20 = new Preset(new ResourceLocation("overworld_update_1_20"), new SourceProvider() {
            public <T> Climate.ParameterList<T> apply(Function<ResourceKey<Biome>, T> function) {
                return MultiNoiseBiomeSourceParameterList.Preset.generateOverworldBiomes(function, OverworldBiomeBuilder.Modifier.UPDATE_1_20);
            }
        });
        static final Map<ResourceLocation, Preset> BY_NAME;
        public static final Codec<Preset> CODEC;

        public Preset(ResourceLocation resourceLocation, SourceProvider sourceProvider) {
            this.id = resourceLocation;
            this.provider = sourceProvider;
        }

        static <T> Climate.ParameterList<T> generateOverworldBiomes(Function<ResourceKey<Biome>, T> function, OverworldBiomeBuilder.Modifier modifier) {
            ImmutableList.Builder<Pair<Climate.ParameterPoint, T>> builder = ImmutableList.builder();
            (new OverworldBiomeBuilder(modifier)).addBiomes((pair) -> {
                builder.add((Object)pair.mapSecond(function));
            });
            return new Climate.ParameterList(builder.build());
        }

        public Stream<ResourceKey<Biome>> usedBiomes() {
            return this.provider.apply((resourceKey) -> {
                return resourceKey;
            }).values().stream().map(Pair::getSecond).distinct();
        }

        public ResourceLocation id() {
            return this.id;
        }

        public SourceProvider provider() {
            return this.provider;
        }

        static {
            BY_NAME = (Map)Stream.of(NETHER, OVERWORLD, OVERWORLD_UPDATE_1_20).collect(Collectors.toMap(Preset::id, (preset) -> {
                return preset;
            }));
            CODEC = ResourceLocation.CODEC.flatXmap((resourceLocation) -> {
                return (DataResult)Optional.ofNullable((Preset)BY_NAME.get(resourceLocation)).map(DataResult::success).orElseGet(() -> {
                    return DataResult.error(() -> {
                        return "Unknown preset: " + resourceLocation;
                    });
                });
            }, (preset) -> {
                return DataResult.success(preset.id);
            });
        }

        @FunctionalInterface
        interface SourceProvider {
            <T> Climate.ParameterList<T> apply(Function<ResourceKey<Biome>, T> var1);
        }
    }
}

