package net.minecraft.data.tags;

import com.google.common.collect.Maps;
import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.Registry;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagBuilder;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagFile;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.TagManager;
import org.slf4j.Logger;

public abstract class TagsProvider<T> implements DataProvider {
    private static final Logger LOGGER = LogUtils.getLogger();
    protected final DataGenerator.PathProvider pathProvider;
    protected final Registry<T> registry;
    private final Map<ResourceLocation, TagBuilder> builders = Maps.newLinkedHashMap();

    protected TagsProvider(DataGenerator generator, Registry<T> registry) {
        this.pathProvider = generator.createPathProvider(DataGenerator.Target.DATA_PACK, TagManager.getTagDir(registry.key()));
        this.registry = registry;
    }

    /**
     * Gets a name for this provider, to use in logging.
     */
    @Override
    public final String getName() {
        return "Tags for " + this.registry.key().location();
    }

    protected abstract void addTags();

    @Override
    public void run(CachedOutput output) {
        this.builders.clear();
        this.addTags();
        this.builders
            .forEach(
                (resourceLocation, tagBuilder) -> {
                    List<TagEntry> list = tagBuilder.build();
                    List<TagEntry> list2 = list.stream()
                        .filter(tagEntry -> !tagEntry.verifyIfPresent(this.registry::containsKey, this.builders::containsKey))
                        .toList();
                    if (!list2.isEmpty()) {
                        throw new IllegalArgumentException(
                            String.format(
                                Locale.ROOT,
                                "Couldn't define tag %s as it is missing following references: %s",
                                resourceLocation,
                                list2.stream().map(Objects::toString).collect(Collectors.joining(","))
                            )
                        );
                    }

                    JsonElement jsonElement = TagFile.CODEC.encodeStart(JsonOps.INSTANCE, new TagFile(list, false)).getOrThrow(false, LOGGER::error);
                    Path path = this.pathProvider.json(resourceLocation);

                    try {
                        DataProvider.saveStable(output, jsonElement, path);
                    } catch (IOException iOException) {
                        LOGGER.error("Couldn't save tags to {}", path, iOException);
                    }
                }
            );
    }

    protected TagsProvider.TagAppender<T> tag(TagKey<T> tag) {
        TagBuilder tagBuilder = this.getOrCreateRawBuilder(tag);
        return new TagsProvider.TagAppender<>(tagBuilder, this.registry);
    }

    protected TagBuilder getOrCreateRawBuilder(TagKey<T> tag) {
        return this.builders.computeIfAbsent(tag.location(), resourceLocation -> TagBuilder.create());
    }

    protected static class TagAppender<T> {
        private final TagBuilder builder;
        private final Registry<T> registry;

        TagAppender(TagBuilder builder, Registry<T> registry) {
            this.builder = builder;
            this.registry = registry;
        }

        public TagsProvider.TagAppender<T> add(T item) {
            this.builder.addElement(this.registry.getKey(item));
            return this;
        }

        @SafeVarargs
        public final TagsProvider.TagAppender<T> add(ResourceKey<T>... toAdd) {
            for (ResourceKey<T> resourceKey : toAdd) {
                this.builder.addElement(resourceKey.location());
            }

            return this;
        }

        public TagsProvider.TagAppender<T> addOptional(ResourceLocation location) {
            this.builder.addOptionalElement(location);
            return this;
        }

        public TagsProvider.TagAppender<T> addTag(TagKey<T> tag) {
            this.builder.addTag(tag.location());
            return this;
        }

        public TagsProvider.TagAppender<T> addOptionalTag(ResourceLocation location) {
            this.builder.addOptionalTag(location);
            return this;
        }

        @SafeVarargs
        public final TagsProvider.TagAppender<T> add(T... toAdd) {
            Stream.<T>of(toAdd).map(this.registry::getKey).forEach(resourceLocation -> this.builder.addElement(resourceLocation));
            return this;
        }
    }
}

