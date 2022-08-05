package net.minecraft.core;

import com.google.common.collect.Iterators;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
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
import java.util.OptionalInt;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import org.apache.commons.lang3.Validate;
import org.slf4j.Logger;

public class MappedRegistry<T> extends WritableRegistry<T> {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final ObjectList<Holder.Reference<T>> byId = new ObjectArrayList<>(256);
    private final Object2IntMap<T> toId = Util.make(
        new Object2IntOpenCustomHashMap<>(Util.identityStrategy()), object2IntOpenCustomHashMap -> object2IntOpenCustomHashMap.defaultReturnValue(-1)
    );
    private final Map<ResourceLocation, Holder.Reference<T>> byLocation = new HashMap<>();
    private final Map<ResourceKey<T>, Holder.Reference<T>> byKey = new HashMap<>();
    private final Map<T, Holder.Reference<T>> byValue = new IdentityHashMap<>();
    private final Map<T, Lifecycle> lifecycles = new IdentityHashMap<>();
    private Lifecycle elementsLifecycle;
    private volatile Map<TagKey<T>, HolderSet.Named<T>> tags = new IdentityHashMap<>();
    private boolean frozen;
    @Nullable
    private final Function<T, Holder.Reference<T>> customHolderProvider;
    @Nullable
    private Map<T, Holder.Reference<T>> intrusiveHolderCache;
    @Nullable
    private List<Holder.Reference<T>> holdersInOrder;
    private int nextId;

    public MappedRegistry(ResourceKey<? extends Registry<T>> key, Lifecycle lifecycle, @Nullable Function<T, Holder.Reference<T>> customHolderProvider) {
        super(key, lifecycle);
        this.elementsLifecycle = lifecycle;
        this.customHolderProvider = customHolderProvider;
        if (customHolderProvider != null) {
            this.intrusiveHolderCache = new IdentityHashMap<>();
        }
    }

    private List<Holder.Reference<T>> holdersInOrder() {
        if (this.holdersInOrder == null) {
            this.holdersInOrder = this.byId.stream().filter(Objects::nonNull).toList();
        }

        return this.holdersInOrder;
    }

    private void validateWrite(ResourceKey<T> key) {
        if (this.frozen) {
            throw new IllegalStateException("Registry is already frozen (trying to add key " + key + ")");
        }
    }

    @Override
    public Holder<T> registerMapping(int id, ResourceKey<T> key, T value, Lifecycle lifecycle) {
        return this.registerMapping(id, key, value, lifecycle, true);
    }

    private Holder<T> registerMapping(int id, ResourceKey<T> key, T value, Lifecycle lifecycle, boolean logDuplicateKeys) {
        this.validateWrite(key);
        Validate.notNull(key);
        Validate.notNull(value);
        this.byId.size(Math.max(this.byId.size(), id + 1));
        this.toId.put(value, id);
        this.holdersInOrder = null;
        if (logDuplicateKeys && this.byKey.containsKey(key)) {
            Util.logAndPauseIfInIde("Adding duplicate key '" + key + "' to registry");
        }

        if (this.byValue.containsKey(value)) {
            Util.logAndPauseIfInIde("Adding duplicate value '" + value + "' to registry");
        }

        this.lifecycles.put(value, lifecycle);
        this.elementsLifecycle = this.elementsLifecycle.add(lifecycle);
        if (this.nextId <= id) {
            this.nextId = id + 1;
        }

        Holder.Reference<T> reference;
        if (this.customHolderProvider != null) {
            reference = this.customHolderProvider.apply(value);
            Holder.Reference<T> reference2 = this.byKey.put(key, reference);
            if (reference2 != null && reference2 != reference) {
                throw new IllegalStateException("Invalid holder present for key " + key);
            }
        } else {
            reference = this.byKey.computeIfAbsent(key, resourceKey -> Holder.Reference.createStandAlone(this, (ResourceKey<T>)resourceKey));
        }

        this.byLocation.put(key.location(), reference);
        this.byValue.put(value, reference);
        reference.bind(key, value);
        this.byId.set(id, reference);
        return reference;
    }

    @Override
    public Holder<T> register(ResourceKey<T> key, T value, Lifecycle lifecycle) {
        return this.registerMapping(this.nextId, key, value, lifecycle);
    }

