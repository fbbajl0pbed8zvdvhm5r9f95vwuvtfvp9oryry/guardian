package net.minecraft.core;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.codecs.UnboundedMapCodec;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.data.BuiltinRegistries;
import net.minecraft.network.chat.ChatType;
import net.minecraft.resources.RegistryLoader;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.RegistryResourceAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorPreset;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import org.slf4j.Logger;

public interface RegistryAccess {
    Logger LOGGER = LogUtils.getLogger();
    Map<ResourceKey<? extends Registry<?>>, RegistryData<?>> REGISTRIES = (Map)Util.make(() -> {
        ImmutableMap.Builder<ResourceKey<? extends Registry<?>>, RegistryData<?>> builder = ImmutableMap.builder();
        put(builder, Registry.DIMENSION_TYPE_REGISTRY, DimensionType.DIRECT_CODEC, DimensionType.DIRECT_CODEC);
        put(builder, Registry.BIOME_REGISTRY, Biome.DIRECT_CODEC, Biome.NETWORK_CODEC);
        put(builder, Registry.CONFIGURED_CARVER_REGISTRY, ConfiguredWorldCarver.DIRECT_CODEC);
        put(builder, Registry.CONFIGURED_FEATURE_REGISTRY, ConfiguredFeature.DIRECT_CODEC);
        put(builder, Registry.PLACED_FEATURE_REGISTRY, PlacedFeature.DIRECT_CODEC);
        put(builder, Registry.STRUCTURE_REGISTRY, Structure.DIRECT_CODEC);
        put(builder, Registry.STRUCTURE_SET_REGISTRY, StructureSet.DIRECT_CODEC);
        put(builder, Registry.PROCESSOR_LIST_REGISTRY, StructureProcessorType.DIRECT_CODEC);
        put(builder, Registry.TEMPLATE_POOL_REGISTRY, StructureTemplatePool.DIRECT_CODEC);
        put(builder, Registry.NOISE_GENERATOR_SETTINGS_REGISTRY, NoiseGeneratorSettings.DIRECT_CODEC);
        put(builder, Registry.NOISE_REGISTRY, NormalNoise.NoiseParameters.DIRECT_CODEC);
        put(builder, Registry.DENSITY_FUNCTION_REGISTRY, DensityFunction.DIRECT_CODEC);
        put(builder, Registry.CHAT_TYPE_REGISTRY, ChatType.CODEC, ChatType.CODEC);
        put(builder, Registry.WORLD_PRESET_REGISTRY, WorldPreset.DIRECT_CODEC);
        put(builder, Registry.FLAT_LEVEL_GENERATOR_PRESET_REGISTRY, FlatLevelGeneratorPreset.DIRECT_CODEC);
        return builder.build();
    });
    Codec<RegistryAccess> NETWORK_CODEC = makeNetworkCodec();
    Supplier<Frozen> BUILTIN = Suppliers.memoize(() -> {
        return builtinCopy().freeze();
    });

    <E> Optional<Registry<E>> ownedRegistry(ResourceKey<? extends Registry<? extends E>> var1);

    default <E> Registry<E> ownedRegistryOrThrow(ResourceKey<? extends Registry<? extends E>> resourceKey) {
        return (Registry)this.ownedRegistry(resourceKey).orElseThrow(() -> {
            return new IllegalStateException("Missing registry: " + resourceKey);
        });
    }

    default <E> Optional<? extends Registry<E>> registry(ResourceKey<? extends Registry<? extends E>> resourceKey) {
        Optional<? extends Registry<E>> optional = this.ownedRegistry(resourceKey);
        return optional.isPresent() ? optional : Registry.REGISTRY.getOptional(resourceKey.location());
    }

