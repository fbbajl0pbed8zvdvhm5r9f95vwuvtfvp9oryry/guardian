package net.minecraft.data.server;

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
import net.minecraft.data.DataCache;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.tag.Tag;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class AbstractTagProvider<T> implements DataProvider {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    protected final DataGenerator root;
    protected final Registry<T> registry;
    private final Map<Identifier, Tag.Builder> tagBuilders = Maps.newLinkedHashMap();

    protected AbstractTagProvider(DataGenerator root, Registry<T> registry) {
        this.root = root;
        this.registry = registry;
    }

    protected abstract void configure();

    @Override
    public void run(DataCache cache) {
        this.tagBuilders.clear();
        this.configure();
        this.tagBuilders
            .forEach(
                (id, builder) -> {
                    List<Tag.TrackedEntry> list = builder.streamEntries()
                        .filter(trackedEntry -> !trackedEntry.getEntry().method_32832(this.registry::containsId, this.tagBuilders::containsKey))
                        .collect(Collectors.toList());
                    if (!list.isEmpty()) {
                        throw new IllegalArgumentException(
                            String.format(
                                "Couldn't define tag %s as it is missing following references: %s",
                                id,
                                list.stream().map(Objects::toString).collect(Collectors.joining(","))
                            )
                        );
                    }

                    JsonObject jsonObject = builder.toJson();
                    Path path = this.getOutput(id);

                    try {
                        String string = GSON.toJson(jsonObject);
                        String string2 = SHA1.hashUnencodedChars(string).toString();
                        if (!Objects.equals(cache.getOldSha1(path), string2) || !Files.exists(path)) {
                            Files.createDirectories(path.getParent());

                            try (BufferedWriter bufferedWriter = Files.newBufferedWriter(path)) {
                                bufferedWriter.write(string);
                            }
                        }

                        cache.updateSha1(path, string2);
                    } catch (IOException iOException) {
                        LOGGER.error("Couldn't save tags to {}", path, iOException);
                    }
                }
            );
    }

    protected abstract Path getOutput(Identifier id);

    protected AbstractTagProvider.ObjectBuilder<T> getOrCreateTagBuilder(Tag.Identified<T> tag) {
        Tag.Builder builder = this.getTagBuilder(tag);
        return new AbstractTagProvider.ObjectBuilder<>(builder, this.registry, "vanilla");
    }

    protected Tag.Builder getTagBuilder(Tag.Identified<T> tag) {
        return this.tagBuilders.computeIfAbsent(tag.getId(), id -> new Tag.Builder());
    }

    public static class ObjectBuilder<T> {
        private final Tag.Builder builder;
        private final Registry<T> registry;
        private final String source;

        private ObjectBuilder(Tag.Builder builder, Registry<T> registry, String source) {
            this.builder = builder;
            this.registry = registry;
            this.source = source;
        }

        public AbstractTagProvider.ObjectBuilder<T> add(T element) {
            this.builder.add(this.registry.getId(element), this.source);
            return this;
        }

        public AbstractTagProvider.ObjectBuilder<T> method_35922(Identifier identifier) {
            this.builder.addOptional(identifier, this.source);
            return this;
        }

        public AbstractTagProvider.ObjectBuilder<T> addTag(Tag.Identified<T> identifiedTag) {
            this.builder.addTag(identifiedTag.getId(), this.source);
            return this;
        }

        public AbstractTagProvider.ObjectBuilder<T> method_35923(Identifier identifier) {
            this.builder.addOptionalTag(identifier, this.source);
            return this;
        }

        @SafeVarargs
        public final AbstractTagProvider.ObjectBuilder<T> add(T... elements) {
            Stream.<T>of(elements).map(this.registry::getId).forEach(id -> this.builder.add(id, this.source));
            return this;
        }
    }
}

