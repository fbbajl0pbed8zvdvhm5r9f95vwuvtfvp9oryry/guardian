package net.minecraft.core;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Sets;
import com.mojang.serialization.Lifecycle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

public class RegistrySetBuilder {
    private final List<RegistryStub<?>> entries = new ArrayList();

    static <T> HolderGetter<T> wrapContextLookup(final HolderLookup.RegistryLookup<T> registryLookup) {
        return new EmptyTagLookup<T>(registryLookup) {
            public Optional<Holder.Reference<T>> get(ResourceKey<T> resourceKey) {
                return registryLookup.get(resourceKey);
            }
        };
    }

    public <T> RegistrySetBuilder add(ResourceKey<? extends Registry<T>> resourceKey, Lifecycle lifecycle, RegistryBootstrap<T> registryBootstrap) {
        this.entries.add(new RegistryStub(resourceKey, lifecycle, registryBootstrap));
        return this;
    }

    public <T> RegistrySetBuilder add(ResourceKey<? extends Registry<T>> resourceKey, RegistryBootstrap<T> registryBootstrap) {
        return this.add(resourceKey, Lifecycle.stable(), registryBootstrap);
    }

    private BuildState createState(RegistryAccess registryAccess) {
        BuildState buildState = RegistrySetBuilder.BuildState.create(registryAccess, this.entries.stream().map(RegistryStub::key));
        this.entries.forEach((registryStub) -> {
            registryStub.apply(buildState);
        });
        return buildState;
    }

    public HolderLookup.Provider build(RegistryAccess registryAccess) {
        BuildState buildState = this.createState(registryAccess);
        Stream<HolderLookup.RegistryLookup<?>> stream = registryAccess.registries().map((registryEntry) -> {
            return registryEntry.value().asLookup();
        });
        Stream<HolderLookup.RegistryLookup<?>> stream2 = this.entries.stream().map((registryStub) -> {
            return registryStub.collectChanges(buildState).buildAsLookup();
        });
        Objects.requireNonNull(buildState);
        HolderLookup.Provider provider = HolderLookup.Provider.create(Stream.concat(stream, stream2.peek(buildState::addOwner)));
        buildState.reportRemainingUnreferencedValues();
        buildState.throwOnError();
        return provider;
    }

    public HolderLookup.Provider buildPatch(RegistryAccess registryAccess, HolderLookup.Provider provider) {
        BuildState buildState = this.createState(registryAccess);
        Map<ResourceKey<? extends Registry<?>>, RegistryContents<?>> map = new HashMap();
        buildState.collectReferencedRegistries().forEach((registryContents) -> {
            map.put(registryContents.key, registryContents);
        });
        this.entries.stream().map((registryStub) -> {
            return registryStub.collectChanges(buildState);
        }).forEach((registryContents) -> {
            map.put(registryContents.key, registryContents);
        });
        Stream<HolderLookup.RegistryLookup<?>> stream = registryAccess.registries().map((registryEntry) -> {
            return registryEntry.value().asLookup();
        });
        Stream var10001 = map.values().stream().map(RegistryContents::buildAsLookup);
        Objects.requireNonNull(buildState);
        HolderLookup.Provider provider2 = HolderLookup.Provider.create(Stream.concat(stream, var10001.peek(buildState::addOwner)));
        buildState.fillMissingHolders(provider);
        buildState.reportRemainingUnreferencedValues();
        buildState.throwOnError();
        return provider2;
    }

    private static record RegistryStub<T>(ResourceKey<? extends Registry<T>> key, Lifecycle lifecycle, RegistryBootstrap<T> bootstrap) {
        RegistryStub(ResourceKey<? extends Registry<T>> resourceKey, Lifecycle lifecycle, RegistryBootstrap<T> registryBootstrap) {
            this.key = resourceKey;
            this.lifecycle = lifecycle;
            this.bootstrap = registryBootstrap;
        }

        void apply(BuildState buildState) {
            this.bootstrap.run(buildState.bootstapContext());
        }

        public RegistryContents<T> collectChanges(BuildState buildState) {
            Map<ResourceKey<T>, ValueAndHolder<T>> map = new HashMap();
            Iterator<Map.Entry<ResourceKey<?>, RegisteredValue<?>>> iterator = buildState.registeredValues.entrySet().iterator();

            while(iterator.hasNext()) {
                Map.Entry<ResourceKey<?>, RegisteredValue<?>> entry = (Map.Entry)iterator.next();
                ResourceKey<?> resourceKey = (ResourceKey)entry.getKey();
                if (resourceKey.isFor(this.key)) {
                    RegisteredValue<T> registeredValue = (RegisteredValue)entry.getValue();
                    Holder.Reference<T> reference = (Holder.Reference)buildState.lookup.holders.remove(resourceKey);
                    map.put(resourceKey, new ValueAndHolder(registeredValue, Optional.ofNullable(reference)));
                    iterator.remove();
                }
            }

            return new RegistryContents(this.key, this.lifecycle, map);
        }

        public ResourceKey<? extends Registry<T>> key() {
            return this.key;
        }

