package net.minecraft.core;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.google.gson.JsonParseException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.codecs.UnboundedMapCodec;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.data.BuiltinRegistries;
import net.minecraft.resources.RegistryReadOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;
import net.minecraft.world.level.levelgen.feature.structures.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.surfacebuilders.ConfiguredSurfaceBuilder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * The root level registry, essentially a registry of registries. It is also an access point, hence the name, for other dynamic registries.
 */
public abstract class RegistryAccess {
    private static final Logger LOGGER = LogManager.getLogger();
    /**
     * Metadata about all registries. Maps registry keys to a {@link RegistryData} object, which defines the codecs, and if applicable, codecs for synchronization of the registry's elements.
     */
    static final Map<ResourceKey<? extends Registry<?>>, RegistryAccess.RegistryData<?>> REGISTRIES = Util.make(() -> {
        Builder<ResourceKey<? extends Registry<?>>, RegistryAccess.RegistryData<?>> builder = ImmutableMap.builder();
        put(builder, Registry.DIMENSION_TYPE_REGISTRY, DimensionType.DIRECT_CODEC, DimensionType.DIRECT_CODEC);
        put(builder, Registry.BIOME_REGISTRY, Biome.DIRECT_CODEC, Biome.NETWORK_CODEC);
        put(builder, Registry.CONFIGURED_SURFACE_BUILDER_REGISTRY, ConfiguredSurfaceBuilder.DIRECT_CODEC);
        put(builder, Registry.CONFIGURED_CARVER_REGISTRY, ConfiguredWorldCarver.DIRECT_CODEC);
        put(builder, Registry.CONFIGURED_FEATURE_REGISTRY, ConfiguredFeature.DIRECT_CODEC);
        put(builder, Registry.CONFIGURED_STRUCTURE_FEATURE_REGISTRY, ConfiguredStructureFeature.DIRECT_CODEC);
        put(builder, Registry.PROCESSOR_LIST_REGISTRY, StructureProcessorType.DIRECT_CODEC);
        put(builder, Registry.TEMPLATE_POOL_REGISTRY, StructureTemplatePool.DIRECT_CODEC);
        put(builder, Registry.NOISE_GENERATOR_SETTINGS_REGISTRY, NoiseGeneratorSettings.DIRECT_CODEC);
        return builder.build();
    });
    /**
     * A registry access containing the builtin registries (excluding the dimension type registry).
     * When this class is loaded, this registry holder is initialized, which involves copying all elements from the builtin registries at {@link net.minecraft.data.BuiltinRegistries} into this field, which contains the static, code defined registries such as configured features, etc.
     * Early classloading of this class <strong>can cause issues</strong> because this field will not contain any elements registered to the builtin registries after classloading of {@code RegistryAccess}.
     */
    private static final RegistryAccess.RegistryHolder BUILTIN = Util.make(
        () -> {
            RegistryAccess.RegistryHolder registryHolder = new RegistryAccess.RegistryHolder();
            DimensionType.registerBuiltin(registryHolder);
            REGISTRIES.keySet()
                .stream()
                .filter(registryKey -> !registryKey.equals(Registry.DIMENSION_TYPE_REGISTRY))
                .forEach(registryKey -> copyBuiltin(registryHolder, (ResourceKey<? extends Registry<?>>)registryKey));
            return registryHolder;
        }
    );

    /**
     * Get the registry owned by this registry access. The returned value, if it exists, will be writable.
     */
    public abstract <E> Optional<WritableRegistry<E>> ownedRegistry(ResourceKey<? extends Registry<? extends E>> registryKey);

    /**
     * A variant of {@link #ownedRegistry(ResourceKey)} that throws if the registry does not exist.
     */
    public <E> WritableRegistry<E> ownedRegistryOrThrow(ResourceKey<? extends Registry<? extends E>> registryKey) {
        return this.ownedRegistry(registryKey).orElseThrow(() -> new IllegalStateException("Missing registry: " + registryKey));
    }

