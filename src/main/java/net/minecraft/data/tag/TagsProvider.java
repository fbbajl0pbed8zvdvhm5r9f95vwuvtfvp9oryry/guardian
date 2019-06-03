package net.minecraft.data.tag;

import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.HashCache;
import net.minecraft.resource.Identifier;
import net.minecraft.tag.Tag;
import net.minecraft.tag.TagCollection;
import net.minecraft.util.registry.Registry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class TagsProvider<T> implements DataProvider {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    protected final DataGenerator generator;
    protected final Registry<T> registry;
    protected final Map<Tag<T>, Tag.Builder<T>> builders = Maps.newLinkedHashMap();

    protected TagsProvider(DataGenerator dataGenerator, Registry<T> registry) {
        this.generator = dataGenerator;
        this.registry = registry;
    }

    protected abstract void addTags();

    @Override
    public void run(HashCache hashCache) {
        this.builders.clear();
        this.addTags();
        TagCollection<T> tagCollection = new TagCollection<>(identifier -> Optional.empty(), "", false, "generated");
        Map<Identifier, Tag.Builder<T>> map = this.builders.entrySet().stream().collect(Collectors.toMap(entry -> entry.getKey().getId(), Entry::getValue));
        tagCollection.m_13503122(map);
        tagCollection.getAll().forEach((identifier, tag) -> {
            JsonObject jsonObject = tag.serialize(this.registry::getKey);
            Path path = this.getPath(identifier);

            try {
                String string = GSON.toJson(jsonObject);
                String string2 = SHA1.hashUnencodedChars(string).toString();
                if (!Objects.equals(hashCache.get(path), string2) || !Files.exists(path)) {
                    Files.createDirectories(path.getParent());

                    try (BufferedWriter bufferedWriter = Files.newBufferedWriter(path)) {
                        bufferedWriter.write(string);
                    }
                }

                hashCache.put(path, string2);
            } catch (IOException iOException) {
                LOGGER.error("Couldn't save tags to {}", path, iOException);
            }
        });
        this.useTags(tagCollection);
    }

    protected abstract void useTags(TagCollection<T> tagCollection);

    protected abstract Path getPath(Identifier identifier);

    protected Tag.Builder<T> getBuilder(Tag<T> tag) {
        return this.builders.computeIfAbsent(tag, tagx -> Tag.Builder.create());
    }
}

