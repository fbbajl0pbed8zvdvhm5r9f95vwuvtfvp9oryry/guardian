package net.minecraft.resources;

import com.google.common.base.Suppliers;
import com.google.common.collect.Maps;
import com.google.gson.JsonElement;
import com.google.gson.JsonIOException;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Encoder;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.DataResult.PartialResult;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenCustomHashMap;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.Util;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.WritableRegistry;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * A combination of a {@link DelegatingOps}, to do raw data reading, a {@link net.minecraft.core.RegistryAccess}, to populate, and a {@link RegistryReadOps.ResourceAccess} which represents a organized set of encoded registry data, to decode from.
 * In that sense, this ops wraps an entire encoded view of a registry, and it's companion decoding functionality, rather than being a general purpose ops.
 */
public class RegistryReadOps<T> extends DelegatingOps<T> {
    static final Logger LOGGER = LogManager.getLogger();
    private static final String JSON = ".json";
    private final RegistryReadOps.ResourceAccess resources;
    private final RegistryAccess registryAccess;
    private final Map<ResourceKey<? extends Registry<?>>, RegistryReadOps.ReadCache<?>> readCache;
    private final RegistryReadOps<JsonElement> jsonOps;

    public static <T> RegistryReadOps<T> createAndLoad(DynamicOps<T> delegate, ResourceManager resourceManager, RegistryAccess registryAccess) {
        return createAndLoad(delegate, RegistryReadOps.ResourceAccess.forResourceManager(resourceManager), registryAccess);
    }

    /**
     * Creates a new {@link RegistryReadOps} with the provided resources as input. Then, loads the entirety of the resources into the provided {@code registryAccess}.
     * The {@link RegistryReadOps} is returned but can be discarded after, as all resources will have been loaded into the {@code registryAccess}.
     */
    public static <T> RegistryReadOps<T> createAndLoad(DynamicOps<T> delegate, RegistryReadOps.ResourceAccess resources, RegistryAccess registryAccess) {
        RegistryReadOps<T> registryReadOps = new RegistryReadOps<>(delegate, resources, registryAccess, Maps.newIdentityHashMap());
        RegistryAccess.load(registryAccess, registryReadOps);
        return registryReadOps;
    }

    public static <T> RegistryReadOps<T> create(DynamicOps<T> delegate, ResourceManager resourceManager, RegistryAccess registryAccess) {
        return create(delegate, RegistryReadOps.ResourceAccess.forResourceManager(resourceManager), registryAccess);
    }

    public static <T> RegistryReadOps<T> create(DynamicOps<T> delegate, RegistryReadOps.ResourceAccess resources, RegistryAccess registryAccess) {
        return new RegistryReadOps<>(delegate, resources, registryAccess, Maps.newIdentityHashMap());
    }

    /**
     * @param delegate The delegate dynamic ops to use for raw data decoding.
     * @param resources The resource access. A view of an encoded set of registry data that this ops can read from.
     * @param registryAccess The destination registry access to load registry elements into, during decoding.
     * @param readCache A map from registry and element key pairs, to cached (optional) decoding results. This is used to optimize reference to registry elements that may have already been decoded.
     */
    private RegistryReadOps(
        DynamicOps<T> delegate,
        RegistryReadOps.ResourceAccess resources,
        RegistryAccess registryAccess,
        IdentityHashMap<ResourceKey<? extends Registry<?>>, RegistryReadOps.ReadCache<?>> readCache
    ) {
        super(delegate);
        this.resources = resources;
        this.registryAccess = registryAccess;
        this.readCache = readCache;
        this.jsonOps = delegate == JsonOps.INSTANCE ? this : new RegistryReadOps<>(JsonOps.INSTANCE, resources, registryAccess, readCache);
    }

