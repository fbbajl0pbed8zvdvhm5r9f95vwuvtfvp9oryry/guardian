package net.minecraft.core;

import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonParseException;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.codecs.UnboundedMapCodec;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.data.BuiltinRegistries;
import net.minecraft.resources.RegistryLookupCodec;
import net.minecraft.resources.RegistryReadOps;
import net.minecraft.resources.RegistryResourceAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;
import net.minecraft.world.level.levelgen.feature.structures.StructureTemplatePool;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import org.slf4j.Logger;

public abstract class RegistryAccess {
    static final Logger LOGGER = LogUtils.getLogger();
    static final Map<ResourceKey<? extends Registry<?>>, RegistryData<?>> REGISTRIES = (Map)Util.make(() -> {
        ImmutableMap.Builder<ResourceKey<? extends Registry<?>>, RegistryData<?>> builder = ImmutableMap.builder();
        put(builder, Registry.DIMENSION_TYPE_REGISTRY, DimensionType.DIRECT_CODEC, DimensionType.DIRECT_CODEC);
        put(builder, Registry.BIOME_REGISTRY, Biome.DIRECT_CODEC, Biome.NETWORK_CODEC);
        put(builder, Registry.CONFIGURED_CARVER_REGISTRY, ConfiguredWorldCarver.DIRECT_CODEC);
        put(builder, Registry.CONFIGURED_FEATURE_REGISTRY, ConfiguredFeature.DIRECT_CODEC, ConfiguredFeature.NETWORK_CODEC);
        put(builder, Registry.PLACED_FEATURE_REGISTRY, PlacedFeature.DIRECT_CODEC);
        put(builder, Registry.CONFIGURED_STRUCTURE_FEATURE_REGISTRY, ConfiguredStructureFeature.DIRECT_CODEC);
        put(builder, Registry.PROCESSOR_LIST_REGISTRY, StructureProcessorType.DIRECT_CODEC);
        put(builder, Registry.TEMPLATE_POOL_REGISTRY, StructureTemplatePool.DIRECT_CODEC);
        put(builder, Registry.NOISE_GENERATOR_SETTINGS_REGISTRY, NoiseGeneratorSettings.DIRECT_CODEC);
        put(builder, Registry.NOISE_REGISTRY, NormalNoise.NoiseParameters.DIRECT_CODEC);
        return builder.build();
    });
    private static final RegistryHolder BUILTIN = (RegistryHolder)Util.make(() -> {
        RegistryHolder registryHolder = new RegistryHolder();
        DimensionType.registerBuiltin(registryHolder);
        REGISTRIES.keySet().stream().filter((resourceKey) -> {
            return !resourceKey.equals(Registry.DIMENSION_TYPE_REGISTRY);
        }).forEach((resourceKey) -> {
            copyBuiltin(registryHolder, resourceKey);
        });
        return registryHolder;
    });

    public abstract <E> Optional<WritableRegistry<E>> ownedRegistry(ResourceKey<? extends Registry<? extends E>> var1);

    public <E> WritableRegistry<E> ownedRegistryOrThrow(ResourceKey<? extends Registry<? extends E>> resourceKey) {
        return (WritableRegistry)this.ownedRegistry(resourceKey).orElseThrow(() -> {
            return new IllegalStateException("Missing registry: " + resourceKey);
        });
    }

    public <E> Optional<? extends Registry<E>> registry(ResourceKey<? extends Registry<? extends E>> resourceKey) {
        Optional<? extends Registry<E>> optional = this.ownedRegistry(resourceKey);
        return optional.isPresent() ? optional : Registry.REGISTRY.getOptional(resourceKey.location());
    }

    public <E> Registry<E> registryOrThrow(ResourceKey<? extends Registry<? extends E>> resourceKey) {
        return (Registry)this.registry(resourceKey).orElseThrow(() -> {
            return new IllegalStateException("Missing registry: " + resourceKey);
        });
    }

    private static <E> void put(ImmutableMap.Builder<ResourceKey<? extends Registry<?>>, RegistryData<?>> builder, ResourceKey<? extends Registry<E>> resourceKey, Codec<E> codec) {
        builder.put(resourceKey, new RegistryData(resourceKey, codec, (Codec)null));
    }

    private static <E> void put(ImmutableMap.Builder<ResourceKey<? extends Registry<?>>, RegistryData<?>> builder, ResourceKey<? extends Registry<E>> resourceKey, Codec<E> codec, Codec<E> codec2) {
        builder.put(resourceKey, new RegistryData(resourceKey, codec, codec2));
    }

