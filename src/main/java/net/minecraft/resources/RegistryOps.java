package net.minecraft.resources;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.Registry;
import net.minecraft.util.ExtraCodecs;

public class RegistryOps<T> extends DelegatingOps<T> {
    private final RegistryOps.RegistryInfoLookup lookupProvider;

    private static RegistryOps.RegistryInfoLookup memoizeLookup(final RegistryOps.RegistryInfoLookup lookupProvider) {
        return new RegistryOps.RegistryInfoLookup() {
            private final Map<ResourceKey<? extends Registry<?>>, Optional<? extends RegistryOps.RegistryInfo<?>>> lookups = new HashMap<>();

            @Override
            public <T> Optional<RegistryOps.RegistryInfo<T>> lookup(ResourceKey<? extends Registry<? extends T>> registryKey) {
                return (Optional<RegistryOps.RegistryInfo<T>>)this.lookups.computeIfAbsent(registryKey, lookupProvider::lookup);
            }
        };
    }

    public static <T> RegistryOps<T> create(DynamicOps<T> delegate, final HolderLookup.Provider registries) {
        return create(
            delegate,
            memoizeLookup(
                new RegistryOps.RegistryInfoLookup() {
                    @Override
                    public <E> Optional<RegistryOps.RegistryInfo<E>> lookup(ResourceKey<? extends Registry<? extends E>> registryKey) {
                        return registries.lookup(registryKey)
                            .map(registryLookup -> new RegistryOps.RegistryInfo<>(registryLookup, registryLookup, registryLookup.registryLifecycle()));
                    }
                }
            )
        );
    }

    public static <T> RegistryOps<T> create(DynamicOps<T> delegate, RegistryOps.RegistryInfoLookup lookupProvider) {
        return new RegistryOps<>(delegate, lookupProvider);
    }

    private RegistryOps(DynamicOps<T> delegate, RegistryOps.RegistryInfoLookup lookupProvider) {
        super(delegate);
        this.lookupProvider = lookupProvider;
    }

    public <E> Optional<HolderOwner<E>> owner(ResourceKey<? extends Registry<? extends E>> registryKey) {
        return this.lookupProvider.lookup(registryKey).map(RegistryOps.RegistryInfo::owner);
    }

    public <E> Optional<HolderGetter<E>> getter(ResourceKey<? extends Registry<? extends E>> registryKey) {
        return this.lookupProvider.lookup(registryKey).map(RegistryOps.RegistryInfo::getter);
    }

    public static <E, O> RecordCodecBuilder<O, HolderGetter<E>> retrieveGetter(ResourceKey<? extends Registry<? extends E>> registryOps) {
        return ExtraCodecs.retrieveContext(
                dynamicOps -> dynamicOps instanceof RegistryOps<?> registryOpsx
                    ? registryOpsx.lookupProvider
                        .lookup(registryOps)
                        .map(registryInfo -> DataResult.success(registryInfo.getter(), registryInfo.elementsLifecycle()))
                        .orElseGet(() -> DataResult.error(() -> "Unknown registry: " + registryOps))
                    : DataResult.error(() -> "Not a registry ops")
            )
            .forGetter(object -> null);
    }

    public static <E, O> RecordCodecBuilder<O, Holder.Reference<E>> retrieveElement(ResourceKey<E> key) {
        ResourceKey<? extends Registry<E>> resourceKey = ResourceKey.createRegistryKey(key.registry());
        return ExtraCodecs.retrieveContext(
                dynamicOps -> dynamicOps instanceof RegistryOps<?> registryOps
                    ? registryOps.lookupProvider
                        .lookup(resourceKey)
                        .flatMap(registryInfo -> registryInfo.getter().get(key))
                        .map(DataResult::success)
                        .orElseGet(() -> DataResult.error(() -> "Can't find value: " + key))
                    : DataResult.error(() -> "Not a registry ops")
            )
            .forGetter(object -> null);
    }

    public record RegistryInfo<T>(HolderOwner<T> owner, HolderGetter<T> getter, Lifecycle elementsLifecycle) {
    }

    public interface RegistryInfoLookup {
        <T> Optional<RegistryOps.RegistryInfo<T>> lookup(ResourceKey<? extends Registry<? extends T>> registryKey);
    }
}

