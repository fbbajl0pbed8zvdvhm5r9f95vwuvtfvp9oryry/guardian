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
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.WritableRegistry;
import net.minecraft.server.packs.resources.ResourceManager;

public class RegistryReadOps<T> extends DelegatingOps<T> {
    private final RegistryResourceAccess resources;
    private final RegistryAccess registryAccess;
    private final Map<ResourceKey<? extends Registry<?>>, ReadCache<?>> readCache;
    private final RegistryReadOps<JsonElement> jsonOps;

    public static <T> RegistryReadOps<T> createAndLoad(DynamicOps<T> dynamicOps, ResourceManager resourceManager, RegistryAccess registryAccess) {
        return createAndLoad(dynamicOps, RegistryResourceAccess.forResourceManager(resourceManager), registryAccess);
    }

    public static <T> RegistryReadOps<T> createAndLoad(DynamicOps<T> dynamicOps, RegistryResourceAccess registryResourceAccess, RegistryAccess registryAccess) {
        RegistryReadOps<T> registryReadOps = new RegistryReadOps(dynamicOps, registryResourceAccess, registryAccess, Maps.newIdentityHashMap());
        RegistryAccess.load(registryAccess, registryReadOps);
        return registryReadOps;
    }

    public static <T> RegistryReadOps<T> create(DynamicOps<T> dynamicOps, ResourceManager resourceManager, RegistryAccess registryAccess) {
        return create(dynamicOps, RegistryResourceAccess.forResourceManager(resourceManager), registryAccess);
    }

    public static <T> RegistryReadOps<T> create(DynamicOps<T> dynamicOps, RegistryResourceAccess registryResourceAccess, RegistryAccess registryAccess) {
        return new RegistryReadOps(dynamicOps, registryResourceAccess, registryAccess, Maps.newIdentityHashMap());
    }

    private RegistryReadOps(DynamicOps<T> dynamicOps, RegistryResourceAccess registryResourceAccess, RegistryAccess registryAccess, IdentityHashMap<ResourceKey<? extends Registry<?>>, ReadCache<?>> identityHashMap) {
        super(dynamicOps);
        this.resources = registryResourceAccess;
        this.registryAccess = registryAccess;
        this.readCache = identityHashMap;
        this.jsonOps = dynamicOps == JsonOps.INSTANCE ? this : new RegistryReadOps(JsonOps.INSTANCE, registryResourceAccess, registryAccess, identityHashMap);
    }

    protected <E> DataResult<Pair<Supplier<E>, T>> decodeElement(T object, ResourceKey<? extends Registry<E>> resourceKey, Codec<E> codec, boolean bl) {
        Optional<WritableRegistry<E>> optional = this.registryAccess.ownedRegistry(resourceKey);
        if (!optional.isPresent()) {
            return DataResult.error("Unknown registry: " + resourceKey);
        } else {
            WritableRegistry<E> writableRegistry = (WritableRegistry)optional.get();
            DataResult<Pair<ResourceLocation, T>> dataResult = ResourceLocation.CODEC.decode(this.delegate, object);
            if (!dataResult.result().isPresent()) {
                return !bl ? DataResult.error("Inline definitions not allowed here") : codec.decode(this, object).map((pairx) -> {
                    return pairx.mapFirst((object) -> {
                        return () -> {
                            return object;
                        };
                    });
                });
            } else {
                Pair<ResourceLocation, T> pair = (Pair)dataResult.result().get();
                ResourceKey<E> resourceKey2 = ResourceKey.create(resourceKey, (ResourceLocation)pair.getFirst());
                return this.readAndRegisterElement(resourceKey, writableRegistry, codec, resourceKey2).map((supplier) -> {
                    return Pair.of(supplier, pair.getSecond());
                });
            }
        }
    }

