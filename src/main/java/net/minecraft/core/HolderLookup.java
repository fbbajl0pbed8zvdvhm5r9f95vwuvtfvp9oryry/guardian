package net.minecraft.core;

import com.mojang.serialization.Lifecycle;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.flag.FeatureElement;
import net.minecraft.world.flag.FeatureFlagSet;

public interface HolderLookup<T> extends HolderGetter<T> {
    Stream<Holder.Reference<T>> listElements();

    default Stream<ResourceKey<T>> listElementIds() {
        return this.listElements().map(Holder.Reference::key);
    }

    Stream<HolderSet.Named<T>> listTags();

    default Stream<TagKey<T>> listTagIds() {
        return this.listTags().map(HolderSet.Named::key);
    }

    default HolderLookup<T> filterElements(final Predicate<T> predicate) {
        return new Delegate<T>(this) {
            public Optional<Holder.Reference<T>> get(ResourceKey<T> resourceKey) {
                return this.parent.get(resourceKey).filter((reference) -> {
                    return predicate.test(reference.value());
                });
            }

            public Stream<Holder.Reference<T>> listElements() {
                return this.parent.listElements().filter((reference) -> {
                    return predicate.test(reference.value());
                });
            }
        };
    }

    public interface Provider {
        <T> Optional<RegistryLookup<T>> lookup(ResourceKey<? extends Registry<? extends T>> var1);

        default <T> RegistryLookup<T> lookupOrThrow(ResourceKey<? extends Registry<? extends T>> resourceKey) {
            return (RegistryLookup)this.lookup(resourceKey).orElseThrow(() -> {
                return new IllegalStateException("Registry " + resourceKey.location() + " not found");
            });
        }

        default HolderGetter.Provider asGetterLookup() {
            return new HolderGetter.Provider() {
                public <T> Optional<HolderGetter<T>> lookup(ResourceKey<? extends Registry<? extends T>> resourceKey) {
                    return Provider.this.lookup(resourceKey).map((registryLookup) -> {
                        return registryLookup;
                    });
                }
            };
        }

        static Provider create(Stream<RegistryLookup<?>> stream) {
            final Map<ResourceKey<? extends Registry<?>>, RegistryLookup<?>> map = (Map)stream.collect(Collectors.toUnmodifiableMap(RegistryLookup::key, (registryLookup) -> {
                return registryLookup;
            }));
            return new Provider() {
                public <T> Optional<RegistryLookup<T>> lookup(ResourceKey<? extends Registry<? extends T>> resourceKey) {
                    return Optional.ofNullable((RegistryLookup)map.get(resourceKey));
                }
            };
        }
    }

    public static class Delegate<T> implements HolderLookup<T> {
        protected final HolderLookup<T> parent;

        public Delegate(HolderLookup<T> holderLookup) {
            this.parent = holderLookup;
        }

        public Optional<Holder.Reference<T>> get(ResourceKey<T> resourceKey) {
            return this.parent.get(resourceKey);
        }

        public Stream<Holder.Reference<T>> listElements() {
            return this.parent.listElements();
        }

        public Optional<HolderSet.Named<T>> get(TagKey<T> tagKey) {
            return this.parent.get(tagKey);
        }

        public Stream<HolderSet.Named<T>> listTags() {
            return this.parent.listTags();
        }
    }

    public interface RegistryLookup<T> extends HolderLookup<T>, HolderOwner<T> {
        ResourceKey<? extends Registry<? extends T>> key();

        Lifecycle elementsLifecycle();

        default HolderLookup<T> filterFeatures(FeatureFlagSet featureFlagSet) {
            return (HolderLookup)(FeatureElement.FILTERED_REGISTRIES.contains(this.key()) ? this.filterElements((object) -> {
                return ((FeatureElement)object).isEnabled(featureFlagSet);
            }) : this);
        }

        public abstract static class Delegate<T> implements RegistryLookup<T> {
            protected abstract RegistryLookup<T> parent();

            public ResourceKey<? extends Registry<? extends T>> key() {
                return this.parent().key();
            }

            public Lifecycle elementsLifecycle() {
                return this.parent().elementsLifecycle();
            }

            public Optional<Holder.Reference<T>> get(ResourceKey<T> resourceKey) {
                return this.parent().get(resourceKey);
            }

            public Stream<Holder.Reference<T>> listElements() {
                return this.parent().listElements();
            }

            public Optional<HolderSet.Named<T>> get(TagKey<T> tagKey) {
                return this.parent().get(tagKey);
            }

            public Stream<HolderSet.Named<T>> listTags() {
                return this.parent().listTags();
            }
        }
    }
}

