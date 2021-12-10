package net.minecraft.resources;

import com.google.common.base.Suppliers;
import com.google.common.collect.Maps;
import com.google.gson.JsonElement;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.Lifecycle;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.WritableRegistry;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * A combination of a {@link DelegatingOps}, to do raw data reading, a {@link net.minecraft.core.RegistryAccess}, to populate, and a {@link RegistryReadOps.ResourceAccess} which represents a organized set of encoded registry data, to decode from.
 * In that sense, this ops wraps an entire encoded view of a registry, and it's companion decoding functionality, rather than being a general purpose ops.
 */
public class RegistryReadOps<T> extends DelegatingOps<T> {
    private final RegistryResourceAccess resources;
    private final RegistryAccess registryAccess;
    private final Map<ResourceKey<? extends Registry<?>>, RegistryReadOps.ReadCache<?>> readCache;
    private final RegistryReadOps<JsonElement> jsonOps;

    public static <T> RegistryReadOps<T> createAndLoad(DynamicOps<T> delegate, ResourceManager resourceManager, RegistryAccess registryAccess) {
        return createAndLoad(delegate, RegistryResourceAccess.forResourceManager(resourceManager), registryAccess);
    }

    /**
     * Creates a new {@link RegistryReadOps} with the provided resources as input. Then, loads the entirety of the resources into the provided {@code registryAccess}.
     * The {@link RegistryReadOps} is returned but can be discarded after, as all resources will have been loaded into the {@code registryAccess}.
     */
    public static <T> RegistryReadOps<T> createAndLoad(DynamicOps<T> delegate, RegistryResourceAccess resources, RegistryAccess registryAccess) {
        RegistryReadOps<T> registryReadOps = new RegistryReadOps<>(delegate, resources, registryAccess, Maps.newIdentityHashMap());
        RegistryAccess.load(registryAccess, registryReadOps);
        return registryReadOps;
    }

    public static <T> RegistryReadOps<T> create(DynamicOps<T> delegate, ResourceManager resourceManager, RegistryAccess registryAccess) {
        return create(delegate, RegistryResourceAccess.forResourceManager(resourceManager), registryAccess);
    }

    public static <T> RegistryReadOps<T> create(DynamicOps<T> delegate, RegistryResourceAccess resources, RegistryAccess registryAccess) {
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
        RegistryResourceAccess resources,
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
        ResourceKey<E> resourceKey = ResourceKey.create(registryKey, pair.getFirst());
        return this.readAndRegisterElement(registryKey, writableRegistry, elementCodec, resourceKey)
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
        Collection<ResourceKey<E>> collection = this.resources.listResources(registryKey);
        DataResult<MappedRegistry<E>> dataResult = DataResult.success(registry, Lifecycle.stable());

        for (ResourceKey<E> resourceKey : collection) {
            dataResult = dataResult.flatMap(
                mappedRegistry -> this.readAndRegisterElement(registryKey, mappedRegistry, elementCodec, resourceKey).map(element -> mappedRegistry)
            );
        }

        return dataResult.setPartial(registry);
    }

    private <E> DataResult<Supplier<E>> readAndRegisterElement(
        ResourceKey<? extends Registry<E>> resourceKey, WritableRegistry<E> writableRegistry, Codec<E> codec, ResourceKey<E> resourceKey2
    ) {
        RegistryReadOps.ReadCache<E> readCache = this.readCache(resourceKey);
        DataResult<Supplier<E>> dataResult = readCache.values.get(resourceKey2);
        if (dataResult != null) {
            return dataResult;
        }

        readCache.values.put(resourceKey2, DataResult.success(createPlaceholderGetter(writableRegistry, resourceKey2)));
        Optional<DataResult<RegistryResourceAccess.ParsedEntry<E>>> optional = this.resources.parseElement(this.jsonOps, resourceKey, resourceKey2, codec);
        DataResult<Supplier<E>> dataResult2;
        if (optional.isEmpty()) {
            if (writableRegistry.containsKey(resourceKey2)) {
                dataResult2 = DataResult.success(createRegistryGetter(writableRegistry, resourceKey2), Lifecycle.stable());
            } else {
                dataResult2 = DataResult.error(
                    "Missing referenced custom/removed registry entry for registry " + resourceKey + " named " + resourceKey2.location()
                );
            }
        } else {
            DataResult<RegistryResourceAccess.ParsedEntry<E>> dataResult4 = optional.get();
            Optional<RegistryResourceAccess.ParsedEntry<E>> optional2 = dataResult4.result();
            if (optional2.isPresent()) {
                RegistryResourceAccess.ParsedEntry<E> parsedEntry = optional2.get();
                writableRegistry.registerOrOverride(parsedEntry.fixedId(), resourceKey2, parsedEntry.value(), dataResult4.lifecycle());
            }

            dataResult2 = dataResult4.map(parsedEntryx -> createRegistryGetter(writableRegistry, resourceKey2));
        }

        readCache.values.put(resourceKey2, dataResult2);
        return dataResult2;
    }

    private static <E> Supplier<E> createPlaceholderGetter(WritableRegistry<E> writableRegistry, ResourceKey<E> resourceKey) {
        return Suppliers.memoize(() -> {
            E object = writableRegistry.get(resourceKey);
            if (object == null) {
                throw new RuntimeException("Error during recursive registry parsing, element resolved too early: " + resourceKey);
            } else {
                return (T)object;
            }
        });
    }

    private static <E> Supplier<E> createRegistryGetter(final Registry<E> registry, final ResourceKey<E> resourceKey) {
        return new Supplier<E>() {
            @Override
            public E get() {
                return registry.get(resourceKey);
            }

            @Override
            public String toString() {
                return resourceKey.toString();
            }
        };
    }

    private <E> RegistryReadOps.ReadCache<E> readCache(ResourceKey<? extends Registry<E>> registryKey) {
        return (RegistryReadOps.ReadCache<E>)this.readCache.computeIfAbsent(registryKey, resourceKey -> new RegistryReadOps.ReadCache());
    }

    protected <E> DataResult<Registry<E>> registry(ResourceKey<? extends Registry<E>> registryKey) {
        return this.registryAccess
            .ownedRegistry(registryKey)
            .map(writableRegistry -> DataResult.success(writableRegistry, writableRegistry.elementsLifecycle()))
            .orElseGet(() -> DataResult.error("Unknown registry: " + registryKey));
    }

    /**
     * This is a cheap java version of a type alias. Because {@code ReadCache<E>} is shorter than {@code Map<ResourceKey<E>, DataResult<Supplier<E>>}.
     */
    static final class ReadCache<E> {
        final Map<ResourceKey<E>, DataResult<Supplier<E>>> values = Maps.newIdentityHashMap();
    }
}

