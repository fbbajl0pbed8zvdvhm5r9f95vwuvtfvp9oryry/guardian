package net.minecraft.core;

import com.google.common.base.Predicate;
import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Iterators;
import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Function3;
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
    private final ObjectList<T> byId = new ObjectArrayList(256);
    private final Object2IntMap<T> toId = (Object2IntMap)Util.make(new Object2IntOpenCustomHashMap(Util.identityStrategy()), (object2IntOpenCustomHashMap) -> {
        object2IntOpenCustomHashMap.defaultReturnValue(-1);
    });
    private final BiMap<ResourceLocation, T> storage = HashBiMap.create();
    private final BiMap<ResourceKey<T>, T> keyStorage = HashBiMap.create();
    private final Map<T, Lifecycle> lifecycles = Maps.newIdentityHashMap();
    private Lifecycle elementsLifecycle;
    @Nullable
    protected Object[] randomCache;
    private int nextId;

    public MappedRegistry(ResourceKey<? extends Registry<T>> resourceKey, Lifecycle lifecycle) {
        super(resourceKey, lifecycle);
        this.elementsLifecycle = lifecycle;
    }

    public static <T> MapCodec<RegistryEntry<T>> withNameAndId(ResourceKey<? extends Registry<T>> resourceKey, MapCodec<T> mapCodec) {
        return RecordCodecBuilder.mapCodec((instance) -> {
            return instance.group(ResourceLocation.CODEC.xmap(ResourceKey.elementKey(resourceKey), ResourceKey::location).fieldOf("name").forGetter(RegistryEntry::key), Codec.INT.fieldOf("id").forGetter(RegistryEntry::id), mapCodec.forGetter(RegistryEntry::value)).apply(instance, (Function3)(RegistryEntry::new));
        });
    }

    public <V extends T> V registerMapping(int i, ResourceKey<T> resourceKey, V object, Lifecycle lifecycle) {
        return this.registerMapping(i, resourceKey, object, lifecycle, true);
    }

    private <V extends T> V registerMapping(int i, ResourceKey<T> resourceKey, V object, Lifecycle lifecycle, boolean bl) {
        Validate.notNull(resourceKey);
        Validate.notNull(object);
        this.byId.size(Math.max(this.byId.size(), i + 1));
        this.byId.set(i, object);
        this.toId.put(object, i);
        this.randomCache = null;
        if (bl && this.keyStorage.containsKey(resourceKey)) {
            Util.logAndPauseIfInIde("Adding duplicate key '" + resourceKey + "' to registry");
        }

        if (this.storage.containsValue(object)) {
            Util.logAndPauseIfInIde("Adding duplicate value '" + object + "' to registry");
        }

        this.storage.put(resourceKey.location(), object);
        this.keyStorage.put(resourceKey, object);
        this.lifecycles.put(object, lifecycle);
        this.elementsLifecycle = this.elementsLifecycle.add(lifecycle);
        if (this.nextId <= i) {
            this.nextId = i + 1;
        }

        return object;
    }

    public <V extends T> V register(ResourceKey<T> resourceKey, V object, Lifecycle lifecycle) {
        return this.registerMapping(this.nextId, resourceKey, object, lifecycle);
    }

    public <V extends T> V registerOrOverride(OptionalInt optionalInt, ResourceKey<T> resourceKey, V object, Lifecycle lifecycle) {
        Validate.notNull(resourceKey);
        Validate.notNull(object);
        T object2 = this.keyStorage.get(resourceKey);
        int j;
        if (object2 == null) {
            j = optionalInt.isPresent() ? optionalInt.getAsInt() : this.nextId;
        } else {
            j = this.toId.getInt(object2);
            if (optionalInt.isPresent() && optionalInt.getAsInt() != j) {
                throw new IllegalStateException("ID mismatch");
            }

            this.toId.removeInt(object2);
            this.lifecycles.remove(object2);
        }

        return this.registerMapping(j, resourceKey, object, lifecycle, false);
    }

    @Nullable
    public ResourceLocation getKey(T object) {
        return (ResourceLocation)this.storage.inverse().get(object);
    }

    public Optional<ResourceKey<T>> getResourceKey(T object) {
        return Optional.ofNullable((ResourceKey)this.keyStorage.inverse().get(object));
    }

    public int getId(@Nullable T object) {
        return this.toId.getInt(object);
    }

    @Nullable
    public T get(@Nullable ResourceKey<T> resourceKey) {
        return this.keyStorage.get(resourceKey);
    }

    @Nullable
    public T byId(int i) {
        return i >= 0 && i < this.byId.size() ? this.byId.get(i) : null;
    }

    public int size() {
        return this.storage.size();
    }

    public Lifecycle lifecycle(T object) {
        return (Lifecycle)this.lifecycles.get(object);
    }

    public Lifecycle elementsLifecycle() {
        return this.elementsLifecycle;
    }

    public Iterator<T> iterator() {
        return Iterators.filter(this.byId.iterator(), (Predicate)(Objects::nonNull));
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

    public boolean isEmpty() {
        return this.storage.isEmpty();
    }

    @Nullable
    public T getRandom(Random random) {
        if (this.randomCache == null) {
            Collection<?> collection = this.storage.values();
            if (collection.isEmpty()) {
                return null;
            }

            this.randomCache = collection.toArray((i) -> {
                return new Object[i];
            });
        }

        return Util.getRandom(this.randomCache, random);
    }

    public boolean containsKey(ResourceLocation resourceLocation) {
        return this.storage.containsKey(resourceLocation);
    }

    public boolean containsKey(ResourceKey<T> resourceKey) {
        return this.keyStorage.containsKey(resourceKey);
    }

    public static <T> Codec<MappedRegistry<T>> networkCodec(ResourceKey<? extends Registry<T>> resourceKey, Lifecycle lifecycle, Codec<T> codec) {
        return withNameAndId(resourceKey, codec.fieldOf("element")).codec().listOf().xmap((list) -> {
            MappedRegistry<T> mappedRegistry = new MappedRegistry(resourceKey, lifecycle);
            Iterator var4 = list.iterator();

            while(var4.hasNext()) {
                RegistryEntry<T> registryEntry = (RegistryEntry)var4.next();
                mappedRegistry.registerMapping(registryEntry.id(), registryEntry.key(), registryEntry.value(), lifecycle);
            }

            return mappedRegistry;
        }, (mappedRegistry) -> {
            ImmutableList.Builder<RegistryEntry<T>> builder = ImmutableList.builder();
            Iterator var2 = mappedRegistry.iterator();

            while(var2.hasNext()) {
                T object = var2.next();
                builder.add((Object)(new RegistryEntry((ResourceKey)mappedRegistry.getResourceKey(object).get(), mappedRegistry.getId(object), object)));
            }

            return builder.build();
        });
    }

    public static <T> Codec<MappedRegistry<T>> dataPackCodec(ResourceKey<? extends Registry<T>> resourceKey, Lifecycle lifecycle, Codec<T> codec) {
        return RegistryDataPackCodec.create(resourceKey, lifecycle, codec);
    }

    public static <T> Codec<MappedRegistry<T>> directCodec(ResourceKey<? extends Registry<T>> resourceKey, Lifecycle lifecycle, Codec<T> codec) {
        return Codec.unboundedMap(ResourceLocation.CODEC.xmap(ResourceKey.elementKey(resourceKey), ResourceKey::location), codec).xmap((map) -> {
            MappedRegistry<T> mappedRegistry = new MappedRegistry(resourceKey, lifecycle);
            map.forEach((resourceKeyx, object) -> {
                mappedRegistry.register(resourceKeyx, object, lifecycle);
            });
            return mappedRegistry;
        }, (mappedRegistry) -> {
            return ImmutableMap.copyOf((Map)mappedRegistry.keyStorage);
        });
    }

    static record RegistryEntry<T>(ResourceKey<T> key, int id, T value) {
        RegistryEntry(ResourceKey<T> resourceKey, int i, T object) {
            this.key = resourceKey;
            this.id = i;
            this.value = object;
        }

        public ResourceKey<T> key() {
            return this.key;
        }

        public int id() {
            return this.id;
        }

        public T value() {
            return this.value;
        }
    }
}

