package net.minecraft.core;

import java.util.Optional;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

public interface HolderGetter<T> {
    Optional<Holder.Reference<T>> get(ResourceKey<T> var1);

    default Holder.Reference<T> getOrThrow(ResourceKey<T> resourceKey) {
        return (Holder.Reference)this.get(resourceKey).orElseThrow(() -> {
            return new IllegalStateException("Missing element " + resourceKey);
        });
    }

    Optional<HolderSet.Named<T>> get(TagKey<T> var1);

    default HolderSet.Named<T> getOrThrow(TagKey<T> tagKey) {
        return (HolderSet.Named)this.get(tagKey).orElseThrow(() -> {
            return new IllegalStateException("Missing tag " + tagKey);
        });
    }

    public interface Provider {
        <T> Optional<HolderGetter<T>> lookup(ResourceKey<? extends Registry<? extends T>> var1);

        default <T> HolderGetter<T> lookupOrThrow(ResourceKey<? extends Registry<? extends T>> resourceKey) {
            return (HolderGetter)this.lookup(resourceKey).orElseThrow(() -> {
                return new IllegalStateException("Registry " + resourceKey.location() + " not found");
            });
        }
    }
}

