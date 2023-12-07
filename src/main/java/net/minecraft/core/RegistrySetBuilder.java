package net.minecraft.core;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Sets;
import com.google.common.collect.ImmutableMap.Builder;
import com.mojang.serialization.Lifecycle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import org.apache.commons.lang3.mutable.MutableObject;

public class RegistrySetBuilder {
    private final List<RegistrySetBuilder.RegistryStub<?>> entries = new ArrayList<>();

    static <T> HolderGetter<T> wrapContextLookup(final HolderLookup.RegistryLookup<T> owner) {
        return new RegistrySetBuilder.EmptyTagLookup<T>(owner) {
            @Override
            public Optional<Holder.Reference<T>> get(ResourceKey<T> resourceKey) {
                return owner.get(resourceKey);
            }
        };
    }

    static <T> HolderLookup.RegistryLookup<T> lookupFromMap(
        final ResourceKey<? extends Registry<? extends T>> registryKey, final Lifecycle lifecycle, final Map<ResourceKey<T>, Holder.Reference<T>> map
    ) {
        return new HolderLookup.RegistryLookup<T>() {
            @Override
            public ResourceKey<? extends Registry<? extends T>> key() {
                return registryKey;
            }

            @Override
            public Lifecycle registryLifecycle() {
                return lifecycle;
            }

            @Override
            public Optional<Holder.Reference<T>> get(ResourceKey<T> resourceKey) {
                return Optional.ofNullable(map.get(resourceKey));
            }

            @Override
            public Stream<Holder.Reference<T>> listElements() {
                return map.values().stream();
            }

            @Override
            public Optional<HolderSet.Named<T>> get(TagKey<T> tagKey) {
                return Optional.empty();
            }

            @Override
            public Stream<HolderSet.Named<T>> listTags() {
                return Stream.empty();
            }
        };
    }

    public <T> RegistrySetBuilder add(ResourceKey<? extends Registry<T>> key, Lifecycle lifecycle, RegistrySetBuilder.RegistryBootstrap<T> bootstrap) {
        this.entries.add(new RegistrySetBuilder.RegistryStub<>(key, lifecycle, bootstrap));
        return this;
    }

    public <T> RegistrySetBuilder add(ResourceKey<? extends Registry<T>> key, RegistrySetBuilder.RegistryBootstrap<T> bootstrap) {
        return this.add(key, Lifecycle.stable(), bootstrap);
    }

    private RegistrySetBuilder.BuildState createState(RegistryAccess registryAccess) {
        RegistrySetBuilder.BuildState buildState = RegistrySetBuilder.BuildState.create(
            registryAccess, this.entries.stream().map(RegistrySetBuilder.RegistryStub::key)
        );
        this.entries.forEach(entry -> entry.apply(buildState));
        return buildState;
    }

    private static HolderLookup.Provider buildProviderWithContext(RegistryAccess registry, Stream<HolderLookup.RegistryLookup<?>> lookups) {
        Stream<HolderLookup.RegistryLookup<?>> stream = registry.registries().map(holder -> holder.value().asLookup());
        return HolderLookup.Provider.create(Stream.concat(stream, lookups));
    }

    public HolderLookup.Provider build(RegistryAccess registryAccess) {
        RegistrySetBuilder.BuildState buildState = this.createState(registryAccess);
        Stream<HolderLookup.RegistryLookup<?>> stream = this.entries
            .stream()
            .map(entry -> entry.collectRegisteredValues(buildState).buildAsLookup(buildState.owner));
        HolderLookup.Provider provider = buildProviderWithContext(registryAccess, stream);
        buildState.reportNotCollectedHolders();
        buildState.reportUnclaimedRegisteredValues();
        buildState.throwOnError();
        return provider;
    }