        public Lifecycle lifecycle() {
            return this.lifecycle;
        }

        public RegistryBootstrap<T> bootstrap() {
            return this.bootstrap;
        }
    }

    @FunctionalInterface
    public interface RegistryBootstrap<T> {
        void run(BootstapContext<T> var1);
    }

    private static record BuildState(CompositeOwner owner, UniversalLookup lookup, Map<ResourceLocation, HolderGetter<?>> registries, Map<ResourceKey<?>, RegisteredValue<?>> registeredValues, List<RuntimeException> errors) {
        private BuildState(CompositeOwner compositeOwner, UniversalLookup universalLookup, Map<ResourceLocation, HolderGetter<?>> map, Map<ResourceKey<?>, RegisteredValue<?>> map2, List<RuntimeException> list) {
            this.owner = compositeOwner;
            this.lookup = universalLookup;
            this.registries = map;
            this.registeredValues = map2;
            this.errors = list;
        }

        public static BuildState create(RegistryAccess registryAccess, Stream<ResourceKey<? extends Registry<?>>> stream) {
            CompositeOwner compositeOwner = new CompositeOwner();
            List<RuntimeException> list = new ArrayList();
            UniversalLookup universalLookup = new UniversalLookup(compositeOwner);
            ImmutableMap.Builder<ResourceLocation, HolderGetter<?>> builder = ImmutableMap.builder();
            registryAccess.registries().forEach((registryEntry) -> {
                builder.put(registryEntry.key().location(), RegistrySetBuilder.wrapContextLookup(registryEntry.value().asLookup()));
            });
            stream.forEach((resourceKey) -> {
                builder.put(resourceKey.location(), universalLookup);
            });
            return new BuildState(compositeOwner, universalLookup, builder.build(), new HashMap(), list);
        }

        public <T> BootstapContext<T> bootstapContext() {
            return new BootstapContext<T>() {
                public Holder.Reference<T> register(ResourceKey<T> resourceKey, T object, Lifecycle lifecycle) {
                    RegisteredValue<?> registeredValue = (RegisteredValue)BuildState.this.registeredValues.put(resourceKey, new RegisteredValue(object, lifecycle));
                    if (registeredValue != null) {
                        BuildState.this.errors.add(new IllegalStateException("Duplicate registration for " + resourceKey + ", new=" + object + ", old=" + registeredValue.value));
                    }

                    return BuildState.this.lookup.getOrCreate(resourceKey);
                }

                public <S> HolderGetter<S> lookup(ResourceKey<? extends Registry<? extends S>> resourceKey) {
                    return (HolderGetter)BuildState.this.registries.getOrDefault(resourceKey.location(), BuildState.this.lookup);
                }
            };
        }

        public void reportRemainingUnreferencedValues() {
            Iterator var1 = this.lookup.holders.keySet().iterator();

            while(var1.hasNext()) {
                ResourceKey<Object> resourceKey = (ResourceKey)var1.next();
                this.errors.add(new IllegalStateException("Unreferenced key: " + resourceKey));
            }

            this.registeredValues.forEach((resourceKeyx, registeredValue) -> {
                this.errors.add(new IllegalStateException("Orpaned value " + registeredValue.value + " for key " + resourceKeyx));
            });
        }

        public void throwOnError() {
            if (!this.errors.isEmpty()) {
                IllegalStateException illegalStateException = new IllegalStateException("Errors during registry creation");
                Iterator var2 = this.errors.iterator();

                while(var2.hasNext()) {
                    RuntimeException runtimeException = (RuntimeException)var2.next();
                    illegalStateException.addSuppressed(runtimeException);
                }

                throw illegalStateException;
            }
        }

        public void addOwner(HolderOwner<?> holderOwner) {
            this.owner.add(holderOwner);
        }

        public void fillMissingHolders(HolderLookup.Provider provider) {
            Map<ResourceLocation, Optional<? extends HolderLookup<Object>>> map = new HashMap();
            Iterator<Map.Entry<ResourceKey<Object>, Holder.Reference<Object>>> iterator = this.lookup.holders.entrySet().iterator();

            while(iterator.hasNext()) {
                Map.Entry<ResourceKey<Object>, Holder.Reference<Object>> entry = (Map.Entry)iterator.next();
                ResourceKey<Object> resourceKey = (ResourceKey)entry.getKey();
                Holder.Reference<Object> reference = (Holder.Reference)entry.getValue();
                ((Optional)map.computeIfAbsent(resourceKey.registry(), (resourceLocation) -> {
                    return provider.lookup(ResourceKey.createRegistryKey(resourceLocation));
                })).flatMap((holderLookup) -> {
                    return holderLookup.get(resourceKey);
                }).ifPresent((reference2) -> {
                    reference.bindValue(reference2.value());
                    iterator.remove();
                });
            }

        }

        public Stream<RegistryContents<?>> collectReferencedRegistries() {
            return this.lookup.holders.keySet().stream().map(ResourceKey::registry).distinct().map((resourceLocation) -> {
                return new RegistryContents(ResourceKey.createRegistryKey(resourceLocation), Lifecycle.stable(), Map.of());
            });
        }