    @Override
    public Holder<T> registerOrOverride(OptionalInt id, ResourceKey<T> key, T value, Lifecycle lifecycle) {
        this.validateWrite(key);
        Validate.notNull(key);
        Validate.notNull(value);
        Holder<T> holder = this.byKey.get(key);
        T object = holder != null && holder.isBound() ? holder.value() : null;
        int i;
        if (object == null) {
            i = id.orElse(this.nextId);
        } else {
            i = this.toId.getInt(object);
            if (id.isPresent() && id.getAsInt() != i) {
                throw new IllegalStateException("ID mismatch");
            }

            this.lifecycles.remove(object);
            this.toId.removeInt(object);
            this.byValue.remove(object);
        }

        return this.registerMapping(i, key, value, lifecycle, false);
    }

    /**
     * @return the name used to identify the given object within this registry or {@code null} if the object is not within this registry
     */
    @Nullable
    @Override
    public ResourceLocation getKey(T value) {
        Holder.Reference<T> reference = this.byValue.get(value);
        return reference != null ? reference.key().location() : null;
    }

    @Override
    public Optional<ResourceKey<T>> getResourceKey(T value) {
        return Optional.ofNullable(this.byValue.get(value)).map(Holder.Reference::key);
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
        return getValueFromNullable(this.byKey.get(key));
    }

    @Nullable
    @Override
    public T byId(int id) {
        return id >= 0 && id < this.byId.size() ? getValueFromNullable(this.byId.get(id)) : null;
    }

    @Override
    public Optional<Holder<T>> getHolder(int id) {
        return id >= 0 && id < this.byId.size() ? Optional.ofNullable(this.byId.get(id)) : Optional.empty();
    }

    @Override
    public Optional<Holder<T>> getHolder(ResourceKey<T> key) {
        return Optional.ofNullable(this.byKey.get(key));
    }

    @Override
    public Holder<T> getOrCreateHolderOrThrow(ResourceKey<T> key) {
        return this.byKey.computeIfAbsent(key, resourceKey -> {
            if (this.customHolderProvider != null) {
                throw new IllegalStateException("This registry can't create new holders without value");
            }

            this.validateWrite((ResourceKey<T>)resourceKey);
            return Holder.Reference.createStandAlone(this, (ResourceKey<T>)resourceKey);
        });
    }

    @Override
    public DataResult<Holder<T>> getOrCreateHolder(ResourceKey<T> key) {
        Holder.Reference<T> reference = this.byKey.get(key);
        if (reference == null) {
            if (this.customHolderProvider != null) {
                return DataResult.error("This registry can't create new holders without value (requested key: " + key + ")");
            }

            if (this.frozen) {
                return DataResult.error("Registry is already frozen (requested key: " + key + ")");
            }

            reference = Holder.Reference.createStandAlone(this, key);
            this.byKey.put(key, reference);
        }

        return DataResult.success(reference);
    }

    @Override
    public int size() {
        return this.byKey.size();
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
        return Iterators.transform(this.holdersInOrder().iterator(), Holder::value);
    }

    @Nullable
    @Override
    public T get(@Nullable ResourceLocation name) {
        Holder.Reference<T> reference = this.byLocation.get(name);
        return getValueFromNullable(reference);
    }

    @Nullable
    private static <T> T getValueFromNullable(@Nullable Holder.Reference<T> reference) {
        return reference != null ? reference.value() : null;
    }

    /**
     * @return all keys in this registry
     */
    @Override
    public Set<ResourceLocation> keySet() {
        return Collections.unmodifiableSet(this.byLocation.keySet());
    }

    @Override
    public Set<ResourceKey<T>> registryKeySet() {
        return Collections.unmodifiableSet(this.byKey.keySet());
    }

    @Override
    public Set<Entry<ResourceKey<T>, T>> entrySet() {
        return Collections.unmodifiableSet(Maps.transformValues(this.byKey, Holder::value).entrySet());
    }

    @Override
    public Stream<Holder.Reference<T>> holders() {
        return this.holdersInOrder().stream();
    }

    @Override
    public boolean isKnownTagName(TagKey<T> key) {
        return this.tags.containsKey(key);
    }

    @Override
    public Stream<Pair<TagKey<T>, HolderSet.Named<T>>> getTags() {
        return this.tags.entrySet().stream().map(entry -> Pair.of(entry.getKey(), entry.getValue()));
    }