    /**
     * Decodes a single element from the registry {@code registryKey}.
     * The {@code registryAccess} must own the registry, as it will be modified.
     * If inline definitions are allowed, the element may be encoded as raw data, which will be read using the {@code elementCodec} and returned without mutating the internal {@code registryAccess}.
     * In all other cases, this will read the registry element's id as a {@link net.minecraft.resources.ResourceLocation}. A supplier to the registry element will be returned, which accesses the underlying registry, or an error, if the registry element was unable to be decoded here or in previous calls.
     * 
     * @param input The input encoded registry element, either a id or an inline definition.
     * @param registryKey The registry the element might belong to.
     * @param elementCodec The codec to decode individual elements from the registry, if inline definitions are supported, or, to decode the element from the resource access.
     * @param allowInline If inline definitions that are not present in any registry are allowed here.
     */
    protected <E> DataResult<Pair<Supplier<E>, T>> decodeElement(
        T input, ResourceKey<? extends Registry<E>> registryKey, Codec<E> elementCodec, boolean allowInline
    ) {
        Optional<WritableRegistry<E>> optional = this.registryAccess.ownedRegistry(registryKey);
        if (!optional.isPresent()) {
            return DataResult.error("Unknown registry: " + registryKey);
        }

        WritableRegistry<E> writableRegistry = optional.get();
        DataResult<Pair<ResourceLocation, T>> dataResult = ResourceLocation.CODEC.decode(this.delegate, input);
        if (!dataResult.result().isPresent()) {
            return !allowInline
                ? DataResult.error("Inline definitions not allowed here")
                : elementCodec.decode(this, input).map(result -> result.mapFirst(element -> () -> (E)element));
        }

        Pair<ResourceLocation, T> pair = dataResult.result().get();
        ResourceLocation resourceLocation = pair.getFirst();
        return this.readAndRegisterElement(registryKey, writableRegistry, elementCodec, resourceLocation)
            .map(element -> Pair.of((Supplier<E>)element, pair.getSecond()));
    }

    /**
     * Decodes all elements of a given registry as per the semantics of {@link #decodeElement(Object, ResourceKey, Codec, boolean)}.
     * Lists resources internally from the resource access, and requires that they be be json files prefixed with the registry name.
     * If so, individual elements are read and registered into the registry, accumulating errors in the returned result.
     * The partial result will contain all successfully decoded and registered elements.
     * 
     * @param registry The (empty) registry to decode elements into.
     * @param registryKey The key of the registry.
     * @param elementCodec A codec used to decode individual registry elements from the resource access.
     */
    public <E> DataResult<MappedRegistry<E>> decodeElements(MappedRegistry<E> registry, ResourceKey<? extends Registry<E>> registryKey, Codec<E> elementCodec) {
        Collection<ResourceLocation> collection = this.resources.listResources(registryKey);
        DataResult<MappedRegistry<E>> dataResult = DataResult.success(registry, Lifecycle.stable());
        String string = registryKey.location().getPath() + "/";

        for (ResourceLocation resourceLocation : collection) {
            String string2 = resourceLocation.getPath();
            if (!string2.endsWith(".json")) {
                LOGGER.warn("Skipping resource {} since it is not a json file", resourceLocation);
            } else if (!string2.startsWith(string)) {
                LOGGER.warn("Skipping resource {} since it does not have a registry name prefix", resourceLocation);
            } else {
                String string3 = string2.substring(string.length(), string2.length() - ".json".length());
                ResourceLocation resourceLocation2 = new ResourceLocation(resourceLocation.getNamespace(), string3);
                dataResult = dataResult.flatMap(
                    mappedRegistry -> this.readAndRegisterElement(registryKey, mappedRegistry, elementCodec, resourceLocation2).map(element -> mappedRegistry)
                );
            }
        }

        return dataResult.setPartial(registry);
    }

