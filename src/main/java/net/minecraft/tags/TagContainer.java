package net.minecraft.tags;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TagContainer {
    static final Logger LOGGER = LogManager.getLogger();
    public static final TagContainer EMPTY = new TagContainer(ImmutableMap.of());
    private final Map<ResourceKey<? extends Registry<?>>, TagCollection<?>> collections;

    TagContainer(Map<ResourceKey<? extends Registry<?>>, TagCollection<?>> collections) {
        this.collections = collections;
    }

    @Nullable
    private <T> TagCollection<T> get(ResourceKey<? extends Registry<T>> key) {
        return (TagCollection<T>)this.collections.get(key);
    }

    public <T> TagCollection<T> getOrEmpty(ResourceKey<? extends Registry<T>> key) {
        return (TagCollection<T>)this.collections.getOrDefault(key, TagCollection.empty());
    }

    public <T, E extends Exception> Tag<T> getTagOrThrow(
        ResourceKey<? extends Registry<T>> key, ResourceLocation name, Function<ResourceLocation, E> exceptionFunction
    ) throws E {
        TagCollection<T> tagCollection = this.get(key);
        if (tagCollection == null) {
            throw exceptionFunction.apply(name);
        } else {
            Tag<T> tag = tagCollection.getTag(name);
            if (tag == null) {
                throw exceptionFunction.apply(name);
            } else {
                return tag;
            }
        }
    }

    public <T, E extends Exception> ResourceLocation getIdOrThrow(ResourceKey<? extends Registry<T>> key, Tag<T> tag, Supplier<E> exceptionSuppplier) throws E {
        TagCollection<T> tagCollection = this.get(key);
        if (tagCollection == null) {
            throw exceptionSuppplier.get();
        } else {
            ResourceLocation resourceLocation = tagCollection.getId(tag);
            if (resourceLocation == null) {
                throw exceptionSuppplier.get();
            } else {
                return resourceLocation;
            }
        }
    }

    public void getAll(TagContainer.CollectionConsumer collectionConsumer) {
        this.collections.forEach((key, collection) -> acceptCap(collectionConsumer, (ResourceKey<? extends Registry<?>>)key, (TagCollection<?>)collection));
    }

    private static <T> void acceptCap(TagContainer.CollectionConsumer collectionConsumer, ResourceKey<? extends Registry<?>> key, TagCollection<?> collection) {
        collectionConsumer.accept(key, collection);
    }

    public void bindToGlobal() {
        StaticTags.resetAll(this);
        Blocks.rebuildCache();
    }

    public Map<ResourceKey<? extends Registry<?>>, TagCollection.NetworkPayload> serializeToNetwork(final RegistryAccess registryAccess) {
        final Map<ResourceKey<? extends Registry<?>>, TagCollection.NetworkPayload> map = Maps.newHashMap();
        this.getAll(new TagContainer.CollectionConsumer() {
            @Override
            public <T> void accept(ResourceKey<? extends Registry<T>> key, TagCollection<T> collection) {
                Optional<? extends Registry<T>> optional = registryAccess.registry(key);
                if (optional.isPresent()) {
                    map.put(key, collection.serializeToNetwork((Registry<T>)optional.get()));
                } else {
                    TagContainer.LOGGER.error("Unknown registry {}", key);
                }
            }
        });
        return map;
    }

    public static TagContainer deserializeFromNetwork(
        RegistryAccess registryAccess, Map<ResourceKey<? extends Registry<?>>, TagCollection.NetworkPayload> payloads
    ) {
        TagContainer.Builder builder = new TagContainer.Builder();
        payloads.forEach((key, payload) -> addTagsFromPayload(registryAccess, builder, (ResourceKey<? extends Registry<?>>)key, payload));
        return builder.build();
    }

    private static <T> void addTagsFromPayload(
        RegistryAccess registryAccess, TagContainer.Builder builder, ResourceKey<? extends Registry<? extends T>> key, TagCollection.NetworkPayload payload
    ) {
        Optional<? extends Registry<? extends T>> optional = registryAccess.registry(key);
        if (optional.isPresent()) {
            builder.add(key, TagCollection.createFromNetwork(payload, (Registry<? extends T>)optional.get()));
        } else {
            LOGGER.error("Unknown registry {}", key);
        }
    }

    public static class Builder {
        private final ImmutableMap.Builder<ResourceKey<? extends Registry<?>>, TagCollection<?>> result = ImmutableMap.builder();

        public <T> TagContainer.Builder add(ResourceKey<? extends Registry<? extends T>> key, TagCollection<T> collection) {
            this.result.put(key, collection);
            return this;
        }

        public TagContainer build() {
            return new TagContainer(this.result.build());
        }
    }

    @FunctionalInterface
    interface CollectionConsumer {
        <T> void accept(ResourceKey<? extends Registry<T>> key, TagCollection<T> collection);
    }
}