    @Override
    public HolderSet.Named<T> getOrCreateTag(TagKey<T> key) {
        HolderSet.Named<T> named = this.tags.get(key);
        if (named == null) {
            named = this.createTag(key);
            Map<TagKey<T>, HolderSet.Named<T>> map = new IdentityHashMap<>(this.tags);
            map.put(key, named);
            this.tags = map;
        }

        return named;
    }

    private HolderSet.Named<T> createTag(TagKey<T> key) {
        return new HolderSet.Named<>(this, key);
    }

    @Override
    public Stream<TagKey<T>> getTagNames() {
        return this.tags.keySet().stream();
    }

    @Override
    public boolean isEmpty() {
        return this.byKey.isEmpty();
    }

    @Override
    public Optional<Holder<T>> getRandom(RandomSource random) {
        return Util.getRandomSafe(this.holdersInOrder(), random).map(Holder::hackyErase);
    }

    @Override
    public boolean containsKey(ResourceLocation name) {
        return this.byLocation.containsKey(name);
    }

    @Override
    public boolean containsKey(ResourceKey<T> key) {
        return this.byKey.containsKey(key);
    }

    @Override
    public Registry<T> freeze() {
        this.frozen = true;
        List<ResourceLocation> list = this.byKey
            .entrySet()
            .stream()
            .filter(entry -> !entry.getValue().isBound())
            .map(entry -> entry.getKey().location())
            .sorted()
            .toList();
        if (!list.isEmpty()) {
            throw new IllegalStateException("Unbound values in registry " + this.key() + ": " + list);
        }

        if (this.intrusiveHolderCache != null) {
            List<Holder.Reference<T>> list2 = this.intrusiveHolderCache.values().stream().filter(reference -> !reference.isBound()).toList();
            if (!list2.isEmpty()) {
                throw new IllegalStateException("Some intrusive holders were not added to registry: " + list2);
            }

            this.intrusiveHolderCache = null;
        }

        return this;
    }

    @Override
    public Holder.Reference<T> createIntrusiveHolder(T value) {
        if (this.customHolderProvider == null) {
            throw new IllegalStateException("This registry can't create intrusive holders");
        } else if (!this.frozen && this.intrusiveHolderCache != null) {
            return this.intrusiveHolderCache.computeIfAbsent(value, object -> Holder.Reference.createIntrusive(this, (T)object));
        } else {
            throw new IllegalStateException("Registry is already frozen");
        }
    }

    @Override
    public Optional<HolderSet.Named<T>> getTag(TagKey<T> key) {
        return Optional.ofNullable(this.tags.get(key));
    }

    @Override
    public void bindTags(Map<TagKey<T>, List<Holder<T>>> tagMap) {
        Map<Holder.Reference<T>, List<TagKey<T>>> map = new IdentityHashMap<>();
        this.byKey.values().forEach(reference -> map.put((Holder.Reference<T>)reference, new ArrayList<>()));
        tagMap.forEach((tagKey, list) -> {
            for (Holder<T> holder : list) {
                if (!holder.isValidInRegistry(this)) {
                    throw new IllegalStateException("Can't create named set " + tagKey + " containing value " + holder + " from outside registry " + this);
                }

                if (!(holder instanceof Holder.Reference<T> reference)) {
                    throw new IllegalStateException("Found direct holder " + holder + " value in tag " + tagKey);
                }

                map.get(reference).add((TagKey<T>)tagKey);
            }
        });
        Set<TagKey<T>> set = Sets.difference(this.tags.keySet(), tagMap.keySet());
        if (!set.isEmpty()) {
            LOGGER.warn(
                "Not all defined tags for registry {} are present in data pack: {}",
                this.key(),
                set.stream().map(tagKey -> tagKey.location().toString()).sorted().collect(Collectors.joining(", "))
            );
        }

        Map<TagKey<T>, HolderSet.Named<T>> map2 = new IdentityHashMap<>(this.tags);
        tagMap.forEach((tagKey, list) -> map2.computeIfAbsent((TagKey<T>)tagKey, this::createTag).bind((List<Holder<T>>)list));
        map.forEach(Holder.Reference::bindTags);
        this.tags = map2;
    }

    @Override
    public void resetTags() {
        this.tags.values().forEach(named -> named.bind(List.of()));
        this.byKey.values().forEach(reference -> reference.bindTags(Set.of()));
    }
}

