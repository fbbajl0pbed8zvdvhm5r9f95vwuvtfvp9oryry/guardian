package net.minecraft.data.tags;

import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.Registry;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.HashCache;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.Tag;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class TagsProvider<T> implements DataProvider {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    protected final DataGenerator generator;
    protected final Registry<T> registry;
    private final Map<ResourceLocation, Tag.Builder> builders = Maps.newLinkedHashMap();

    protected TagsProvider(DataGenerator generator, Registry<T> registry) {
        this.generator = generator;
        this.registry = registry;
    }

    protected abstract void addTags();

    /**
     * Performs this provider's action.
     */
    @Override
    public void run(HashCache cache) {
        this.builders.clear();
        this.addTags();
        this.builders
            .forEach(
                (resourceLocation, builder) -> {
                    List<Tag.BuilderEntry> list = builder.getEntries()
                        .filter(builderEntry -> !builderEntry.getEntry().verifyIfPresent(this.registry::containsKey, this.builders::containsKey))
                        .collect(Collectors.toList());
                    if (!list.isEmpty()) {
                        throw new IllegalArgumentException(
                            String.format(
                                "Couldn't define tag %s as it is missing following references: %s",
                                resourceLocation,
                                list.stream().map(Objects::toString).collect(Collectors.joining(","))
                            )
                        );
                    }

                    JsonObject jsonObject = builder.serializeToJson();
                    Path path = this.getPath(resourceLocation);

                    try {
                        String string = GSON.toJson(jsonObject);
                        String string2 = SHA1.hashUnencodedChars(string).toString();
                        if (!Objects.equals(cache.getHash(path), string2) || !Files.exists(path)) {
                            Files.createDirectories(path.getParent());

                            try (BufferedWriter bufferedWriter = Files.newBufferedWriter(path)) {
                                bufferedWriter.write(string);
                            }
                        }

                        cache.putNew(path, string2);
                    } catch (IOException iOException) {
                        LOGGER.error("Couldn't save tags to {}", path, iOException);
                    }
                }
            );
    }

    /**
     * Resolves a Path for the location to save the given tag.
     */
    protected abstract Path getPath(ResourceLocation id);

    protected TagsProvider.TagAppender<T> tag(Tag.Named<T> tag) {
        Tag.Builder builder = this.getOrCreateRawBuilder(tag);
        return new TagsProvider.TagAppender<>(builder, this.registry, "vanilla");
    }

    protected Tag.Builder getOrCreateRawBuilder(Tag.Named<T> tag) {
        return this.builders.computeIfAbsent(tag.getName(), resourceLocation -> new Tag.Builder());
    }

    protected static class TagAppender<T> {
        private final Tag.Builder builder;
        private final Registry<T> registry;
        private final String source;

        TagAppender(Tag.Builder builder, Registry<T> registry, String source) {
            this.builder = builder;
            this.registry = registry;
            this.source = source;
        }

        public TagsProvider.TagAppender<T> add(T item) {
            this.builder.addElement(this.registry.getKey(item), this.source);
            return this;
        }

        public TagsProvider.TagAppender<T> addOptional(ResourceLocation location) {
            this.builder.addOptionalElement(location, this.source);
            return this;
        }

        public TagsProvider.TagAppender<T> addTag(Tag.Named<T> tag) {
            this.builder.addTag(tag.getName(), this.source);
            return this;
        }

        public TagsProvider.TagAppender<T> addOptionalTag(ResourceLocation location) {
            this.builder.addOptionalTag(location, this.source);
            return this;
        }

        @SafeVarargs
        public final TagsProvider.TagAppender<T> add(T... toAdd) {
            Stream.<T>of(toAdd).map(this.registry::getKey).forEach(resourceLocation -> this.builder.addElement(resourceLocation, this.source));
            return this;
        }
    }
}