    private <E> DataResult<Supplier<E>> readAndRegisterElement(
        ResourceKey<? extends Registry<E>> registryKey, final WritableRegistry<E> registry, Codec<E> elementCodec, ResourceLocation id
    ) {
        final ResourceKey<E> resourceKey = ResourceKey.create(registryKey, id);
        RegistryReadOps.ReadCache<E> readCache = this.readCache(registryKey);
        DataResult<Supplier<E>> dataResult = readCache.values.get(resourceKey);
        if (dataResult != null) {
            return dataResult;
        }

        Supplier<E> supplier = Suppliers.memoize(() -> {
            E object = registry.get(resourceKey);
            if (object == null) {
                throw new RuntimeException("Error during recursive registry parsing, element resolved too early: " + resourceKey);
            } else {
                return (T)object;
            }
        });
        readCache.values.put(resourceKey, DataResult.success(supplier));
        Optional<DataResult<Pair<E, OptionalInt>>> optional = this.resources.parseElement(this.jsonOps, registryKey, resourceKey, elementCodec);
        DataResult<Supplier<E>> dataResult2;
        if (!optional.isPresent()) {
            dataResult2 = DataResult.success(new Supplier<E>() {
                @Override
                public E get() {
                    return registry.get(resourceKey);
                }

                @Override
                public String toString() {
                    return resourceKey.toString();
                }
            }, Lifecycle.stable());
        } else {
            DataResult<Pair<E, OptionalInt>> dataResult3 = optional.get();
            Optional<Pair<E, OptionalInt>> optional2 = dataResult3.result();
            if (optional2.isPresent()) {
                Pair<E, OptionalInt> pair = optional2.get();
                registry.registerOrOverride(pair.getSecond(), resourceKey, pair.getFirst(), dataResult3.lifecycle());
            }

            dataResult2 = dataResult3.map(result -> () -> registry.get(resourceKey));
        }

        readCache.values.put(resourceKey, dataResult2);
        return dataResult2;
    }

    private <E> RegistryReadOps.ReadCache<E> readCache(ResourceKey<? extends Registry<E>> registryKey) {
        return (RegistryReadOps.ReadCache<E>)this.readCache.computeIfAbsent(registryKey, k -> new RegistryReadOps.ReadCache());
    }

    protected <E> DataResult<Registry<E>> registry(ResourceKey<? extends Registry<E>> registryKey) {
        return this.registryAccess
            .ownedRegistry(registryKey)
            .map(registry -> DataResult.success(registry, registry.elementsLifecycle()))
            .orElseGet(() -> DataResult.error("Unknown registry: " + registryKey));
    }

    /**
     * This is a cheap java version of a type alias. Because {@code ReadCache<E>} is shorter than {@code Map<ResourceKey<E>, DataResult<Supplier<E>>}.
     */
    static final class ReadCache<E> {
        final Map<ResourceKey<E>, DataResult<Supplier<E>>> values = Maps.newIdentityHashMap();
    }

    public interface ResourceAccess {
        Collection<ResourceLocation> listResources(ResourceKey<? extends Registry<?>> registryKey);

        <E> Optional<DataResult<Pair<E, OptionalInt>>> parseElement(
            DynamicOps<JsonElement> ops, ResourceKey<? extends Registry<E>> registryKey, ResourceKey<E> resourceKey, Decoder<E> decoder
        );

