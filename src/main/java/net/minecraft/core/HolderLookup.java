package net.minecraft.core;

import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

public interface HolderLookup<T> {
    Optional<Holder<T>> get(ResourceKey<T> var1);

    Stream<ResourceKey<T>> listElements();

    Optional<? extends HolderSet<T>> get(TagKey<T> var1);

    Stream<TagKey<T>> listTags();

    static <T> HolderLookup<T> forRegistry(Registry<T> registry) {
        return new RegistryLookup(registry);
    }

    public static class RegistryLookup<T> implements HolderLookup<T> {
        protected final Registry<T> registry;

        public RegistryLookup(Registry<T> registry) {
            this.registry = registry;
        }

        public Optional<Holder<T>> get(ResourceKey<T> resourceKey) {
            return this.registry.getHolder(resourceKey);
        }

        public Stream<ResourceKey<T>> listElements() {
            return this.registry.entrySet().stream().map(Map.Entry::getKey);
        }

        public Optional<? extends HolderSet<T>> get(TagKey<T> tagKey) {
            return this.registry.getTag(tagKey);
        }

        public Stream<TagKey<T>> listTags() {
            return this.registry.getTagNames();
        }
    }
}