    public static Iterable<RegistryData<?>> knownRegistries() {
        return REGISTRIES.values();
    }

    public static RegistryHolder builtin() {
        RegistryHolder registryHolder = new RegistryHolder();
        RegistryResourceAccess.InMemoryStorage inMemoryStorage = new RegistryResourceAccess.InMemoryStorage();
        Iterator var2 = REGISTRIES.values().iterator();

        while(var2.hasNext()) {
            RegistryData<?> registryData = (RegistryData)var2.next();
            addBuiltinElements(registryHolder, inMemoryStorage, registryData);
        }

        RegistryReadOps.createAndLoad(JsonOps.INSTANCE, (RegistryResourceAccess)inMemoryStorage, registryHolder);
        return registryHolder;
    }

    private static <E> void addBuiltinElements(RegistryHolder registryHolder, RegistryResourceAccess.InMemoryStorage inMemoryStorage, RegistryData<E> registryData) {
        ResourceKey<? extends Registry<E>> resourceKey = registryData.key();
        boolean bl = !resourceKey.equals(Registry.NOISE_GENERATOR_SETTINGS_REGISTRY) && !resourceKey.equals(Registry.DIMENSION_TYPE_REGISTRY);
        Registry<E> registry = BUILTIN.registryOrThrow(resourceKey);
        WritableRegistry<E> writableRegistry = registryHolder.ownedRegistryOrThrow(resourceKey);
        Iterator var7 = registry.entrySet().iterator();

        while(var7.hasNext()) {
            Map.Entry<ResourceKey<E>, E> entry = (Map.Entry)var7.next();
            ResourceKey<E> resourceKey2 = (ResourceKey)entry.getKey();
            E object = entry.getValue();
            if (bl) {
                inMemoryStorage.add(BUILTIN, resourceKey2, registryData.codec(), registry.getId(object), object, registry.lifecycle(object));
            } else {
                writableRegistry.registerMapping(registry.getId(object), resourceKey2, object, registry.lifecycle(object));
            }
        }

    }

    private static <R extends Registry<?>> void copyBuiltin(RegistryHolder registryHolder, ResourceKey<R> resourceKey) {
        Registry<R> registry = BuiltinRegistries.REGISTRY;
        Registry<?> registry2 = (Registry)registry.getOrThrow(resourceKey);
        copy(registryHolder, registry2);
    }

    private static <E> void copy(RegistryHolder registryHolder, Registry<E> registry) {
        WritableRegistry<E> writableRegistry = registryHolder.ownedRegistryOrThrow(registry.key());
        Iterator var3 = registry.entrySet().iterator();

        while(var3.hasNext()) {
            Map.Entry<ResourceKey<E>, E> entry = (Map.Entry)var3.next();
            E object = entry.getValue();
            writableRegistry.registerMapping(registry.getId(object), (ResourceKey)entry.getKey(), object, registry.lifecycle(object));
        }

    }

    public static void load(RegistryAccess registryAccess, RegistryReadOps<?> registryReadOps) {
        Iterator var2 = REGISTRIES.values().iterator();

        while(var2.hasNext()) {
            RegistryData<?> registryData = (RegistryData)var2.next();
            readRegistry(registryReadOps, registryAccess, registryData);
        }

    }

    private static <E> void readRegistry(RegistryReadOps<?> registryReadOps, RegistryAccess registryAccess, RegistryData<E> registryData) {
        ResourceKey<? extends Registry<E>> resourceKey = registryData.key();
        MappedRegistry<E> mappedRegistry = (MappedRegistry)registryAccess.ownedRegistryOrThrow(resourceKey);
        DataResult<MappedRegistry<E>> dataResult = registryReadOps.decodeElements(mappedRegistry, registryData.key(), registryData.codec());
        dataResult.error().ifPresent((partialResult) -> {
            throw new JsonParseException("Error loading registry data: " + partialResult.message());
        });
    }

    public static record RegistryData<E>(ResourceKey<? extends Registry<E>> key, Codec<E> codec, @Nullable Codec<E> networkCodec) {
        public RegistryData(ResourceKey<? extends Registry<E>> resourceKey, Codec<E> codec, @Nullable Codec<E> codec2) {
            this.key = resourceKey;
            this.codec = codec;
            this.networkCodec = codec2;
        }

