package net.minecraft.core;

import com.google.common.collect.Iterators;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Lifecycle;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenCustomHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import org.apache.commons.lang3.Validate;
import org.slf4j.Logger;

public class MappedRegistry<T> implements WritableRegistry<T> {
    private static final Logger LOGGER = LogUtils.getLogger();
    final ResourceKey<? extends Registry<T>> key;
    private final ObjectList<Holder.Reference<T>> byId;
    private final Object2IntMap<T> toId;
    private final Map<ResourceLocation, Holder.Reference<T>> byLocation;
    private final Map<ResourceKey<T>, Holder.Reference<T>> byKey;
    private final Map<T, Holder.Reference<T>> byValue;
    private final Map<T, Lifecycle> lifecycles;
    private Lifecycle registryLifecycle;
    private volatile Map<TagKey<T>, HolderSet.Named<T>> tags;
    private boolean frozen;
    @Nullable
    private Map<T, Holder.Reference<T>> unregisteredIntrusiveHolders;
    @Nullable
    private List<Holder.Reference<T>> holdersInOrder;
    private int nextId;
    private final HolderLookup.RegistryLookup<T> lookup;

    public MappedRegistry(ResourceKey<? extends Registry<T>> resourceKey, Lifecycle lifecycle) {
        this(resourceKey, lifecycle, false);
    }

    public MappedRegistry(ResourceKey<? extends Registry<T>> resourceKey, Lifecycle lifecycle, boolean bl) {
        this.byId = new ObjectArrayList(256);
        this.toId = (Object2IntMap)Util.make(new Object2IntOpenCustomHashMap(Util.identityStrategy()), (object2IntOpenCustomHashMap) -> {
            object2IntOpenCustomHashMap.defaultReturnValue(-1);
        });
        this.byLocation = new HashMap();
        this.byKey = new HashMap();
        this.byValue = new IdentityHashMap();
        this.lifecycles = new IdentityHashMap();
        this.tags = new IdentityHashMap();
        this.lookup = new HolderLookup.RegistryLookup<T>() {
            public ResourceKey<? extends Registry<? extends T>> key() {
                return MappedRegistry.this.key;
            }

            public Lifecycle registryLifecycle() {
                return MappedRegistry.this.registryLifecycle();
            }

            public Optional<Holder.Reference<T>> get(ResourceKey<T> resourceKey) {
                return MappedRegistry.this.getHolder(resourceKey);
            }

            public Stream<Holder.Reference<T>> listElements() {
                return MappedRegistry.this.holders();
            }

            public Optional<HolderSet.Named<T>> get(TagKey<T> tagKey) {
                return MappedRegistry.this.getTag(tagKey);
            }

            public Stream<HolderSet.Named<T>> listTags() {
                return MappedRegistry.this.getTags().map(Pair::getSecond);
            }
        };
        Bootstrap.checkBootstrapCalled(() -> {
            return "registry " + resourceKey;
        });
        this.key = resourceKey;
        this.registryLifecycle = lifecycle;
        if (bl) {
            this.unregisteredIntrusiveHolders = new IdentityHashMap();
        }

    }

    public ResourceKey<? extends Registry<T>> key() {
        return this.key;
    }

    public String toString() {
        return "Registry[" + this.key + " (" + this.registryLifecycle + ")]";
    }

    private List<Holder.Reference<T>> holdersInOrder() {
        if (this.holdersInOrder == null) {
            this.holdersInOrder = this.byId.stream().filter(Objects::nonNull).toList();
        }

        return this.holdersInOrder;
    }

    private void validateWrite() {
        if (this.frozen) {
            throw new IllegalStateException("Registry is already frozen");
        }
    }

    private void validateWrite(ResourceKey<T> resourceKey) {
        if (this.frozen) {
            throw new IllegalStateException("Registry is already frozen (trying to add key " + resourceKey + ")");
        }
    }

    public Holder.Reference<T> registerMapping(int i, ResourceKey<T> resourceKey, T object, Lifecycle lifecycle) {
        this.validateWrite(resourceKey);
        Validate.notNull(resourceKey);
        Validate.notNull(object);
        if (this.byLocation.containsKey(resourceKey.location())) {
            Util.pauseInIde(new IllegalStateException("Adding duplicate key '" + resourceKey + "' to registry"));
        }

        if (this.byValue.containsKey(object)) {
            Util.pauseInIde(new IllegalStateException("Adding duplicate value '" + object + "' to registry"));
        }

        Holder.Reference reference2;
        if (this.unregisteredIntrusiveHolders != null) {
            reference2 = (Holder.Reference)this.unregisteredIntrusiveHolders.remove(object);
            if (reference2 == null) {
                throw new AssertionError("Missing intrusive holder for " + resourceKey + ":" + object);
            }

            reference2.bindKey(resourceKey);
        } else {
            reference2 = (Holder.Reference)this.byKey.computeIfAbsent(resourceKey, (resourceKeyx) -> {
                return Holder.Reference.createStandAlone(this.holderOwner(), resourceKeyx);
            });
        }

        this.byKey.put(resourceKey, reference2);
        this.byLocation.put(resourceKey.location(), reference2);
        this.byValue.put(object, reference2);
        this.byId.size(Math.max(this.byId.size(), i + 1));
        this.byId.set(i, reference2);
        this.toId.put(object, i);
        if (this.nextId <= i) {
            this.nextId = i + 1;
        }

        this.lifecycles.put(object, lifecycle);
        this.registryLifecycle = this.registryLifecycle.add(lifecycle);
        this.holdersInOrder = null;
        return reference2;
    }