    public <E> DataResult<MappedRegistry<E>> decodeElements(MappedRegistry<E> mappedRegistry, ResourceKey<? extends Registry<E>> resourceKey, Codec<E> codec) {
        Collection<ResourceKey<E>> collection = this.resources.listResources(resourceKey);
        DataResult<MappedRegistry<E>> dataResult = DataResult.success(mappedRegistry, Lifecycle.stable());

        ResourceKey resourceKey2;
        for(Iterator var6 = collection.iterator(); var6.hasNext(); dataResult = dataResult.flatMap((mappedRegistryx) -> {
            return this.readAndRegisterElement(resourceKey, mappedRegistryx, codec, resourceKey2).map((supplier) -> {
                return mappedRegistryx;
            });
        })) {
            resourceKey2 = (ResourceKey)var6.next();
        }

        return dataResult.setPartial((Object)mappedRegistry);
    }

    private <E> DataResult<Supplier<E>> readAndRegisterElement(ResourceKey<? extends Registry<E>> resourceKey, WritableRegistry<E> writableRegistry, Codec<E> codec, ResourceKey<E> resourceKey2) {
        ReadCache<E> readCache = this.readCache(resourceKey);
        DataResult<Supplier<E>> dataResult = (DataResult)readCache.values.get(resourceKey2);
        if (dataResult != null) {
            return dataResult;
        } else {
            readCache.values.put(resourceKey2, DataResult.success(createPlaceholderGetter(writableRegistry, resourceKey2)));
            Optional<DataResult<RegistryResourceAccess.ParsedEntry<E>>> optional = this.resources.parseElement(this.jsonOps, resourceKey, resourceKey2, codec);
            DataResult dataResult5;
            if (optional.isEmpty()) {
                if (writableRegistry.containsKey(resourceKey2)) {
                    dataResult5 = DataResult.success(createRegistryGetter(writableRegistry, resourceKey2), Lifecycle.stable());
                } else {
                    dataResult5 = DataResult.error("Missing referenced custom/removed registry entry for registry " + resourceKey + " named " + resourceKey2.location());
                }
            } else {
                DataResult<RegistryResourceAccess.ParsedEntry<E>> dataResult4 = (DataResult)optional.get();
                Optional<RegistryResourceAccess.ParsedEntry<E>> optional2 = dataResult4.result();
                if (optional2.isPresent()) {
                    RegistryResourceAccess.ParsedEntry<E> parsedEntry = (RegistryResourceAccess.ParsedEntry)optional2.get();
                    writableRegistry.registerOrOverride(parsedEntry.fixedId(), resourceKey2, parsedEntry.value(), dataResult4.lifecycle());
                }

                dataResult5 = dataResult4.map((parsedEntryx) -> {
                    return createRegistryGetter(writableRegistry, resourceKey2);
                });
            }

            readCache.values.put(resourceKey2, dataResult5);
            return dataResult5;
        }
    }

    private static <E> Supplier<E> createPlaceholderGetter(WritableRegistry<E> writableRegistry, ResourceKey<E> resourceKey) {
        return Suppliers.memoize(() -> {
            E object = writableRegistry.get(resourceKey);
            if (object == null) {
                throw new RuntimeException("Error during recursive registry parsing, element resolved too early: " + resourceKey);
            } else {
                return object;
            }
        });
    }

    private static <E> Supplier<E> createRegistryGetter(final Registry<E> registry, final ResourceKey<E> resourceKey) {
        return new Supplier<E>() {
            public E get() {
                return registry.get(resourceKey);
            }

            public String toString() {
                return resourceKey.toString();
            }
        };
    }

    private <E> ReadCache<E> readCache(ResourceKey<? extends Registry<E>> resourceKey) {
        return (ReadCache)this.readCache.computeIfAbsent(resourceKey, (resourceKeyx) -> {
            return new ReadCache();
        });
    }

    protected <E> DataResult<Registry<E>> registry(ResourceKey<? extends Registry<E>> resourceKey) {
        return (DataResult)this.registryAccess.ownedRegistry(resourceKey).map((writableRegistry) -> {
            return DataResult.success(writableRegistry, writableRegistry.elementsLifecycle());
        }).orElseGet(() -> {
            return DataResult.error("Unknown registry: " + resourceKey);
        });
    }

    static final class ReadCache<E> {
        final Map<ResourceKey<E>, DataResult<Supplier<E>>> values = Maps.newIdentityHashMap();
    }
}