        public CompositeOwner owner() {
            return this.owner;
        }

        public UniversalLookup lookup() {
            return this.lookup;
        }

        public Map<ResourceLocation, HolderGetter<?>> registries() {
            return this.registries;
        }

        public Map<ResourceKey<?>, RegisteredValue<?>> registeredValues() {
            return this.registeredValues;
        }

        public List<RuntimeException> errors() {
            return this.errors;
        }
    }

    private static record RegistryContents<T>(ResourceKey<? extends Registry<? extends T>> key, Lifecycle lifecycle, Map<ResourceKey<T>, ValueAndHolder<T>> values) {
        RegistryContents(ResourceKey<? extends Registry<? extends T>> resourceKey, Lifecycle lifecycle, Map<ResourceKey<T>, ValueAndHolder<T>> map) {
            this.key = resourceKey;
            this.lifecycle = lifecycle;
            this.values = map;
        }

        public HolderLookup.RegistryLookup<T> buildAsLookup() {
            return new HolderLookup.RegistryLookup<T>() {
                private final Map<ResourceKey<T>, Holder.Reference<T>> entries;

                {
                    this.entries = (Map)RegistryContents.this.values.entrySet().stream().collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, (entry) -> {
                        ValueAndHolder<T> valueAndHolder = (ValueAndHolder)entry.getValue();
                        Holder.Reference<T> reference = (Holder.Reference)valueAndHolder.holder().orElseGet(() -> {
                            return Holder.Reference.createStandAlone(this, (ResourceKey)entry.getKey());
                        });
                        reference.bindValue(valueAndHolder.value().value());
                        return reference;
                    }));
                }

                public ResourceKey<? extends Registry<? extends T>> key() {
                    return RegistryContents.this.key;
                }

                public Lifecycle registryLifecycle() {
                    return RegistryContents.this.lifecycle;
                }

                public Optional<Holder.Reference<T>> get(ResourceKey<T> resourceKey) {
                    return Optional.ofNullable((Holder.Reference)this.entries.get(resourceKey));
                }

                public Stream<Holder.Reference<T>> listElements() {
                    return this.entries.values().stream();
                }

                public Optional<HolderSet.Named<T>> get(TagKey<T> tagKey) {
                    return Optional.empty();
                }

                public Stream<HolderSet.Named<T>> listTags() {
                    return Stream.empty();
                }
            };
        }

        public ResourceKey<? extends Registry<? extends T>> key() {
            return this.key;
        }

        public Lifecycle lifecycle() {
            return this.lifecycle;
        }

        public Map<ResourceKey<T>, ValueAndHolder<T>> values() {
            return this.values;
        }
    }

    private static record ValueAndHolder<T>(RegisteredValue<T> value, Optional<Holder.Reference<T>> holder) {
        ValueAndHolder(RegisteredValue<T> registeredValue, Optional<Holder.Reference<T>> optional) {
            this.value = registeredValue;
            this.holder = optional;
        }

        public RegisteredValue<T> value() {
            return this.value;
        }

        public Optional<Holder.Reference<T>> holder() {
            return this.holder;
        }
    }

    private static record RegisteredValue<T>(T value, Lifecycle lifecycle) {
        RegisteredValue(T object, Lifecycle lifecycle) {
            this.value = object;
            this.lifecycle = lifecycle;
        }

        public T value() {
            return this.value;
        }

        public Lifecycle lifecycle() {
            return this.lifecycle;
        }
    }

    static class UniversalLookup extends EmptyTagLookup<Object> {
        final Map<ResourceKey<Object>, Holder.Reference<Object>> holders = new HashMap();

        public UniversalLookup(HolderOwner<Object> holderOwner) {
            super(holderOwner);
        }

        public Optional<Holder.Reference<Object>> get(ResourceKey<Object> resourceKey) {
            return Optional.of(this.getOrCreate(resourceKey));
        }

        <T> Holder.Reference<T> getOrCreate(ResourceKey<T> resourceKey) {
            return (Holder.Reference)this.holders.computeIfAbsent(resourceKey, (resourceKeyx) -> {
                return Holder.Reference.createStandAlone(this.owner, resourceKeyx);
            });
        }
    }

    private static class CompositeOwner implements HolderOwner<Object> {
        private final Set<HolderOwner<?>> owners = Sets.newIdentityHashSet();

        CompositeOwner() {
        }

        public boolean canSerializeIn(HolderOwner<Object> holderOwner) {
            return this.owners.contains(holderOwner);
        }

        public void add(HolderOwner<?> holderOwner) {
            this.owners.add(holderOwner);
        }
    }

    private abstract static class EmptyTagLookup<T> implements HolderGetter<T> {
        protected final HolderOwner<T> owner;

        protected EmptyTagLookup(HolderOwner<T> holderOwner) {
            this.owner = holderOwner;
        }

        public Optional<HolderSet.Named<T>> get(TagKey<T> tagKey) {
            return Optional.of(HolderSet.emptyNamed(this.owner, tagKey));
        }
    }
}

