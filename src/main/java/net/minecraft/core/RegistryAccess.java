package net.minecraft.core;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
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
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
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

/**
 * The root level registry, essentially a registry of registries. It is also an access point, hence the name, for other dynamic registries.
 */
public interface RegistryAccess {
    Logger LOGGER = LogUtils.getLogger();
    /**
     * Metadata about all registries. Maps registry keys to a {@link RegistryData} object, which defines the codecs, and if applicable, codecs for synchronization of the registry's elements.
     */
    Map<ResourceKey<? extends Registry<?>>, RegistryAccess.RegistryData<?>> REGISTRIES = Util.make(() -> {
        Builder<ResourceKey<? extends Registry<?>>, RegistryAccess.RegistryData<?>> builder = ImmutableMap.builder();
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
    /**
     * A registry access containing the builtin registries (excluding the dimension type registry).
     * When this class is loaded, this registry holder is initialized, which involves copying all elements from the builtin registries at {@link net.minecraft.data.BuiltinRegistries} into this field, which contains the static, code defined registries such as configured features, etc.
     * Early classloading of this class <strong>can cause issues</strong> because this field will not contain any elements registered to the builtin registries after classloading of {@code RegistryAccess}.
     */
    Supplier<RegistryAccess.Frozen> BUILTIN = Suppliers.memoize(() -> builtinCopy().freeze());

    /**
     * Get the registry owned by this registry access. The returned value, if it exists, will be writable.
     */
    <E> Optional<Registry<E>> ownedRegistry(ResourceKey<? extends Registry<? extends E>> registryKey);

    default <E> Registry<E> ownedRegistryOrThrow(ResourceKey<? extends Registry<? extends E>> resourceKey) {
        return this.ownedRegistry(resourceKey).orElseThrow(() -> new IllegalStateException("Missing registry: " + resourceKey));
    }

    /**
     * Get the registry owned by this registry access by the given key. If it doesn't exist, the default registry of registries is queried instead, which contains static registries such as blocks.
     * The returned registry can not guarantee that it is writable here, so the return type is widened to {@code Registry<E>} instead.
     */
    default <E> Optional<? extends Registry<E>> registry(ResourceKey<? extends Registry<? extends E>> registryKey) {
        Optional<? extends Registry<E>> optional = this.ownedRegistry(registryKey);
        return optional.isPresent() ? optional : Registry.REGISTRY.getOptional(registryKey.location());
    }

    /**
     * A variant of {@link #registry(ResourceKey)} that throws if the registry does not exist.
     */
    default <E> Registry<E> registryOrThrow(ResourceKey<? extends Registry<? extends E>> registryKey) {
        return (Registry<E>)this.registry(registryKey).orElseThrow(() -> new IllegalStateException("Missing registry: " + registryKey));
    }

    private static <E> void put(
        Builder<ResourceKey<? extends Registry<?>>, RegistryAccess.RegistryData<?>> builder,
        ResourceKey<? extends Registry<E>> registryKey,
        Codec<E> elementCodec
    ) {
        builder.put(registryKey, new RegistryAccess.RegistryData<>(registryKey, elementCodec, null));
    }

    private static <E> void put(
        Builder<ResourceKey<? extends Registry<?>>, RegistryAccess.RegistryData<?>> builder,
        ResourceKey<? extends Registry<E>> registryKey,
        Codec<E> elementCodec,
        Codec<E> networkCodec
    ) {
        builder.put(registryKey, new RegistryAccess.RegistryData<>(registryKey, elementCodec, networkCodec));
    }

    static Iterable<RegistryAccess.RegistryData<?>> knownRegistries() {
        return REGISTRIES.values();
    }

    Stream<RegistryAccess.RegistryEntry<?>> ownedRegistries();

    private static Stream<RegistryAccess.RegistryEntry<Object>> globalRegistries() {
        return Registry.REGISTRY.holders().map(RegistryAccess.RegistryEntry::fromHolder);
    }

    default Stream<RegistryAccess.RegistryEntry<?>> registries() {
        return Stream.concat(this.ownedRegistries(), globalRegistries());
    }

    default Stream<RegistryAccess.RegistryEntry<?>> networkSafeRegistries() {
        return Stream.concat(this.ownedNetworkableRegistries(), globalRegistries());
    }

    private static <E> Codec<RegistryAccess> makeNetworkCodec() {
        Codec<ResourceKey<? extends Registry<E>>> codec = ResourceLocation.CODEC.xmap(ResourceKey::createRegistryKey, ResourceKey::location);
        Codec<Registry<E>> codec2 = codec.partialDispatch(
            "type",
            registry -> DataResult.success(registry.key()),
            resourceKey -> getNetworkCodec((ResourceKey<? extends Registry<E>>)resourceKey)
                .map(codecx -> RegistryCodecs.networkCodec((ResourceKey<? extends Registry<E>>)resourceKey, Lifecycle.experimental(), codecx))
        );
        UnboundedMapCodec<? extends ResourceKey<? extends Registry<?>>, ? extends Registry<?>> unboundedMapCodec = Codec.unboundedMap(codec, codec2);
        return captureMap(unboundedMapCodec);
    }

    private static <K extends ResourceKey<? extends Registry<?>>, V extends Registry<?>> Codec<RegistryAccess> captureMap(UnboundedMapCodec<K, V> codec) {
        return codec.xmap(
            RegistryAccess.ImmutableRegistryAccess::new,
            registryAccess -> registryAccess.ownedNetworkableRegistries()
                .collect(ImmutableMap.toImmutableMap(registryEntry -> registryEntry.key(), registryEntry -> registryEntry.value()))
        );
    }

    private Stream<RegistryAccess.RegistryEntry<?>> ownedNetworkableRegistries() {
        return this.ownedRegistries().filter(registryEntry -> REGISTRIES.get(registryEntry.key).sendToClient());
    }

    private static <E> DataResult<? extends Codec<E>> getNetworkCodec(ResourceKey<? extends Registry<E>> key) {
        return Optional.ofNullable(REGISTRIES.get(key))
            .map(registryData -> registryData.networkCodec())
            .map(DataResult::success)
            .orElseGet(() -> DataResult.error("Unknown or not serializable registry: " + key));
    }

    private static Map<ResourceKey<? extends Registry<?>>, ? extends WritableRegistry<?>> createFreshRegistries() {
        return REGISTRIES.keySet().stream().collect(Collectors.toMap(Function.identity(), RegistryAccess::createRegistry));
    }

    private static RegistryAccess.Writable blankWriteable() {
        return new RegistryAccess.WritableRegistryAccess(createFreshRegistries());
    }

    static RegistryAccess.Frozen fromRegistryOfRegistries(final Registry<? extends Registry<?>> registryOfRegistries) {
        return new RegistryAccess.Frozen() {
            @Override
            public <T> Optional<Registry<T>> ownedRegistry(ResourceKey<? extends Registry<? extends T>> registryKey) {
                Registry<Registry<T>> registry = (Registry<Registry<T>>)registryOfRegistries;
                return registry.getOptional((ResourceKey<Registry<T>>)registryKey);
            }

            @Override
            public Stream<RegistryAccess.RegistryEntry<?>> ownedRegistries() {
                return registryOfRegistries.entrySet().stream().map(RegistryAccess.RegistryEntry::fromMapEntry);
            }
        };
    }

    static RegistryAccess.Writable builtinCopy() {
        RegistryAccess.Writable writable = blankWriteable();
        RegistryResourceAccess.InMemoryStorage inMemoryStorage = new RegistryResourceAccess.InMemoryStorage();

        for (Entry<ResourceKey<? extends Registry<?>>, RegistryAccess.RegistryData<?>> entry : REGISTRIES.entrySet()) {
            addBuiltinElements(inMemoryStorage, entry.getValue());
        }

        RegistryOps.createAndLoad(JsonOps.INSTANCE, writable, inMemoryStorage);
        return writable;
    }

    private static <E> void addBuiltinElements(RegistryResourceAccess.InMemoryStorage destinationRegistryHolder, RegistryAccess.RegistryData<E> data) {
        ResourceKey<? extends Registry<E>> resourceKey = data.key();
        Registry<E> registry = BuiltinRegistries.ACCESS.registryOrThrow(resourceKey);

        for (Entry<ResourceKey<E>, E> entry : registry.entrySet()) {
            ResourceKey<E> resourceKey2 = entry.getKey();
            E object = entry.getValue();
            destinationRegistryHolder.add(BuiltinRegistries.ACCESS, resourceKey2, data.codec(), registry.getId(object), object, registry.lifecycle(object));
        }
    }

    static void load(RegistryAccess.Writable writable, DynamicOps<JsonElement> dynamicOps, RegistryLoader loader) {
        RegistryLoader.Bound bound = loader.bind(writable);

        for (RegistryAccess.RegistryData<?> registryData : REGISTRIES.values()) {
            readRegistry(dynamicOps, bound, registryData);
        }
    }

    private static <E> void readRegistry(DynamicOps<JsonElement> dynamicOps, RegistryLoader.Bound bound, RegistryAccess.RegistryData<E> registryData) {
        DataResult<? extends Registry<E>> dataResult = bound.overrideRegistryFromResources(registryData.key(), registryData.codec(), dynamicOps);
        dataResult.error().ifPresent(partialResult -> {
            throw new JsonParseException("Error loading registry data: " + partialResult.message());
        });
    }

    static RegistryAccess readFromDisk(Dynamic<?> dynamic) {
        return new RegistryAccess.ImmutableRegistryAccess(
            REGISTRIES.keySet()
                .stream()
                .collect(Collectors.toMap(Function.identity(), resourceKey -> retrieveRegistry((ResourceKey<? extends Registry<?>>)resourceKey, dynamic)))
        );
    }

    static <E> Registry<E> retrieveRegistry(ResourceKey<? extends Registry<? extends E>> resourceKey, Dynamic<?> dynamic) {
        return RegistryOps.retrieveRegistry(resourceKey)
            .codec()
            .parse(dynamic)
            .resultOrPartial(Util.prefix(resourceKey + " registry: ", LOGGER::error))
            .orElseThrow(() -> new IllegalStateException("Failed to get " + resourceKey + " registry"));
    }

    static <E> WritableRegistry<?> createRegistry(ResourceKey<? extends Registry<?>> registryKey) {
        return new MappedRegistry<>(registryKey, Lifecycle.stable(), null);
    }

    default RegistryAccess.Frozen freeze() {
        return new RegistryAccess.ImmutableRegistryAccess(this.ownedRegistries().map(RegistryAccess.RegistryEntry::freeze));
    }

    default Lifecycle allElementsLifecycle() {
        return this.ownedRegistries().map(registryEntry -> registryEntry.value.elementsLifecycle()).reduce(Lifecycle.stable(), Lifecycle::add);
    }

    interface Frozen extends RegistryAccess {
        @Override
        default RegistryAccess.Frozen freeze() {
            return this;
        }
    }

    final class ImmutableRegistryAccess implements RegistryAccess.Frozen {
        private final Map<? extends ResourceKey<? extends Registry<?>>, ? extends Registry<?>> registries;

        public ImmutableRegistryAccess(Map<? extends ResourceKey<? extends Registry<?>>, ? extends Registry<?>> registries) {
            this.registries = Map.copyOf(registries);
        }

        ImmutableRegistryAccess(Stream<RegistryAccess.RegistryEntry<?>> registries) {
            this.registries = registries.collect(ImmutableMap.toImmutableMap(RegistryAccess.RegistryEntry::key, RegistryAccess.RegistryEntry::value));
        }

        /**
         * Get the registry owned by this registry access. The returned value, if it exists, will be writable.
         */
        @Override
        public <E> Optional<Registry<E>> ownedRegistry(ResourceKey<? extends Registry<? extends E>> registryKey) {
            return Optional.ofNullable(this.registries.get(registryKey)).map(registry -> (Registry<E>)registry);
        }

        @Override
        public Stream<RegistryAccess.RegistryEntry<?>> ownedRegistries() {
            return this.registries.entrySet().stream().map(RegistryAccess.RegistryEntry::fromMapEntry);
        }
    }

    /**
     * A small record representing metadata about a given registry.
     */
    record RegistryData<E>(ResourceKey<? extends Registry<E>> key, Codec<E> codec, @Nullable Codec<E> networkCodec) {
        /**
         * @return {@code true} if this registry should be synchronized with the client.
         */
        public boolean sendToClient() {
            return this.networkCodec != null;
        }
    }

    record RegistryEntry<T>(ResourceKey<? extends Registry<T>> key, Registry<T> value) {
        private static <T, R extends Registry<? extends T>> RegistryAccess.RegistryEntry<T> fromMapEntry(
            Entry<? extends ResourceKey<? extends Registry<?>>, R> mapEntry
        ) {
            return fromUntyped((ResourceKey<? extends Registry<?>>)mapEntry.getKey(), mapEntry.getValue());
        }

        private static <T> RegistryAccess.RegistryEntry<T> fromHolder(Holder.Reference<? extends Registry<? extends T>> holder) {
            return fromUntyped(holder.key(), (Registry<?>)holder.value());
        }

        private static <T> RegistryAccess.RegistryEntry<T> fromUntyped(ResourceKey<? extends Registry<?>> key, Registry<?> value) {
            return new RegistryAccess.RegistryEntry<>((ResourceKey<? extends Registry<T>>)key, (Registry<T>)value);
        }

        private RegistryAccess.RegistryEntry<T> freeze() {
            return new RegistryAccess.RegistryEntry<>(this.key, this.value.freeze());
        }
    }

    interface Writable extends RegistryAccess {
        <E> Optional<WritableRegistry<E>> ownedWritableRegistry(ResourceKey<? extends Registry<? extends E>> registryKey);

        default <E> WritableRegistry<E> ownedWritableRegistryOrThrow(ResourceKey<? extends Registry<? extends E>> registryKey) {
            return this.ownedWritableRegistry(registryKey).orElseThrow(() -> new IllegalStateException("Missing registry: " + registryKey));
        }
    }

    final class WritableRegistryAccess implements RegistryAccess.Writable {
        private final Map<? extends ResourceKey<? extends Registry<?>>, ? extends WritableRegistry<?>> registries;

        WritableRegistryAccess(Map<? extends ResourceKey<? extends Registry<?>>, ? extends WritableRegistry<?>> registries) {
            this.registries = registries;
        }

        /**
         * Get the registry owned by this registry access. The returned value, if it exists, will be writable.
         */
        @Override
        public <E> Optional<Registry<E>> ownedRegistry(ResourceKey<? extends Registry<? extends E>> registryKey) {
            return Optional.ofNullable(this.registries.get(registryKey)).map(writableRegistry -> (Registry<E>)writableRegistry);
        }

        @Override
        public <E> Optional<WritableRegistry<E>> ownedWritableRegistry(ResourceKey<? extends Registry<? extends E>> registryKey) {
            return Optional.ofNullable(this.registries.get(registryKey)).map(writableRegistry -> (WritableRegistry<E>)writableRegistry);
        }

        @Override
        public Stream<RegistryAccess.RegistryEntry<?>> ownedRegistries() {
            return this.registries.entrySet().stream().map(RegistryAccess.RegistryEntry::fromMapEntry);
        }
    }
}

