package net.minecraft.resources;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.Registry;
import net.minecraft.util.ExtraCodecs;

public class RegistryOps<T> extends DelegatingOps<T> {
    private final RegistryInfoLookup lookupProvider;

    private static RegistryInfoLookup memoizeLookup(final RegistryInfoLookup registryInfoLookup) {
        return new RegistryInfoLookup() {
            private final Map<ResourceKey<? extends Registry<?>>, Optional<? extends RegistryInfo<?>>> lookups = new HashMap();

            public <T> Optional<RegistryInfo<T>> lookup(ResourceKey<? extends Registry<? extends T>> resourceKey) {
                Map var10000 = this.lookups;
                RegistryInfoLookup var10002 = registryInfoLookup;
                Objects.requireNonNull(var10002);
                return (Optional)var10000.computeIfAbsent(resourceKey, var10002::lookup);
            }
        };
    }

    public static <T> RegistryOps<T> create(DynamicOps<T> dynamicOps, final HolderLookup.Provider provider) {
        return create(dynamicOps, memoizeLookup(new RegistryInfoLookup() {
            public <E> Optional<RegistryInfo<E>> lookup(ResourceKey<? extends Registry<? extends E>> resourceKey) {
                return provider.lookup(resourceKey).map((registryLookup) -> {
                    return new RegistryInfo(registryLookup, registryLookup, registryLookup.registryLifecycle());
                });
            }
        }));
    }

    public static <T> RegistryOps<T> create(DynamicOps<T> dynamicOps, RegistryInfoLookup registryInfoLookup) {
        return new RegistryOps(dynamicOps, registryInfoLookup);
    }

    private RegistryOps(DynamicOps<T> dynamicOps, RegistryInfoLookup registryInfoLookup) {
        super(dynamicOps);
        this.lookupProvider = registryInfoLookup;
    }

    public <E> Optional<HolderOwner<E>> owner(ResourceKey<? extends Registry<? extends E>> resourceKey) {
        return this.lookupProvider.lookup(resourceKey).map(RegistryInfo::owner);
    }

    public <E> Optional<HolderGetter<E>> getter(ResourceKey<? extends Registry<? extends E>> resourceKey) {
        return this.lookupProvider.lookup(resourceKey).map(RegistryInfo::getter);
    }

    public static <E, O> RecordCodecBuilder<O, HolderGetter<E>> retrieveGetter(ResourceKey<? extends Registry<? extends E>> resourceKey) {
        return ExtraCodecs.retrieveContext((dynamicOps) -> {
            if (dynamicOps instanceof RegistryOps<?> registryOps) {
                return (DataResult)registryOps.lookupProvider.lookup(resourceKey).map((registryInfo) -> {
                    return DataResult.success(registryInfo.getter(), registryInfo.elementsLifecycle());
                }).orElseGet(() -> {
                    return DataResult.error(() -> {
                        return "Unknown registry: " + resourceKey;
                    });
                });
            } else {
                return DataResult.error(() -> {
                    return "Not a registry ops";
                });
            }
        }).forGetter((object) -> {
            return null;
        });
    }

    public static <E, O> RecordCodecBuilder<O, Holder.Reference<E>> retrieveElement(ResourceKey<E> resourceKey) {
        ResourceKey<? extends Registry<E>> resourceKey2 = ResourceKey.createRegistryKey(resourceKey.registry());
        return ExtraCodecs.retrieveContext((dynamicOps) -> {
            if (dynamicOps instanceof RegistryOps<?> registryOps) {
                return (DataResult)registryOps.lookupProvider.lookup(resourceKey2).flatMap((registryInfo) -> {
                    return registryInfo.getter().get(resourceKey);
                }).map(DataResult::success).orElseGet(() -> {
                    return DataResult.error(() -> {
                        return "Can't find value: " + resourceKey;
                    });
                });
            } else {
                return DataResult.error(() -> {
                    return "Not a registry ops";
                });
            }
        }).forGetter((object) -> {
            return null;
        });
    }

    public interface RegistryInfoLookup {
        <T> Optional<RegistryInfo<T>> lookup(ResourceKey<? extends Registry<? extends T>> var1);
    }

    public static record RegistryInfo<T>(HolderOwner<T> owner, HolderGetter<T> getter, Lifecycle elementsLifecycle) {
        public RegistryInfo(HolderOwner<T> holderOwner, HolderGetter<T> holderGetter, Lifecycle lifecycle) {
            this.owner = holderOwner;
            this.getter = holderGetter;
            this.elementsLifecycle = lifecycle;
        }

        public HolderOwner<T> owner() {
            return this.owner;
        }

        public HolderGetter<T> getter() {
            return this.getter;
        }

        public Lifecycle elementsLifecycle() {
            return this.elementsLifecycle;
        }
    }
}