    default <E> Registry<E> registryOrThrow(ResourceKey<? extends Registry<? extends E>> resourceKey) {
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

    static Iterable<RegistryData<?>> knownRegistries() {
        return REGISTRIES.values();
    }

    Stream<RegistryEntry<?>> ownedRegistries();

    private static Stream<RegistryEntry<Object>> globalRegistries() {
        return Registry.REGISTRY.holders().map(RegistryEntry::fromHolder);
    }

    default Stream<RegistryEntry<?>> registries() {
        return Stream.concat(this.ownedRegistries(), globalRegistries());
    }

    default Stream<RegistryEntry<?>> networkSafeRegistries() {
        return Stream.concat(this.ownedNetworkableRegistries(), globalRegistries());
    }

    private static <E> Codec<RegistryAccess> makeNetworkCodec() {
        Codec<ResourceKey<? extends Registry<E>>> codec = ResourceLocation.CODEC.xmap(ResourceKey::createRegistryKey, ResourceKey::location);
        Codec<Registry<E>> codec2 = codec.partialDispatch("type", (registry) -> {
            return DataResult.success(registry.key());
        }, (resourceKey) -> {
            return getNetworkCodec(resourceKey).map((codec) -> {
                return RegistryCodecs.networkCodec(resourceKey, Lifecycle.experimental(), codec);
            });
        });
        UnboundedMapCodec<? extends ResourceKey<? extends Registry<?>>, ? extends Registry<?>> unboundedMapCodec = Codec.unboundedMap(codec, codec2);
        return captureMap(unboundedMapCodec);
    }

    private static <K extends ResourceKey<? extends Registry<?>>, V extends Registry<?>> Codec<RegistryAccess> captureMap(UnboundedMapCodec<K, V> unboundedMapCodec) {
        return unboundedMapCodec.xmap(ImmutableRegistryAccess::new, (registryAccess) -> {
            return (Map)registryAccess.ownedNetworkableRegistries().collect(ImmutableMap.toImmutableMap((registryEntry) -> {
                return registryEntry.key();
            }, (registryEntry) -> {
                return registryEntry.value();
            }));
        });
    }

    private Stream<RegistryEntry<?>> ownedNetworkableRegistries() {
        return this.ownedRegistries().filter((registryEntry) -> {
            return ((RegistryData)REGISTRIES.get(registryEntry.key)).sendToClient();
        });
    }

    private static <E> DataResult<? extends Codec<E>> getNetworkCodec(ResourceKey<? extends Registry<E>> resourceKey) {
        return (DataResult)Optional.ofNullable((RegistryData)REGISTRIES.get(resourceKey)).map((registryData) -> {
            return registryData.networkCodec();
        }).map(DataResult::success).orElseGet(() -> {
            return DataResult.error("Unknown or not serializable registry: " + resourceKey);
        });
    }

    private static Map<ResourceKey<? extends Registry<?>>, ? extends WritableRegistry<?>> createFreshRegistries() {
        return (Map)REGISTRIES.keySet().stream().collect(Collectors.toMap(Function.identity(), RegistryAccess::createRegistry));
    }

    private static Writable blankWriteable() {
        return new WritableRegistryAccess(createFreshRegistries());
    }

    static Frozen fromRegistryOfRegistries(final Registry<? extends Registry<?>> registry) {
        return new Frozen() {
            public <T> Optional<Registry<T>> ownedRegistry(ResourceKey<? extends Registry<? extends T>> resourceKey) {
                Registry<Registry<T>> registryx = registry;
                return registryx.getOptional(resourceKey);
            }

            public Stream<RegistryEntry<?>> ownedRegistries() {
                return registry.entrySet().stream().map(RegistryEntry::fromMapEntry);
            }
        };
    }

    static Writable builtinCopy() {
        Writable writable = blankWriteable();
        RegistryResourceAccess.InMemoryStorage inMemoryStorage = new RegistryResourceAccess.InMemoryStorage();
        Iterator var2 = REGISTRIES.entrySet().iterator();

        while(var2.hasNext()) {
            Map.Entry<ResourceKey<? extends Registry<?>>, RegistryData<?>> entry = (Map.Entry)var2.next();
            addBuiltinElements(inMemoryStorage, (RegistryData)entry.getValue());
        }

        RegistryOps.createAndLoad(JsonOps.INSTANCE, writable, (RegistryResourceAccess)inMemoryStorage);
        return writable;
    }

    private static <E> void addBuiltinElements(RegistryResourceAccess.InMemoryStorage inMemoryStorage, RegistryData<E> registryData) {
        ResourceKey<? extends Registry<E>> resourceKey = registryData.key();
        Registry<E> registry = BuiltinRegistries.ACCESS.registryOrThrow(resourceKey);
        Iterator var4 = registry.entrySet().iterator();

        while(var4.hasNext()) {
            Map.Entry<ResourceKey<E>, E> entry = (Map.Entry)var4.next();
            ResourceKey<E> resourceKey2 = (ResourceKey)entry.getKey();
            E object = entry.getValue();
            inMemoryStorage.add(BuiltinRegistries.ACCESS, resourceKey2, registryData.codec(), registry.getId(object), object, registry.lifecycle(object));
        }

    }

    static void load(Writable writable, DynamicOps<JsonElement> dynamicOps, RegistryLoader registryLoader) {
        RegistryLoader.Bound bound = registryLoader.bind(writable);
        Iterator var4 = REGISTRIES.values().iterator();

        while(var4.hasNext()) {
            RegistryData<?> registryData = (RegistryData)var4.next();
            readRegistry(dynamicOps, bound, registryData);
        }

    }

    private static <E> void readRegistry(DynamicOps<JsonElement> dynamicOps, RegistryLoader.Bound bound, RegistryData<E> registryData) {
        DataResult<? extends Registry<E>> dataResult = bound.overrideRegistryFromResources(registryData.key(), registryData.codec(), dynamicOps);
        dataResult.error().ifPresent((partialResult) -> {
            throw new JsonParseException("Error loading registry data: " + partialResult.message());
        });
    }

    static RegistryAccess readFromDisk(Dynamic<?> dynamic) {
        return new ImmutableRegistryAccess((Map)REGISTRIES.keySet().stream().collect(Collectors.toMap(Function.identity(), (resourceKey) -> {
            return retrieveRegistry(resourceKey, dynamic);
        })));
    }

    static <E> Registry<E> retrieveRegistry(ResourceKey<? extends Registry<? extends E>> resourceKey, Dynamic<?> dynamic) {
        DataResult var10000 = RegistryOps.retrieveRegistry(resourceKey).codec().parse(dynamic);
        String var10001 = "" + resourceKey + " registry: ";
        Logger var10002 = LOGGER;
        Objects.requireNonNull(var10002);
        return (Registry)var10000.resultOrPartial(Util.prefix(var10001, var10002::error)).orElseThrow(() -> {
            return new IllegalStateException("Failed to get " + resourceKey + " registry");
        });
    }

    static <E> WritableRegistry<?> createRegistry(ResourceKey<? extends Registry<?>> resourceKey) {
        return new MappedRegistry(resourceKey, Lifecycle.stable(), (Function)null);
    }

    default Frozen freeze() {
        return new ImmutableRegistryAccess(this.ownedRegistries().map(RegistryEntry::freeze));
    }

    default Lifecycle allElementsLifecycle() {
        return (Lifecycle)this.ownedRegistries().map((registryEntry) -> {
            return registryEntry.value.elementsLifecycle();
        }).reduce(Lifecycle.stable(), Lifecycle::add);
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

    public static final class WritableRegistryAccess implements Writable {
        private final Map<? extends ResourceKey<? extends Registry<?>>, ? extends WritableRegistry<?>> registries;

        WritableRegistryAccess(Map<? extends ResourceKey<? extends Registry<?>>, ? extends WritableRegistry<?>> map) {
            this.registries = map;
        }

        public <E> Optional<Registry<E>> ownedRegistry(ResourceKey<? extends Registry<? extends E>> resourceKey) {
            return Optional.ofNullable((WritableRegistry)this.registries.get(resourceKey)).map((writableRegistry) -> {
                return writableRegistry;
            });
        }

        public <E> Optional<WritableRegistry<E>> ownedWritableRegistry(ResourceKey<? extends Registry<? extends E>> resourceKey) {
            return Optional.ofNullable((WritableRegistry)this.registries.get(resourceKey)).map((writableRegistry) -> {
                return writableRegistry;
            });
        }

        public Stream<RegistryEntry<?>> ownedRegistries() {
            return this.registries.entrySet().stream().map(RegistryEntry::fromMapEntry);
        }
    }

    public interface Writable extends RegistryAccess {
        <E> Optional<WritableRegistry<E>> ownedWritableRegistry(ResourceKey<? extends Registry<? extends E>> var1);

        default <E> WritableRegistry<E> ownedWritableRegistryOrThrow(ResourceKey<? extends Registry<? extends E>> resourceKey) {
            return (WritableRegistry)this.ownedWritableRegistry(resourceKey).orElseThrow(() -> {
                return new IllegalStateException("Missing registry: " + resourceKey);
            });
        }
    }

    public static final class ImmutableRegistryAccess implements Frozen {
        private final Map<? extends ResourceKey<? extends Registry<?>>, ? extends Registry<?>> registries;

        public ImmutableRegistryAccess(Map<? extends ResourceKey<? extends Registry<?>>, ? extends Registry<?>> map) {
            this.registries = Map.copyOf(map);
        }

        ImmutableRegistryAccess(Stream<RegistryEntry<?>> stream) {
            this.registries = (Map)stream.collect(ImmutableMap.toImmutableMap(RegistryEntry::key, RegistryEntry::value));
        }

        public <E> Optional<Registry<E>> ownedRegistry(ResourceKey<? extends Registry<? extends E>> resourceKey) {
            return Optional.ofNullable((Registry)this.registries.get(resourceKey)).map((registry) -> {
                return registry;
            });
        }

        public Stream<RegistryEntry<?>> ownedRegistries() {
            return this.registries.entrySet().stream().map(RegistryEntry::fromMapEntry);
        }
    }

    public static record RegistryEntry<T>(ResourceKey<? extends Registry<T>> key, Registry<T> value) {
        public RegistryEntry(ResourceKey<? extends Registry<T>> resourceKey, Registry<T> registry) {
            this.key = resourceKey;
            this.value = registry;
        }

        private static <T, R extends Registry<? extends T>> RegistryEntry<T> fromMapEntry(Map.Entry<? extends ResourceKey<? extends Registry<?>>, R> entry) {
            return fromUntyped((ResourceKey)entry.getKey(), (Registry)entry.getValue());
        }

        private static <T> RegistryEntry<T> fromHolder(Holder.Reference<? extends Registry<? extends T>> reference) {
            return fromUntyped(reference.key(), (Registry)reference.value());
        }

        private static <T> RegistryEntry<T> fromUntyped(ResourceKey<? extends Registry<?>> resourceKey, Registry<?> registry) {
            return new RegistryEntry(resourceKey, registry);
        }

        private RegistryEntry<T> freeze() {
            return new RegistryEntry(this.key, this.value.freeze());
        }

        public ResourceKey<? extends Registry<T>> key() {
            return this.key;
        }

        public Registry<T> value() {
            return this.value;
        }
    }

    public interface Frozen extends RegistryAccess {
        default Frozen freeze() {
            return this;
        }
    }
}