    public Holder.Reference<T> register(ResourceKey<T> resourceKey, T object, Lifecycle lifecycle) {
        return this.registerMapping(this.nextId, resourceKey, object, lifecycle);
    }

    @Nullable
    public ResourceLocation getKey(T object) {
        Holder.Reference<T> reference = (Holder.Reference)this.byValue.get(object);
        return reference != null ? reference.key().location() : null;
    }

    public Optional<ResourceKey<T>> getResourceKey(T object) {
        return Optional.ofNullable((Holder.Reference)this.byValue.get(object)).map(Holder.Reference::key);
    }

    public int getId(@Nullable T object) {
        return this.toId.getInt(object);
    }

    @Nullable
    public T get(@Nullable ResourceKey<T> resourceKey) {
        return getValueFromNullable((Holder.Reference)this.byKey.get(resourceKey));
    }

    @Nullable
    public T byId(int i) {
        return i >= 0 && i < this.byId.size() ? getValueFromNullable((Holder.Reference)this.byId.get(i)) : null;
    }

    public Optional<Holder.Reference<T>> getHolder(int i) {
        return i >= 0 && i < this.byId.size() ? Optional.ofNullable((Holder.Reference)this.byId.get(i)) : Optional.empty();
    }

    public Optional<Holder.Reference<T>> getHolder(ResourceKey<T> resourceKey) {
        return Optional.ofNullable((Holder.Reference)this.byKey.get(resourceKey));
    }

    public Holder<T> wrapAsHolder(T object) {
        Holder.Reference<T> reference = (Holder.Reference)this.byValue.get(object);
        return (Holder)(reference != null ? reference : Holder.direct(object));
    }

    Holder.Reference<T> getOrCreateHolderOrThrow(ResourceKey<T> resourceKey) {
        return (Holder.Reference)this.byKey.computeIfAbsent(resourceKey, (resourceKeyx) -> {
            if (this.unregisteredIntrusiveHolders != null) {
                throw new IllegalStateException("This registry can't create new holders without value");
            } else {
                this.validateWrite(resourceKeyx);
                return Holder.Reference.createStandAlone(this.holderOwner(), resourceKeyx);
            }
        });
    }

    public int size() {
        return this.byKey.size();
    }

    public Lifecycle lifecycle(T object) {
        return (Lifecycle)this.lifecycles.get(object);
    }

    public Lifecycle registryLifecycle() {
        return this.registryLifecycle;
    }

    public Iterator<T> iterator() {
        return Iterators.transform(this.holdersInOrder().iterator(), Holder::value);
    }

    @Nullable
    public T get(@Nullable ResourceLocation resourceLocation) {
        Holder.Reference<T> reference = (Holder.Reference)this.byLocation.get(resourceLocation);
        return getValueFromNullable(reference);
    }

    @Nullable
    private static <T> T getValueFromNullable(@Nullable Holder.Reference<T> reference) {
        return reference != null ? reference.value() : null;
    }

    public Set<ResourceLocation> keySet() {
        return Collections.unmodifiableSet(this.byLocation.keySet());
    }

    public Set<ResourceKey<T>> registryKeySet() {
        return Collections.unmodifiableSet(this.byKey.keySet());
    }

    public Set<Map.Entry<ResourceKey<T>, T>> entrySet() {
        return Collections.unmodifiableSet(Maps.transformValues(this.byKey, Holder::value).entrySet());
    }

    public Stream<Holder.Reference<T>> holders() {
        return this.holdersInOrder().stream();
    }

    public Stream<Pair<TagKey<T>, HolderSet.Named<T>>> getTags() {
        return this.tags.entrySet().stream().map((entry) -> {
            return Pair.of((TagKey)entry.getKey(), (HolderSet.Named)entry.getValue());
        });
    }

    public HolderSet.Named<T> getOrCreateTag(TagKey<T> tagKey) {
        HolderSet.Named<T> named = (HolderSet.Named)this.tags.get(tagKey);
        if (named == null) {
            named = this.createTag(tagKey);
            Map<TagKey<T>, HolderSet.Named<T>> map = new IdentityHashMap(this.tags);
            map.put(tagKey, named);
            this.tags = map;
        }

        return named;
    }

    private HolderSet.Named<T> createTag(TagKey<T> tagKey) {
        return new HolderSet.Named(this.holderOwner(), tagKey);
    }

    public Stream<TagKey<T>> getTagNames() {
        return this.tags.keySet().stream();
    }

