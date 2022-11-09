package net.minecraft.core;

import com.google.common.collect.ImmutableMap;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Lifecycle;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceKey;
import org.slf4j.Logger;

public interface RegistryAccess extends HolderLookup.Provider {
    Logger LOGGER = LogUtils.getLogger();
    Frozen EMPTY = (new ImmutableRegistryAccess(Map.of())).freeze();

    <E> Optional<Registry<E>> registry(ResourceKey<? extends Registry<? extends E>> var1);

    default <T> Optional<HolderLookup.RegistryLookup<T>> lookup(ResourceKey<? extends Registry<? extends T>> resourceKey) {
        return this.registry(resourceKey).map(Registry::asLookup);
    }

    default <E> Registry<E> registryOrThrow(ResourceKey<? extends Registry<? extends E>> resourceKey) {
        return (Registry)this.registry(resourceKey).orElseThrow(() -> {
            return new IllegalStateException("Missing registry: " + resourceKey);
        });
    }

    Stream<RegistryEntry<?>> registries();

    static Frozen fromRegistryOfRegistries(final Registry<? extends Registry<?>> registry) {
        return new Frozen() {
            public <T> Optional<Registry<T>> registry(ResourceKey<? extends Registry<? extends T>> resourceKey) {
                Registry<Registry<T>> registryx = registry;
                return registryx.getOptional(resourceKey);
            }

            public Stream<RegistryEntry<?>> registries() {
                return registry.entrySet().stream().map(RegistryEntry::fromMapEntry);
            }

            public Frozen freeze() {
                return this;
            }
        };
    }

    default Frozen freeze() {
        class FrozenAccess extends ImmutableRegistryAccess implements Frozen {
            protected FrozenAccess(Stream<RegistryEntry<?>> stream) {
                super(stream);
            }
        }

        return new FrozenAccess(this.registries().map(RegistryEntry::freeze));
    }

    default Lifecycle allRegistriesLifecycle() {
        return (Lifecycle)this.registries().map((registryEntry) -> {
            return registryEntry.value.registryLifecycle();
        }).reduce(Lifecycle.stable(), Lifecycle::add);
    }

    public static record RegistryEntry<T>(ResourceKey<? extends Registry<T>> key, Registry<T> value) {
        public RegistryEntry(ResourceKey<? extends Registry<T>> resourceKey, Registry<T> registry) {
            this.key = resourceKey;
            this.value = registry;
        }

        private static <T, R extends Registry<? extends T>> RegistryEntry<T> fromMapEntry(Map.Entry<? extends ResourceKey<? extends Registry<?>>, R> entry) {
            return fromUntyped((ResourceKey)entry.getKey(), (Registry)entry.getValue());
        }

        private static <T> RegistryEntry<T> fromUntyped(ResourceKey<? extends Registry<?>> resourceKey, Registry<?> registry) {
            return new RegistryEntry(resourceKey, registry);
        }

        private RegistryEntry<T> freeze() {
            return new RegistryEntry(this.key, this.value.freeze());
        }

        public ResourceKey<? extends Registry<T>> key() {
            return this.key;
        }

        public Registry<T> value() {
            return this.value;
        }
    }

    public static class ImmutableRegistryAccess implements RegistryAccess {
        private final Map<? extends ResourceKey<? extends Registry<?>>, ? extends Registry<?>> registries;

        public ImmutableRegistryAccess(List<? extends Registry<?>> list) {
            this.registries = (Map)list.stream().collect(Collectors.toUnmodifiableMap(Registry::key, (registry) -> {
                return registry;
            }));
        }

        public ImmutableRegistryAccess(Map<? extends ResourceKey<? extends Registry<?>>, ? extends Registry<?>> map) {
            this.registries = Map.copyOf(map);
        }

        public ImmutableRegistryAccess(Stream<RegistryEntry<?>> stream) {
            this.registries = (Map)stream.collect(ImmutableMap.toImmutableMap(RegistryEntry::key, RegistryEntry::value));
        }

        public <E> Optional<Registry<E>> registry(ResourceKey<? extends Registry<? extends E>> resourceKey) {
            return Optional.ofNullable((Registry)this.registries.get(resourceKey)).map((registry) -> {
                return registry;
            });
        }

        public Stream<RegistryEntry<?>> registries() {
            return this.registries.entrySet().stream().map(RegistryEntry::fromMapEntry);
        }
    }

    public interface Frozen extends RegistryAccess {
    }
}