        static RegistryReadOps.ResourceAccess forResourceManager(final ResourceManager manager) {
            return new RegistryReadOps.ResourceAccess() {
                @Override
                public Collection<ResourceLocation> listResources(ResourceKey<? extends Registry<?>> registryKey) {
                    return manager.listResources(registryKey.location().getPath(), fileName -> fileName.endsWith(".json"));
                }

                @Override
                public <E> Optional<DataResult<Pair<E, OptionalInt>>> parseElement(
                    DynamicOps<JsonElement> ops, ResourceKey<? extends Registry<E>> registryKey, ResourceKey<E> resourceKey, Decoder<E> decoder
                ) {
                    ResourceLocation resourceLocation = resourceKey.location();
                    ResourceLocation resourceLocation2 = new ResourceLocation(
                        resourceLocation.getNamespace(), registryKey.location().getPath() + "/" + resourceLocation.getPath() + ".json"
                    );
                    if (!manager.hasResource(resourceLocation2)) {
                        return Optional.empty();
                    }

                    try (
                        Resource resource = manager.getResource(resourceLocation2);
                        Reader reader = new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8);
                    ) {
                        JsonParser jsonParser = new JsonParser();
                        JsonElement jsonElement = jsonParser.parse(reader);
                        return Optional.of(decoder.parse(ops, jsonElement).map(element -> Pair.of((E)element, OptionalInt.empty())));
                    } catch (IOException | JsonIOException | JsonSyntaxException exception) {
                        return Optional.of(DataResult.error("Failed to parse " + resourceLocation2 + " file: " + exception.getMessage()));
                    }
                }

                @Override
                public String toString() {
                    return "ResourceAccess[" + manager + "]";
                }
            };
        }

        /**
         * An in-memory, JSON serialized form of a {@link net.minecraft.core.RegistryAccess}.
         * It retains the integer IDs and lifecycles of every registry element, and is used to bridge the gap between {@link RegistryReadOps} and {@link net.minecraft.resources.RegistryWriteOps} when using the pair in conjunction to perform a deep copy of the entire registries.
         * This implements {@link ResourceAccess} as it is used as the access for a {@link RegistryReadOps} to read from, when the builtin registries are being initialized.
         */
        final class MemoryMap implements RegistryReadOps.ResourceAccess {
            private final Map<ResourceKey<?>, JsonElement> data = Maps.newIdentityHashMap();
            private final Object2IntMap<ResourceKey<?>> ids = new Object2IntOpenCustomHashMap<>(Util.identityStrategy());
            private final Map<ResourceKey<?>, Lifecycle> lifecycles = Maps.newIdentityHashMap();

            public <E> void add(
                RegistryAccess.RegistryHolder registryAccess, ResourceKey<E> resourceKey, Encoder<E> encoder, int id, E element, Lifecycle lifecycle
            ) {
                DataResult<JsonElement> dataResult = encoder.encodeStart(RegistryWriteOps.create(JsonOps.INSTANCE, registryAccess), element);
                Optional<PartialResult<JsonElement>> optional = dataResult.error();
                if (optional.isPresent()) {
                    RegistryReadOps.LOGGER.error("Error adding element: {}", optional.get().message());
                } else {
                    this.data.put(resourceKey, dataResult.result().get());
                    this.ids.put(resourceKey, id);
                    this.lifecycles.put(resourceKey, lifecycle);
                }
            }

            @Override
            public Collection<ResourceLocation> listResources(ResourceKey<? extends Registry<?>> registryKey) {
                return this.data
                    .keySet()
                    .stream()
                    .filter(resourceKey -> resourceKey.isFor(registryKey))
                    .map(
                        resourceKey -> new ResourceLocation(
                            resourceKey.location().getNamespace(), registryKey.location().getPath() + "/" + resourceKey.location().getPath() + ".json"
                        )
                    )
                    .collect(Collectors.toList());
            }

            @Override
            public <E> Optional<DataResult<Pair<E, OptionalInt>>> parseElement(
                DynamicOps<JsonElement> ops, ResourceKey<? extends Registry<E>> registryKey, ResourceKey<E> resourceKey, Decoder<E> decoder
            ) {
                JsonElement jsonElement = this.data.get(resourceKey);
                return jsonElement == null
                    ? Optional.of(DataResult.error("Unknown element: " + resourceKey))
                    : Optional.of(
                        decoder.parse(ops, jsonElement)
                            .setLifecycle(this.lifecycles.get(resourceKey))
                            .map(element -> Pair.of((E)element, OptionalInt.of(this.ids.getInt(resourceKey))))
                    );
            }
        }
    }
}

