package net.minecraft.core;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Sets;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.MapCodec;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.resources.RegistryDataPackCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.CrudeIncrementalIntIdentityHashBiMap;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MappedRegistry<T> extends WritableRegistry<T> {
    protected static final Logger LOGGER = LogManager.getLogger();
    protected final CrudeIncrementalIntIdentityHashBiMap<T> map = new CrudeIncrementalIntIdentityHashBiMap(256);
    protected final BiMap<ResourceLocation, T> storage = HashBiMap.create();
    private final BiMap<ResourceKey<T>, T> keyStorage = HashBiMap.create();
    private final Set<ResourceKey<T>> persistent = Sets.newIdentityHashSet();
    protected Object[] randomCache;
    private int nextId;

    public MappedRegistry(ResourceKey<? extends Registry<T>> resourceKey, Lifecycle lifecycle) {
        super(resourceKey, lifecycle);
    }

    public static <T> MapCodec<Pair<ResourceKey<T>, T>> withName(ResourceKey<? extends Registry<T>> resourceKey, MapCodec<T> mapCodec) {
        return Codec.mapPair(ResourceLocation.CODEC.xmap(ResourceKey.elementKey(resourceKey), ResourceKey::location).fieldOf("name"), mapCodec);
    }

    public static <T> MapCodec<Pair<Pair<ResourceKey<T>, Integer>, T>> withNameAndId(ResourceKey<? extends Registry<T>> resourceKey, MapCodec<T> mapCodec) {
        return Codec.mapPair(Codec.mapPair(ResourceLocation.CODEC.xmap(ResourceKey.elementKey(resourceKey), ResourceKey::location).fieldOf("name"), Codec.INT.fieldOf("id")), mapCodec);
    }

    public <V extends T> V registerMapping(int i, ResourceKey<T> resourceKey, V object) {
        this.map.addMapping(object, i);
        Validate.notNull(resourceKey);
        Validate.notNull(object);
        this.randomCache = null;
        if (this.keyStorage.containsKey(resourceKey)) {
            LOGGER.debug((String)"Adding duplicate key '{}' to registry", (Object)resourceKey);
        }

        if (this.storage.containsValue(object)) {
            LOGGER.error("Adding duplicate value '{}' to registry", object);
        }

        this.storage.put(resourceKey.location(), object);
        this.keyStorage.put(resourceKey, object);
        if (this.nextId <= i) {
            this.nextId = i + 1;
        }

        return object;
    }

    public <V extends T> V register(ResourceKey<T> resourceKey, V object) {
        return this.registerMapping(this.nextId, resourceKey, object);
    }

    @Nullable
    public ResourceLocation getKey(T object) {
        return (ResourceLocation)this.storage.inverse().get(object);
    }

    public Optional<ResourceKey<T>> getResourceKey(T object) {
        return Optional.ofNullable(this.keyStorage.inverse().get(object));
    }

    public int getId(@Nullable T object) {
        return this.map.getId(object);
    }

    @Nullable
    public T get(@Nullable ResourceKey<T> resourceKey) {
        return this.keyStorage.get(resourceKey);
    }

    @Nullable
    public T byId(int i) {
        return this.map.byId(i);
    }

    public Iterator<T> iterator() {
        return this.map.iterator();
    }

    @Nullable
    public T get(@Nullable ResourceLocation resourceLocation) {
        return this.storage.get(resourceLocation);
    }

    public Set<ResourceLocation> keySet() {
        return Collections.unmodifiableSet(this.storage.keySet());
    }

    public Set<Map.Entry<ResourceKey<T>, T>> entrySet() {
        return Collections.unmodifiableMap(this.keyStorage).entrySet();
    }

    @Nullable
    public T getRandom(Random random) {
        if (this.randomCache == null) {
            Collection<?> collection = this.storage.values();
            if (collection.isEmpty()) {
                return null;
            }

            this.randomCache = collection.toArray(new Object[collection.size()]);
        }

        return Util.getRandom(this.randomCache, random);
    }

    public boolean containsKey(ResourceLocation resourceLocation) {
        return this.storage.containsKey(resourceLocation);
    }

    public boolean containsId(int i) {
        return this.map.contains(i);
    }

    public boolean persistent(ResourceKey<T> resourceKey) {
        return this.persistent.contains(resourceKey);
    }

    public void setPersistent(ResourceKey<T> resourceKey) {
        this.persistent.add(resourceKey);
    }

    public static <T> Codec<MappedRegistry<T>> networkCodec(ResourceKey<? extends Registry<T>> resourceKey, Lifecycle lifecycle, MapCodec<T> mapCodec) {
        return withNameAndId(resourceKey, mapCodec).codec().listOf().xmap((list) -> {
            MappedRegistry<T> mappedRegistry = new MappedRegistry(resourceKey, lifecycle);
            Iterator var4 = list.iterator();

            while(var4.hasNext()) {
                Pair<Pair<ResourceKey<T>, Integer>, T> pair = (Pair)var4.next();
                mappedRegistry.registerMapping((Integer)((Pair)pair.getFirst()).getSecond(), (ResourceKey)((Pair)pair.getFirst()).getFirst(), pair.getSecond());
            }

            return mappedRegistry;
        }, (mappedRegistry) -> {
            ImmutableList.Builder<Pair<Pair<ResourceKey<T>, Integer>, T>> builder = ImmutableList.builder();
            Iterator var2 = mappedRegistry.map.iterator();

            while(var2.hasNext()) {
                T object = var2.next();
                builder.add((Object)Pair.of(Pair.of(mappedRegistry.getResourceKey(object).get(), mappedRegistry.getId(object)), object));
            }

            return builder.build();
        });
    }

    public static <T> Codec<MappedRegistry<T>> dataPackCodec(ResourceKey<? extends Registry<T>> resourceKey, Lifecycle lifecycle, MapCodec<T> mapCodec) {
        return RegistryDataPackCodec.create(resourceKey, lifecycle, mapCodec);
    }

    public static <T> Codec<MappedRegistry<T>> directCodec(ResourceKey<? extends Registry<T>> resourceKey, Lifecycle lifecycle, MapCodec<T> mapCodec) {
        return Codec.unboundedMap(ResourceLocation.CODEC.xmap(ResourceKey.elementKey(resourceKey), ResourceKey::location), mapCodec.codec()).xmap((map) -> {
            MappedRegistry<T> mappedRegistry = new MappedRegistry(resourceKey, lifecycle);
            map.forEach((resourceKeyx, object) -> {
                mappedRegistry.registerMapping(mappedRegistry.nextId, resourceKeyx, object);
                mappedRegistry.setPersistent(resourceKeyx);
            });
            return mappedRegistry;
        }, (mappedRegistry) -> {
            ImmutableMap.Builder<ResourceKey<T>, T> builder = ImmutableMap.builder();
            mappedRegistry.keyStorage.entrySet().stream().filter((entry) -> {
                return mappedRegistry.persistent((ResourceKey)entry.getKey());
            }).forEach(builder::put);
            return builder.build();
        });
    }
}