    private HolderLookup.Provider createLazyFullPatchedRegistries(
        RegistryAccess registry,
        HolderLookup.Provider lookupProvider,
        Cloner.Factory clonerFactory,
        Map<ResourceKey<? extends Registry<?>>, RegistrySetBuilder.RegistryContents<?>> registries,
        HolderLookup.Provider registryLookupProvider
    ) {
        RegistrySetBuilder.CompositeOwner compositeOwner = new RegistrySetBuilder.CompositeOwner();
        MutableObject<HolderLookup.Provider> mutableObject = new MutableObject<>();
        List<HolderLookup.RegistryLookup<?>> list = registries.keySet()
            .stream()
            .map(
                registryKey -> this.createLazyFullPatchedRegistries(
                    compositeOwner,
                    clonerFactory,
                    (ResourceKey<? extends Registry<? extends Object>>)registryKey,
                    registryLookupProvider,
                    lookupProvider,
                    mutableObject
                )
            )
            .peek(compositeOwner::add)
            .collect(Collectors.toUnmodifiableList());
        HolderLookup.Provider provider = buildProviderWithContext(registry, list.stream());
        mutableObject.setValue(provider);
        return provider;
    }

    private <T> HolderLookup.RegistryLookup<T> createLazyFullPatchedRegistries(
        HolderOwner<T> owner,
        Cloner.Factory clonerFactory,
        ResourceKey<? extends Registry<? extends T>> registryKey,
        HolderLookup.Provider registryLookupProvider,
        HolderLookup.Provider lookupProvider,
        MutableObject<HolderLookup.Provider> object
    ) {
        Cloner<T> cloner = clonerFactory.cloner(registryKey);
        if (cloner == null) {
            throw new NullPointerException("No cloner for " + registryKey.location());
        }

        Map<ResourceKey<T>, Holder.Reference<T>> map = new HashMap<>();
        HolderLookup.RegistryLookup<T> registryLookup = registryLookupProvider.lookupOrThrow(registryKey);
        registryLookup.listElements().forEach(holder -> {
            ResourceKey<T> resourceKey = holder.key();
            RegistrySetBuilder.LazyHolder<T> lazyHolder = new RegistrySetBuilder.LazyHolder<>(owner, resourceKey);
            lazyHolder.supplier = () -> cloner.clone((T)holder.value(), registryLookupProvider, object.getValue());
            map.put(resourceKey, lazyHolder);
        });
        HolderLookup.RegistryLookup<T> registryLookup2 = lookupProvider.lookupOrThrow(registryKey);
        registryLookup2.listElements().forEach(holder -> {
            ResourceKey<T> resourceKey = holder.key();
            map.computeIfAbsent(resourceKey, resourceKeyx -> {
                RegistrySetBuilder.LazyHolder<T> lazyHolder = new RegistrySetBuilder.LazyHolder<>(owner, resourceKey);
                lazyHolder.supplier = () -> cloner.clone((T)holder.value(), lookupProvider, object.getValue());
                return lazyHolder;
            });
        });
        Lifecycle lifecycle = registryLookup.registryLifecycle().add(registryLookup2.registryLifecycle());
        return lookupFromMap(registryKey, lifecycle, map);
    }

    public RegistrySetBuilder.PatchedRegistries buildPatch(RegistryAccess registry, HolderLookup.Provider lookupProvider, Cloner.Factory clonerFactory) {
        RegistrySetBuilder.BuildState buildState = this.createState(registry);
        Map<ResourceKey<? extends Registry<?>>, RegistrySetBuilder.RegistryContents<?>> map = new HashMap<>();
        this.entries
            .stream()
            .map(entry -> entry.collectRegisteredValues(buildState))
            .forEach(contents -> map.put(contents.key, (RegistrySetBuilder.RegistryContents<?>)contents));
        Set<ResourceKey<? extends Registry<?>>> set = registry.listRegistries().collect(Collectors.toUnmodifiableSet());
        lookupProvider.listRegistries()
            .filter(registryKey -> !set.contains(registryKey))
            .forEach(
                registryKey -> map.putIfAbsent(
                    (ResourceKey<? extends Registry<?>>)registryKey,
                    new RegistrySetBuilder.RegistryContents<>((ResourceKey<? extends Registry<?>>)registryKey, Lifecycle.stable(), Map.of())
                )
            );
        Stream<HolderLookup.RegistryLookup<?>> stream = map.values().stream().map(entry -> entry.buildAsLookup(buildState.owner));
        HolderLookup.Provider provider = buildProviderWithContext(registry, stream);
        buildState.reportUnclaimedRegisteredValues();
        buildState.throwOnError();
        HolderLookup.Provider provider2 = this.createLazyFullPatchedRegistries(registry, lookupProvider, clonerFactory, map, provider);
        return new RegistrySetBuilder.PatchedRegistries(provider2, provider);
    }