    public boolean isEmpty() {
        return this.byKey.isEmpty();
    }

    public Optional<Holder.Reference<T>> getRandom(RandomSource randomSource) {
        return Util.getRandomSafe(this.holdersInOrder(), randomSource);
    }

    public boolean containsKey(ResourceLocation resourceLocation) {
        return this.byLocation.containsKey(resourceLocation);
    }

    public boolean containsKey(ResourceKey<T> resourceKey) {
        return this.byKey.containsKey(resourceKey);
    }

    public Registry<T> freeze() {
        if (this.frozen) {
            return this;
        } else {
            this.frozen = true;
            this.byValue.forEach((object, reference) -> {
                reference.bindValue(object);
            });
            List<ResourceLocation> list = this.byKey.entrySet().stream().filter((entry) -> {
                return !((Holder.Reference)entry.getValue()).isBound();
            }).map((entry) -> {
                return ((ResourceKey)entry.getKey()).location();
            }).sorted().toList();
            if (!list.isEmpty()) {
                ResourceKey var10002 = this.key();
                throw new IllegalStateException("Unbound values in registry " + var10002 + ": " + list);
            } else {
                if (this.unregisteredIntrusiveHolders != null) {
                    if (!this.unregisteredIntrusiveHolders.isEmpty()) {
                        throw new IllegalStateException("Some intrusive holders were not registered: " + this.unregisteredIntrusiveHolders.values());
                    }

                    this.unregisteredIntrusiveHolders = null;
                }

                return this;
            }
        }
    }

    public Holder.Reference<T> createIntrusiveHolder(T object) {
        if (this.unregisteredIntrusiveHolders == null) {
            throw new IllegalStateException("This registry can't create intrusive holders");
        } else {
            this.validateWrite();
            return (Holder.Reference)this.unregisteredIntrusiveHolders.computeIfAbsent(object, (objectx) -> {
                return Holder.Reference.createIntrusive(this.asLookup(), objectx);
            });
        }
    }

    public Optional<HolderSet.Named<T>> getTag(TagKey<T> tagKey) {
        return Optional.ofNullable((HolderSet.Named)this.tags.get(tagKey));
    }

    public void bindTags(Map<TagKey<T>, List<Holder<T>>> map) {
        Map<Holder.Reference<T>, List<TagKey<T>>> map2 = new IdentityHashMap();
        this.byKey.values().forEach((reference) -> {
            map2.put(reference, new ArrayList());
        });
        map.forEach((tagKey, list) -> {
            Iterator var4 = list.iterator();

            while(var4.hasNext()) {
                Holder<T> holder = (Holder)var4.next();
                if (!holder.canSerializeIn(this.asLookup())) {
                    throw new IllegalStateException("Can't create named set " + tagKey + " containing value " + holder + " from outside registry " + this);
                }

                if (!(holder instanceof Holder.Reference)) {
                    throw new IllegalStateException("Found direct holder " + holder + " value in tag " + tagKey);
                }

                Holder.Reference<T> reference = (Holder.Reference)holder;
                ((List)map2.get(reference)).add(tagKey);
            }

        });
        Set<TagKey<T>> set = Sets.difference(this.tags.keySet(), map.keySet());
        if (!set.isEmpty()) {
            LOGGER.warn((String)"Not all defined tags for registry {} are present in data pack: {}", (Object)this.key(), (Object)set.stream().map((tagKey) -> {
                return tagKey.location().toString();
            }).sorted().collect(Collectors.joining(", ")));
        }

        Map<TagKey<T>, HolderSet.Named<T>> map3 = new IdentityHashMap(this.tags);
        map.forEach((tagKey, list) -> {
            ((HolderSet.Named)map3.computeIfAbsent(tagKey, this::createTag)).bind(list);
        });
        map2.forEach(Holder.Reference::bindTags);
        this.tags = map3;
    }

    public void resetTags() {
        this.tags.values().forEach((named) -> {
            named.bind(List.of());
        });
        this.byKey.values().forEach((reference) -> {
            reference.bindTags(Set.of());
        });
    }

    public HolderGetter<T> createRegistrationLookup() {
        this.validateWrite();
        return new HolderGetter<T>() {
            public Optional<Holder.Reference<T>> get(ResourceKey<T> resourceKey) {
                return Optional.of(this.getOrThrow(resourceKey));
            }

            public Holder.Reference<T> getOrThrow(ResourceKey<T> resourceKey) {
                return MappedRegistry.this.getOrCreateHolderOrThrow(resourceKey);
            }

            public Optional<HolderSet.Named<T>> get(TagKey<T> tagKey) {
                return Optional.of(this.getOrThrow(tagKey));
            }

            public HolderSet.Named<T> getOrThrow(TagKey<T> tagKey) {
                return MappedRegistry.this.getOrCreateTag(tagKey);
            }
        };
    }

    public HolderOwner<T> holderOwner() {
        return this.lookup;
    }

    public HolderLookup.RegistryLookup<T> asLookup() {
        return this.lookup;
    }
}

