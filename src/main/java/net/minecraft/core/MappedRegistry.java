package net.minecraft.core;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Iterators;
import com.google.common.collect.Maps;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenCustomHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Random;
import java.util.Set;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.resources.RegistryDataPackCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MappedRegistry<T> extends WritableRegistry<T> {
    protected static final Logger LOGGER = LogManager.getLogger();
    private final ObjectList<T> byId = new ObjectArrayList<>(256);
    private final Object2IntMap<T> toId = new Object2IntOpenCustomHashMap<>(Util.identityStrategy());
    private final BiMap<ResourceLocation, T> storage;
    private final BiMap<ResourceKey<T>, T> keyStorage;
    private final Map<T, Lifecycle> lifecycles;
    private Lifecycle elementsLifecycle;
    protected Object[] randomCache;
    private int nextId;

    public MappedRegistry(ResourceKey<? extends Registry<T>> resourceKey, Lifecycle lifecycle) {
        super(resourceKey, lifecycle);
        this.toId.defaultReturnValue(-1);
        this.storage = HashBiMap.create();
        this.keyStorage = HashBiMap.create();
        this.lifecycles = Maps.newIdentityHashMap();
        this.elementsLifecycle = lifecycle;
    }

    public static <T> MapCodec<MappedRegistry.RegistryEntry<T>> withNameAndId(ResourceKey<? extends Registry<T>> registryKey, MapCodec<T> mapCodec) {
        return RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    ResourceLocation.CODEC
                        .xmap(ResourceKey.elementKey(registryKey), ResourceKey::location)
                        .fieldOf("name")
                        .forGetter(registryEntry -> registryEntry.key),
                    Codec.INT.fieldOf("id").forGetter(registryEntry -> registryEntry.id),
                    mapCodec.forGetter(registryEntry -> registryEntry.value)
                )
                .apply(instance, MappedRegistry.RegistryEntry::new)
        );
    }

    @Override
    public <V extends T> V registerMapping(int id, ResourceKey<T> key, V value, Lifecycle lifecycle) {
        return this.registerMapping(id, key, value, lifecycle, true);
    }

    private <V extends T> V registerMapping(int id, ResourceKey<T> key, V value, Lifecycle lifecycle, boolean logDuplicateKeys) {
        Validate.notNull(key);
        Validate.notNull(value);
        this.byId.size(Math.max(this.byId.size(), id + 1));
        this.byId.set(id, (T)value);
        this.toId.put((T)value, id);
        this.randomCache = null;
        if (logDuplicateKeys && this.keyStorage.containsKey(key)) {
            LOGGER.debug("Adding duplicate key '{}' to registry", key);
        }

        if (this.storage.containsValue(value)) {
            LOGGER.error("Adding duplicate value '{}' to registry", value);
        }

        this.storage.put(key.location(), (T)value);
        this.keyStorage.put(key, (T)value);
        this.lifecycles.put((T)value, lifecycle);
        this.elementsLifecycle = this.elementsLifecycle.add(lifecycle);
        if (this.nextId <= id) {
            this.nextId = id + 1;
        }

        return value;
    }

    @Override
    public <V extends T> V register(ResourceKey<T> key, V value, Lifecycle lifecycle) {
        return this.registerMapping(this.nextId, key, value, lifecycle);
    }

    @Override
    public <V extends T> V registerOrOverride(OptionalInt id, ResourceKey<T> key, V value, Lifecycle lifecycle) {
        Validate.notNull(key);
        Validate.notNull(value);
        T object = this.keyStorage.get(key);
        int i;
        if (object == null) {
            i = id.isPresent() ? id.getAsInt() : this.nextId;
        } else {
            i = this.toId.getInt(object);
            if (id.isPresent() && id.getAsInt() != i) {
                throw new IllegalStateException("ID mismatch");
            }

            this.toId.removeInt(object);
            this.lifecycles.remove(object);
        }

        return this.registerMapping(i, key, value, lifecycle, false);
    }

    /**
     * @return the name used to identify the given object within this registry or {@code null} if the object is not within this registry
     */
    @Nullable
    @Override
    public ResourceLocation getKey(T value) {
        return this.storage.inverse().get(value);
    }

    @Override
    public Optional<ResourceKey<T>> getResourceKey(T value) {
        return Optional.ofNullable(this.keyStorage.inverse().get(value));
    }

    /**
     * @return the integer ID used to identify the given object
     */
    @Override
    public int getId(@Nullable T value) {
        return this.toId.getInt(value);
    }

    @Nullable
    @Override
    public T get(@Nullable ResourceKey<T> key) {
        return this.keyStorage.get(key);
    }

    @Nullable
    @Override
    public T byId(int id) {
        return id >= 0 && id < this.byId.size() ? this.byId.get(id) : null;
    }

    @Override
    public Lifecycle lifecycle(T value) {
        return this.lifecycles.get(value);
    }

    @Override
    public Lifecycle elementsLifecycle() {
        return this.elementsLifecycle;
    }

    @Override
    public Iterator<T> iterator() {
        return Iterators.filter(this.byId.iterator(), Objects::nonNull);
    }

    @Nullable
    @Override
    public T get(@Nullable ResourceLocation name) {
        return this.storage.get(name);
    }

    /**
     * @return all keys in this registry
     */
    @Override
    public Set<ResourceLocation> keySet() {
        return Collections.unmodifiableSet(this.storage.keySet());
    }

    @Override
    public Set<Entry<ResourceKey<T>, T>> entrySet() {
        return Collections.unmodifiableMap(this.keyStorage).entrySet();
    }

    @Override
    public boolean isEmpty() {
        return this.storage.isEmpty();
    }

    @Nullable
    @Override
    public T getRandom(Random random) {
        if (this.randomCache == null) {
            Collection<?> collection = this.storage.values();
            if (collection.isEmpty()) {
                return null;
            }

            this.randomCache = collection.toArray(new Object[collection.size()]);
        }

        return Util.getRandom((T[])this.randomCache, random);
    }

    @Override
    public boolean containsKey(ResourceLocation name) {
        return this.storage.containsKey(name);
    }

    @Override
    public boolean containsKey(ResourceKey<T> key) {
        return this.keyStorage.containsKey(key);
    }

    public static <T> Codec<MappedRegistry<T>> networkCodec(ResourceKey<? extends Registry<T>> registryKey, Lifecycle lifecycle, Codec<T> codec) {
        return withNameAndId(registryKey, codec.fieldOf("element")).codec().listOf().xmap(list -> {
            MappedRegistry<T> mappedRegistry = new MappedRegistry<>(registryKey, lifecycle);

            for (MappedRegistry.RegistryEntry<T> registryEntry : list) {
                mappedRegistry.registerMapping(registryEntry.id, registryEntry.key, registryEntry.value, lifecycle);
            }

            return mappedRegistry;
        }, mappedRegistry -> {
            Builder<MappedRegistry.RegistryEntry<T>> builder = ImmutableList.builder();

            for (T object : mappedRegistry) {
                builder.add(new MappedRegistry.RegistryEntry<>(mappedRegistry.getResourceKey(object).get(), mappedRegistry.getId(object), object));
            }

            return builder.build();
        });
    }

    public static <T> Codec<MappedRegistry<T>> dataPackCodec(ResourceKey<? extends Registry<T>> registryKey, Lifecycle lifecycle, Codec<T> mapCodec) {
        return RegistryDataPackCodec.create(registryKey, lifecycle, mapCodec);
    }

    public static <T> Codec<MappedRegistry<T>> directCodec(ResourceKey<? extends Registry<T>> registryKey, Lifecycle lifecycle, Codec<T> mapCodec) {
        return Codec.unboundedMap(ResourceLocation.CODEC.xmap(ResourceKey.elementKey(registryKey), ResourceKey::location), mapCodec).xmap(map -> {
            MappedRegistry<T> mappedRegistry = new MappedRegistry<>(registryKey, lifecycle);
            map.forEach((resourceKey, object) -> mappedRegistry.register((ResourceKey<T>)resourceKey, object, lifecycle));
            return mappedRegistry;
        }, mappedRegistry -> ImmutableMap.copyOf(mappedRegistry.keyStorage));
    }

    public static class RegistryEntry<T> {
        public final ResourceKey<T> key;
        public final int id;
        public final T value;

        public RegistryEntry(ResourceKey<T> key, int id, T value) {
            this.key = key;
            this.id = id;
            this.value = value;
        }
    }
}

