package net.minecraft.core;

import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.flag.FeatureElement;
import net.minecraft.world.flag.FeatureFlagSet;

public interface HolderLookup<T> {
    Optional<Holder.Reference<T>> get(ResourceKey<T> var1);

    Stream<ResourceKey<T>> listElements();

    Optional<HolderSet.Named<T>> get(TagKey<T> var1);

    Stream<TagKey<T>> listTags();

    static <T> RegistryLookup<T> forRegistry(Registry<T> registry) {
        return new RegistryLookup(registry);
    }

    public static class RegistryLookup<T> implements HolderLookup<T> {
        protected final Registry<T> registry;

        public RegistryLookup(Registry<T> registry) {
            this.registry = registry;
        }

        public Optional<Holder.Reference<T>> get(ResourceKey<T> resourceKey) {
            return this.registry.getHolder(resourceKey);
        }

        public Stream<ResourceKey<T>> listElements() {
            return this.registry.entrySet().stream().map(Map.Entry::getKey);
        }

        public Optional<HolderSet.Named<T>> get(TagKey<T> tagKey) {
            return this.registry.getTag(tagKey);
        }

        public Stream<TagKey<T>> listTags() {
            return this.registry.getTagNames();
        }

        public HolderLookup<T> filterElements(final Predicate<T> predicate) {
            return new HolderLookup<T>() {
                public Optional<Holder.Reference<T>> get(ResourceKey<T> resourceKey) {
                    return RegistryLookup.this.registry.getHolder(resourceKey).filter((reference) -> {
                        return predicate.test(reference.value());
                    });
                }

                public Stream<ResourceKey<T>> listElements() {
                    return RegistryLookup.this.registry.entrySet().stream().filter((entry) -> {
                        return predicate.test(entry.getValue());
                    }).map(Map.Entry::getKey);
                }

                public Optional<HolderSet.Named<T>> get(TagKey<T> tagKey) {
                    return RegistryLookup.this.get(tagKey);
                }

                public Stream<TagKey<T>> listTags() {
                    return RegistryLookup.this.listTags();
                }
            };
        }

        public HolderLookup<T> filterFeatures(FeatureFlagSet featureFlagSet) {
            return (HolderLookup)(FeatureElement.FILTERED_REGISTRIES.contains(this.registry.key()) ? this.filterElements((object) -> {
                return ((FeatureElement)object).isEnabled(featureFlagSet);
            }) : this);
        }
    }
}

