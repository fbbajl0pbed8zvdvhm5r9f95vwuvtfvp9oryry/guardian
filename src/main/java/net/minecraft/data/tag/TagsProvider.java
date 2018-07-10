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
import java.util.Map.Entry;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.HashCache;
import net.minecraft.resource.Identifier;
import net.minecraft.tag.Tag;
import net.minecraft.tag.TagCollection;
import net.minecraft.util.registry.IdRegistry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class TagsProvider<T> implements DataProvider {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    protected final DataGenerator generator;
    protected final IdRegistry<Identifier, T> registry;
    protected final Map<Tag<T>, Tag.Builder<T>> builders = Maps.newLinkedHashMap();

    protected TagsProvider(DataGenerator dataGenerator, IdRegistry<Identifier, T> idRegistry) {
        this.generator = dataGenerator;
        this.registry = idRegistry;
    }

    protected abstract void addTags();

    @Override
    public void run(HashCache hashCache) throws IOException {
        this.builders.clear();
        this.addTags();
        TagCollection<T> tagCollection = new TagCollection<>(identifierx -> false, identifierx -> null, "", false, "generated");

        for (Entry<Tag<T>, Tag.Builder<T>> entry : this.builders.entrySet()) {
            Identifier identifier = entry.getKey().getId();
            if (!entry.getValue().canBuild(tagCollection::get)) {
                throw new UnsupportedOperationException("Unsupported referencing of tags!");
            }

            Tag<T> tag = entry.getValue().build(identifier);
            JsonObject jsonObject = tag.serialize(this.registry::getKey);
            Path path = this.getPath(identifier);
            tagCollection.add(tag);
            this.useTags(tagCollection);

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
        }
    }

    protected abstract void useTags(TagCollection<T> tagCollection);

    protected abstract Path getPath(Identifier identifier);

    protected Tag.Builder<T> getBuilder(Tag<T> tag) {
        return this.builders.computeIfAbsent(tag, tagx -> Tag.Builder.create());
    }
}