    /**
     * Get the registry owned by this registry access by the given key. If it doesn't exist, the default registry of registries is queried instead, which contains static registries such as blocks.
     * The returned registry can not gaurentee that it is writable here, so the return type is widened to {@code Registry<E>} instead.
     */
    public <E> Optional<? extends Registry<E>> registry(ResourceKey<? extends Registry<? extends E>> registryKey) {
        Optional<? extends Registry<E>> optional = this.ownedRegistry(registryKey);
        return optional.isPresent() ? optional : Registry.REGISTRY.getOptional(registryKey.location());
    }

    /**
     * A variant of {@link #registry(ResourceKey)} that throws if the registry does not exist.
     */
    public <E> Registry<E> registryOrThrow(ResourceKey<? extends Registry<? extends E>> registryKey) {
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

    /**
     * Creates a {@link RegistryHolder} containing the builtin vanilla registries.
     * The way it does so is a little convoluted.
     * <ol>
     * <li>It copies the contents of the noise generator settings and dimension types, directly from the {@link #BUILTIN} field. (Note that since {@link #BUILTIN} does not contain entries for dimension types the latter copy is rather pointless)</li>
     * <li>All other registry elements are serialized to JSON, and stored (including their registry int ID and lifecycles), in the {@code MemoryMap}.</li>
     * <li>A {@link net.minecraft.resources.RegistryReadOps} is created, and stores the {@code MemoryMap} as the ops' {code ResourceAccess}. The ops is then read from, which internally lists resources from the {@code ResourceAccess}, and deserializes all elements from JSON.</li>
     * </ol>
     * Despite seeming like the worlds worst deep copy, this actually has an explicit purpose: Registry elements are totally unknown to the registry - they do not expose a copy method, they can be of an arbitrary type, and more importantly, <strong>they may reference other registry elements</strong>.
     * This is a key reason why registries need to be copied in this serialize, deserialize loop, as opposed to simply copying the elements. References between registry elements need to be maintained, as the registry elements need to still point to valid elements in the overall registries.
     */
    public static RegistryAccess.RegistryHolder builtin() {
        RegistryAccess.RegistryHolder registryHolder = new RegistryAccess.RegistryHolder();
        RegistryReadOps.ResourceAccess.MemoryMap memoryMap = new RegistryReadOps.ResourceAccess.MemoryMap();

        for (RegistryAccess.RegistryData<?> registryData : REGISTRIES.values()) {
            addBuiltinElements(registryHolder, memoryMap, registryData);
        }

        RegistryReadOps.createAndLoad(JsonOps.INSTANCE, memoryMap, registryHolder);
        return registryHolder;
    }

    /**
     * Adds builtin elements from the builtin registries to the {@code destinationRegistryHolder} with several quirks.
     * The source for all builtin elements is the {@link #BUILTIN} field, which contains builtin elements of all registries excluding the dimension type registry, as they were at time this class was initialized.
     * Then, depending on the registry, one of two things will occur:
     * <ul>
     * <li>If the registry is the noise generator settings, or dimension type registry, elements will be copied (id, object, name, and lifecycle) directly into the registry of {@code destinationRegistryHolder}</li>
     * <li>However, in all other cases, the registry element is <strong>encoded into JSON</strong> and entered into the {@code destinationRegistryAccess}. The registry holder is not modified in these cases.</li>
     * </ul>
     */
    private static <E> void addBuiltinElements(
        RegistryAccess.RegistryHolder destinationRegistryHolder, RegistryReadOps.ResourceAccess.MemoryMap resourceAccess, RegistryAccess.RegistryData<E> data
    ) {
        ResourceKey<? extends Registry<E>> resourceKey = data.key();
        boolean bl = !resourceKey.equals(Registry.NOISE_GENERATOR_SETTINGS_REGISTRY) && !resourceKey.equals(Registry.DIMENSION_TYPE_REGISTRY);
        Registry<E> registry = BUILTIN.registryOrThrow(resourceKey);
        WritableRegistry<E> writableRegistry = destinationRegistryHolder.ownedRegistryOrThrow(resourceKey);

        for (Entry<ResourceKey<E>, E> entry : registry.entrySet()) {
            ResourceKey<E> resourceKey2 = entry.getKey();
            E object = entry.getValue();
            if (bl) {
                resourceAccess.add(BUILTIN, resourceKey2, data.codec(), registry.getId(object), object, registry.lifecycle(object));
            } else {
                writableRegistry.registerMapping(registry.getId(object), resourceKey2, object, registry.lifecycle(object));
            }
        }
    }

    /**
     * Copy the values of the builtin registry {@code registryKey} into the {@code destinationRegistryHolder} registry holder.
     */
    private static <R extends Registry<?>> void copyBuiltin(RegistryAccess.RegistryHolder destinationRegistryHolder, ResourceKey<R> registryKey) {
        Registry<R> registry = (Registry<R>)BuiltinRegistries.REGISTRY;
        Registry<?> registry2 = registry.getOrThrow(registryKey);
        copy(destinationRegistryHolder, registry2);
    }

    /**
     * Copy the values of the {@code sourceRegistry} into the {@code destinationRegistryHolder}
     */
    private static <E> void copy(RegistryAccess.RegistryHolder destinationRegistryHolder, Registry<E> sourceRegistry) {
        WritableRegistry<E> writableRegistry = destinationRegistryHolder.ownedRegistryOrThrow(sourceRegistry.key());

        for (Entry<ResourceKey<E>, E> entry : sourceRegistry.entrySet()) {
            E object = entry.getValue();
            writableRegistry.registerMapping(sourceRegistry.getId(object), entry.getKey(), object, sourceRegistry.lifecycle(object));
        }
    }

    /**
     * Loads all registries from the {@code ops} into the {@code destinationRegistryAccess}.
     */
    public static void load(RegistryAccess destinationRegistryAccess, RegistryReadOps<?> ops) {
        for (RegistryAccess.RegistryData<?> registryData : REGISTRIES.values()) {
            readRegistry(ops, destinationRegistryAccess, registryData);
        }
    }

    /**
     * Load, or reads, a single registry from the containing {@code ops}, into the {@code destinationRegistryAccess}.
     */
    private static <E> void readRegistry(RegistryReadOps<?> ops, RegistryAccess destinationRegistryAccess, RegistryAccess.RegistryData<E> data) {
        ResourceKey<? extends Registry<E>> resourceKey = data.key();
        MappedRegistry<E> mappedRegistry = (MappedRegistry<E>)destinationRegistryAccess.<E>ownedRegistryOrThrow(resourceKey);
        DataResult<MappedRegistry<E>> dataResult = ops.decodeElements(mappedRegistry, data.key(), data.codec());
        dataResult.error().ifPresent(error -> {
            throw new JsonParseException("Error loading registry data: " + error.message());
        });
    }

    /**
     * A small record representing metadata about a given registry.
     */
    static final class RegistryData<E> {
        private final ResourceKey<? extends Registry<E>> key;
        private final Codec<E> codec;
        @Nullable
        private final Codec<E> networkCodec;

        /**
         * @param key The registry key of this registry.
         * @param codec The codec used to serialize this registry's elements internally.
         * @param networkCodec The codec used to serialize this registry's elements when sending them to the client. This being null implies that the contents of this registry are not synchronized to client.
         */
        public RegistryData(ResourceKey<? extends Registry<E>> key, Codec<E> codec, @Nullable Codec<E> networkCodec) {
            this.key = key;
            this.codec = codec;
            this.networkCodec = networkCodec;
        }

        /**
         * @return The registry key of the registry this metadata is describing.
         */
        public ResourceKey<? extends Registry<E>> key() {
            return this.key;
        }

        /**
         * @return The codec used to serialize this registry's elements internally.
         */
        public Codec<E> codec() {
            return this.codec;
        }

        /**
         * @return The codec used to serialize this registry's elements when sending them to the client. Returns {@code null} if this registry should not be synchronized with the client.
         */
        @Nullable
        public Codec<E> networkCodec() {
            return this.networkCodec;
        }

        /**
         * @return {@code true} if this registry should be synchronized with the client.
         */
        public boolean sendToClient() {
            return this.networkCodec != null;
        }
    }

    /**
     * The default implementation of {@link RegistryAccess}, which stores it's registries in a backing map of registry keys to registries.
     */
    public static final class RegistryHolder extends RegistryAccess {
        /**
         * This is the codec used to serialize the entire contents of the builtin registries to send to client. It is built using the metadata information of {@link #REGISTRIES} in order to filter what registries to sync.
         * Internally, the codec is built as a wrapper around a {@code Map<ResourceKey<?>, Registry<?>>}.
         * Each registry that defines a network codec is wrapped with {@link net.minecraft.core.MappedRegistry.networkCodec} to create a codec which preserves id, name and element values.
         */
        public static final Codec<RegistryAccess.RegistryHolder> NETWORK_CODEC = makeNetworkCodec();
        private final Map<? extends ResourceKey<? extends Registry<?>>, ? extends MappedRegistry<?>> registries;

        private static <E> Codec<RegistryAccess.RegistryHolder> makeNetworkCodec() {
            Codec<ResourceKey<? extends Registry<E>>> codec = ResourceLocation.CODEC.xmap(ResourceKey::createRegistryKey, ResourceKey::location);
            Codec<MappedRegistry<E>> codec2 = codec.partialDispatch(
                "type",
                registry -> DataResult.success(registry.key()),
                registryKey -> getNetworkCodec((ResourceKey<? extends Registry<E>>)registryKey)
                    .map(
                        networkCodec -> MappedRegistry.networkCodec(
                            (ResourceKey<? extends Registry<E>>)registryKey, Lifecycle.experimental(), (Codec<E>)networkCodec
                        )
                    )
            );
            UnboundedMapCodec<? extends ResourceKey<? extends Registry<?>>, ? extends MappedRegistry<?>> unboundedMapCodec = Codec.unboundedMap(codec, codec2);
            return captureMap(unboundedMapCodec);
        }

        private static <K extends ResourceKey<? extends Registry<?>>, V extends MappedRegistry<?>> Codec<RegistryAccess.RegistryHolder> captureMap(
            UnboundedMapCodec<K, V> unboundedMapCodec
        ) {
            return unboundedMapCodec.xmap(
                RegistryAccess.RegistryHolder::new,
                registryHolder -> registryHolder.registries
                    .entrySet()
                    .stream()
                    .filter(entry -> RegistryAccess.REGISTRIES.get(entry.getKey()).sendToClient())
                    .collect(ImmutableMap.toImmutableMap(Entry::getKey, Entry::getValue))
            );
        }

        private static <E> DataResult<? extends Codec<E>> getNetworkCodec(ResourceKey<? extends Registry<E>> registryKey) {
            return Optional.ofNullable(RegistryAccess.REGISTRIES.get(registryKey))
                .map(data -> data.networkCodec())
                .map(DataResult::success)
                .orElseGet(() -> DataResult.error("Unknown or not serializable registry: " + registryKey));
        }

        public RegistryHolder() {
            this(RegistryAccess.REGISTRIES.keySet().stream().collect(Collectors.toMap(Function.identity(), RegistryAccess.RegistryHolder::createRegistry)));
        }

        private RegistryHolder(Map<? extends ResourceKey<? extends Registry<?>>, ? extends MappedRegistry<?>> registries) {
            this.registries = registries;
        }

        private static <E> MappedRegistry<?> createRegistry(ResourceKey<? extends Registry<?>> registryKey) {
            return new MappedRegistry<>(registryKey, Lifecycle.stable());
        }

        /**
         * Get the registry owned by this registry access. The returned value, if it exists, will be writable.
         */
        @Override
        public <E> Optional<WritableRegistry<E>> ownedRegistry(ResourceKey<? extends Registry<? extends E>> registryKey) {
            return Optional.ofNullable(this.registries.get(registryKey)).map(registry -> (WritableRegistry<E>)registry);
        }
    }
}