        public boolean sendToClient() {
            return this.networkCodec != null;
        }

        public ResourceKey<? extends Registry<E>> key() {
            return this.key;
        }

        public Codec<E> codec() {
            return this.codec;
        }

        @Nullable
        public Codec<E> networkCodec() {
            return this.networkCodec;
        }
    }

    public static final class RegistryHolder extends RegistryAccess {
        public static final Codec<RegistryHolder> NETWORK_CODEC = makeNetworkCodec();
        private final Map<? extends ResourceKey<? extends Registry<?>>, ? extends MappedRegistry<?>> registries;

        private static <E> Codec<RegistryHolder> makeNetworkCodec() {
            Codec<ResourceKey<? extends Registry<E>>> codec = ResourceLocation.CODEC.xmap(ResourceKey::createRegistryKey, ResourceKey::location);
            Codec<MappedRegistry<E>> codec2 = codec.partialDispatch("type", (mappedRegistry) -> {
                return DataResult.success(mappedRegistry.key());
            }, (resourceKey) -> {
                return getNetworkCodec(resourceKey).map((codec) -> {
                    return MappedRegistry.networkCodec(resourceKey, Lifecycle.experimental(), codec);
                });
            });
            UnboundedMapCodec<? extends ResourceKey<? extends Registry<?>>, ? extends MappedRegistry<?>> unboundedMapCodec = Codec.unboundedMap(codec, codec2);
            return captureMap(unboundedMapCodec);
        }

        private static <K extends ResourceKey<? extends Registry<?>>, V extends MappedRegistry<?>> Codec<RegistryHolder> captureMap(UnboundedMapCodec<K, V> unboundedMapCodec) {
            return unboundedMapCodec.xmap(RegistryHolder::new, (registryHolder) -> {
                return (Map)registryHolder.registries.entrySet().stream().filter((entry) -> {
                    return ((RegistryData)RegistryAccess.REGISTRIES.get(entry.getKey())).sendToClient();
                }).collect(ImmutableMap.toImmutableMap(Map.Entry::getKey, Map.Entry::getValue));
            });
        }

        private static <E> DataResult<? extends Codec<E>> getNetworkCodec(ResourceKey<? extends Registry<E>> resourceKey) {
            return (DataResult)Optional.ofNullable((RegistryData)RegistryAccess.REGISTRIES.get(resourceKey)).map((registryData) -> {
                return registryData.networkCodec();
            }).map(DataResult::success).orElseGet(() -> {
                return DataResult.error("Unknown or not serializable registry: " + resourceKey);
            });
        }

        public RegistryHolder() {
            this((Map)RegistryAccess.REGISTRIES.keySet().stream().collect(Collectors.toMap(Function.identity(), RegistryHolder::createRegistry)));
        }

        public static RegistryAccess readFromDisk(Dynamic<?> dynamic) {
            return new RegistryHolder((Map)RegistryAccess.REGISTRIES.keySet().stream().collect(Collectors.toMap(Function.identity(), (resourceKey) -> {
                return parseRegistry(resourceKey, dynamic);
            })));
        }

        private static <E> MappedRegistry<?> parseRegistry(ResourceKey<? extends Registry<?>> resourceKey, Dynamic<?> dynamic) {
            DataResult var10000 = RegistryLookupCodec.create(resourceKey).codec().parse(dynamic);
            String var10001 = "" + resourceKey + " registry: ";
            Logger var10002 = RegistryAccess.LOGGER;
            Objects.requireNonNull(var10002);
            return (MappedRegistry)var10000.resultOrPartial(Util.prefix(var10001, var10002::error)).orElseThrow(() -> {
                return new IllegalStateException("Failed to get " + resourceKey + " registry");
            });
        }

        private RegistryHolder(Map<? extends ResourceKey<? extends Registry<?>>, ? extends MappedRegistry<?>> map) {
            this.registries = map;
        }

        private static <E> MappedRegistry<?> createRegistry(ResourceKey<? extends Registry<?>> resourceKey) {
            return new MappedRegistry(resourceKey, Lifecycle.stable());
        }

        public <E> Optional<WritableRegistry<E>> ownedRegistry(ResourceKey<? extends Registry<? extends E>> resourceKey) {
            return Optional.ofNullable((MappedRegistry)this.registries.get(resourceKey)).map((mappedRegistry) -> {
                return mappedRegistry;
            });
        }
    }
}

