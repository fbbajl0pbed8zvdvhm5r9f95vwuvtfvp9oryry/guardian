package net.minecraft.resources;

import com.google.common.collect.Maps;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Lifecycle;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.WritableRegistry;

public class RegistryLoader {
    private final RegistryResourceAccess resources;
    private final Map<ResourceKey<? extends Registry<?>>, ReadCache<?>> readCache = new IdentityHashMap();

    RegistryLoader(RegistryResourceAccess registryResourceAccess) {
        this.resources = registryResourceAccess;
    }

    public <E> DataResult<? extends Registry<E>> overrideRegistryFromResources(WritableRegistry<E> writableRegistry, ResourceKey<? extends Registry<E>> resourceKey, Codec<E> codec, DynamicOps<JsonElement> dynamicOps) {
        Map<ResourceKey<E>, RegistryResourceAccess.EntryThunk<E>> map = this.resources.listResources(resourceKey);
        DataResult<WritableRegistry<E>> dataResult = DataResult.success(writableRegistry, Lifecycle.stable());

        Map.Entry entry;
        for(Iterator var7 = map.entrySet().iterator(); var7.hasNext(); dataResult = dataResult.flatMap((writableRegistryx) -> {
            return this.overrideElementFromResources(writableRegistryx, resourceKey, codec, (ResourceKey)entry.getKey(), Optional.of((RegistryResourceAccess.EntryThunk)entry.getValue()), dynamicOps).map((holder) -> {
                return writableRegistryx;
            });
        })) {
            entry = (Map.Entry)var7.next();
        }

        return dataResult.setPartial((Object)writableRegistry);
    }

    <E> DataResult<Holder<E>> overrideElementFromResources(WritableRegistry<E> writableRegistry, ResourceKey<? extends Registry<E>> resourceKey, Codec<E> codec, ResourceKey<E> resourceKey2, DynamicOps<JsonElement> dynamicOps) {
        Optional<RegistryResourceAccess.EntryThunk<E>> optional = this.resources.getResource(resourceKey2);
        return this.overrideElementFromResources(writableRegistry, resourceKey, codec, resourceKey2, optional, dynamicOps);
    }

    private <E> DataResult<Holder<E>> overrideElementFromResources(WritableRegistry<E> writableRegistry, ResourceKey<? extends Registry<E>> resourceKey, Codec<E> codec, ResourceKey<E> resourceKey2, Optional<RegistryResourceAccess.EntryThunk<E>> optional, DynamicOps<JsonElement> dynamicOps) {
        ReadCache<E> readCache = this.readCache(resourceKey);
        DataResult<Holder<E>> dataResult = (DataResult)readCache.values.get(resourceKey2);
        if (dataResult != null) {
            return dataResult;
        } else {
            Holder<E> holder = writableRegistry.getOrCreateHolderOrThrow(resourceKey2);
            readCache.values.put(resourceKey2, DataResult.success(holder));
            DataResult dataResult5;
            if (optional.isEmpty()) {
                if (writableRegistry.containsKey(resourceKey2)) {
                    dataResult5 = DataResult.success(holder, Lifecycle.stable());
                } else {
                    dataResult5 = DataResult.error("Missing referenced custom/removed registry entry for registry " + resourceKey + " named " + resourceKey2.location());
                }
            } else {
                DataResult<RegistryResourceAccess.ParsedEntry<E>> dataResult4 = ((RegistryResourceAccess.EntryThunk)optional.get()).parseElement(dynamicOps, codec);
                Optional<RegistryResourceAccess.ParsedEntry<E>> optional2 = dataResult4.result();
                if (optional2.isPresent()) {
                    RegistryResourceAccess.ParsedEntry<E> parsedEntry = (RegistryResourceAccess.ParsedEntry)optional2.get();
                    writableRegistry.registerOrOverride(parsedEntry.fixedId(), resourceKey2, parsedEntry.value(), dataResult4.lifecycle());
                }

                dataResult5 = dataResult4.map((parsedEntryx) -> {
                    return holder;
                });
            }

            readCache.values.put(resourceKey2, dataResult5);
            return dataResult5;
        }
    }

    private <E> ReadCache<E> readCache(ResourceKey<? extends Registry<E>> resourceKey) {
        return (ReadCache)this.readCache.computeIfAbsent(resourceKey, (resourceKeyx) -> {
            return new ReadCache();
        });
    }

    public Bound bind(RegistryAccess.Writable writable) {
        return new Bound(writable, this);
    }

    private static final class ReadCache<E> {
        final Map<ResourceKey<E>, DataResult<Holder<E>>> values = Maps.newIdentityHashMap();

        ReadCache() {
        }
    }

    public static record Bound(RegistryAccess.Writable access, RegistryLoader loader) {
        public Bound(RegistryAccess.Writable writable, RegistryLoader registryLoader) {
            this.access = writable;
            this.loader = registryLoader;
        }

        public <E> DataResult<? extends Registry<E>> overrideRegistryFromResources(ResourceKey<? extends Registry<E>> resourceKey, Codec<E> codec, DynamicOps<JsonElement> dynamicOps) {
            WritableRegistry<E> writableRegistry = this.access.ownedWritableRegistryOrThrow(resourceKey);
            return this.loader.overrideRegistryFromResources(writableRegistry, resourceKey, codec, dynamicOps);
        }

        public <E> DataResult<Holder<E>> overrideElementFromResources(ResourceKey<? extends Registry<E>> resourceKey, Codec<E> codec, ResourceKey<E> resourceKey2, DynamicOps<JsonElement> dynamicOps) {
            WritableRegistry<E> writableRegistry = this.access.ownedWritableRegistryOrThrow(resourceKey);
            return this.loader.overrideElementFromResources(writableRegistry, resourceKey, codec, resourceKey2, dynamicOps);
        }

        public RegistryAccess.Writable access() {
            return this.access;
        }

        public RegistryLoader loader() {
            return this.loader;
        }
    }
}