    record BuildState(
        RegistrySetBuilder.CompositeOwner owner,
        RegistrySetBuilder.UniversalLookup lookup,
        Map<ResourceLocation, HolderGetter<?>> registries,
        Map<ResourceKey<?>, RegistrySetBuilder.RegisteredValue<?>> registeredValues,
        List<RuntimeException> errors
    ) {
        public static RegistrySetBuilder.BuildState create(RegistryAccess registryAccess, Stream<ResourceKey<? extends Registry<?>>> registries) {
            RegistrySetBuilder.CompositeOwner compositeOwner = new RegistrySetBuilder.CompositeOwner();
            List<RuntimeException> list = new ArrayList<>();
            RegistrySetBuilder.UniversalLookup universalLookup = new RegistrySetBuilder.UniversalLookup(compositeOwner);
            Builder<ResourceLocation, HolderGetter<?>> builder = ImmutableMap.builder();
            registryAccess.registries()
                .forEach(registryEntry -> builder.put(registryEntry.key().location(), RegistrySetBuilder.wrapContextLookup(registryEntry.value().asLookup())));
            registries.forEach(registryKey -> builder.put(registryKey.location(), universalLookup));
            return new RegistrySetBuilder.BuildState(compositeOwner, universalLookup, builder.build(), new HashMap<>(), list);
        }

        public <T> BootstapContext<T> bootstapContext() {
            return new BootstapContext<T>() {
                @Override
                public Holder.Reference<T> register(ResourceKey<T> key, T value, Lifecycle lifecycle) {
                    RegistrySetBuilder.RegisteredValue<?> registeredValue = BuildState.this.registeredValues
                        .put(key, new RegistrySetBuilder.RegisteredValue(value, lifecycle));
                    if (registeredValue != null) {
                        BuildState.this.errors
                            .add(new IllegalStateException("Duplicate registration for " + key + ", new=" + value + ", old=" + registeredValue.value));
                    }

                    return BuildState.this.lookup.getOrCreate(key);
                }

                @Override
                public <S> HolderGetter<S> lookup(ResourceKey<? extends Registry<? extends S>> registryKey) {
                    return (HolderGetter<S>)BuildState.this.registries.getOrDefault(registryKey.location(), BuildState.this.lookup);
                }
            };
        }

        public void reportUnclaimedRegisteredValues() {
            this.registeredValues
                .forEach(
                    (resourceKey, registeredValue) -> this.errors
                        .add(new IllegalStateException("Orpaned value " + registeredValue.value + " for key " + resourceKey))
                );
        }

        public void reportNotCollectedHolders() {
            for (ResourceKey<Object> resourceKey : this.lookup.holders.keySet()) {
                this.errors.add(new IllegalStateException("Unreferenced key: " + resourceKey));
            }
        }

        public void throwOnError() {
            if (!this.errors.isEmpty()) {
                IllegalStateException illegalStateException = new IllegalStateException("Errors during registry creation");

                for (RuntimeException runtimeException : this.errors) {
                    illegalStateException.addSuppressed(runtimeException);
                }

                throw illegalStateException;
            }
        }
    }

    static class CompositeOwner implements HolderOwner<Object> {
        private final Set<HolderOwner<?>> owners = Sets.newIdentityHashSet();

        @Override
        public boolean canSerializeIn(HolderOwner<Object> owner) {
            return this.owners.contains(owner);
        }

        public void add(HolderOwner<?> owner) {
            this.owners.add(owner);
        }

        public <T> HolderOwner<T> cast() {
            return this;
        }
    }

    abstract static class EmptyTagLookup<T> implements HolderGetter<T> {
        protected final HolderOwner<T> owner;

        protected EmptyTagLookup(HolderOwner<T> owner) {
            this.owner = owner;
        }

        @Override
        public Optional<HolderSet.Named<T>> get(TagKey<T> tagKey) {
            return Optional.of(HolderSet.emptyNamed(this.owner, tagKey));
        }
    }

    static class LazyHolder<T> extends Holder.Reference<T> {
        @Nullable
        Supplier<T> supplier;

        protected LazyHolder(HolderOwner<T> owner, @Nullable ResourceKey<T> key) {
            super(Holder.Reference.Type.STAND_ALONE, owner, key, null);
        }

        @Override
        protected void bindValue(T value) {
            super.bindValue(value);
            this.supplier = null;
        }

        @Override
        public T value() {
            if (this.supplier != null) {
                this.bindValue(this.supplier.get());
            }

            return super.value();
        }
    }

    public record PatchedRegistries(HolderLookup.Provider full, HolderLookup.Provider patches) {
    }

    record RegisteredValue<T>(T value, Lifecycle lifecycle) {
    }

    @FunctionalInterface
    public interface RegistryBootstrap<T> {
        void run(BootstapContext<T> context);
    }

    record RegistryContents<T>(
        ResourceKey<? extends Registry<? extends T>> key, Lifecycle lifecycle, Map<ResourceKey<T>, RegistrySetBuilder.ValueAndHolder<T>> values
    ) {
        public HolderLookup.RegistryLookup<T> buildAsLookup(RegistrySetBuilder.CompositeOwner owner) {
            Map<ResourceKey<T>, Holder.Reference<T>> map = this.values
                .entrySet()
                .stream()
                .collect(
                    Collectors.toUnmodifiableMap(
                        Entry::getKey,
                        valueAndHolder -> {
                            RegistrySetBuilder.ValueAndHolder<T> valueAndHolder2 = valueAndHolder.getValue();
                            Holder.Reference<T> reference = valueAndHolder2.holder()
                                .orElseGet(() -> Holder.Reference.createStandAlone(owner.cast(), valueAndHolder.getKey()));
                            reference.bindValue(valueAndHolder2.value().value());
                            return reference;
                        }
                    )
                );
            HolderLookup.RegistryLookup<T> registryLookup = RegistrySetBuilder.lookupFromMap(this.key, this.lifecycle, map);
            owner.add(registryLookup);
            return registryLookup;
        }
    }

    record RegistryStub<T>(ResourceKey<? extends Registry<T>> key, Lifecycle lifecycle, RegistrySetBuilder.RegistryBootstrap<T> bootstrap) {
        void apply(RegistrySetBuilder.BuildState state) {
            this.bootstrap.run(state.bootstapContext());
        }

        public RegistrySetBuilder.RegistryContents<T> collectRegisteredValues(RegistrySetBuilder.BuildState buildState) {
            Map<ResourceKey<T>, RegistrySetBuilder.ValueAndHolder<T>> map = new HashMap<>();
            Iterator<Entry<ResourceKey<?>, RegistrySetBuilder.RegisteredValue<?>>> iterator = buildState.registeredValues.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry<ResourceKey<?>, RegistrySetBuilder.RegisteredValue<?>> entry = iterator.next();
                ResourceKey<?> resourceKey = entry.getKey();
                if (resourceKey.isFor(this.key)) {
                    ResourceKey<T> resourceKey2 = (ResourceKey<T>)resourceKey;
                    RegistrySetBuilder.RegisteredValue<T> registeredValue = (RegistrySetBuilder.RegisteredValue<T>)entry.getValue();
                    Holder.Reference<T> reference = (Holder.Reference<T>)buildState.lookup.holders.remove(resourceKey);
                    map.put(resourceKey2, new RegistrySetBuilder.ValueAndHolder<>(registeredValue, Optional.ofNullable(reference)));
                    iterator.remove();
                }
            }

            return new RegistrySetBuilder.RegistryContents<>(this.key, this.lifecycle, map);
        }
    }

    static class UniversalLookup extends RegistrySetBuilder.EmptyTagLookup<Object> {
        final Map<ResourceKey<Object>, Holder.Reference<Object>> holders = new HashMap<>();

        public UniversalLookup(HolderOwner<Object> owner) {
            super(owner);
        }

        @Override
        public Optional<Holder.Reference<Object>> get(ResourceKey<Object> resourceKey) {
            return Optional.of(this.getOrCreate(resourceKey));
        }

        <T> Holder.Reference<T> getOrCreate(ResourceKey<T> key) {
            return (Holder.Reference<T>)this.holders
                .computeIfAbsent(key, resourceKey -> Holder.Reference.createStandAlone(this.owner, (ResourceKey<Object>)resourceKey));
        }
    }

    record ValueAndHolder<T>(RegistrySetBuilder.RegisteredValue<T> value, Optional<Holder.Reference<T>> holder) {
    }
}

