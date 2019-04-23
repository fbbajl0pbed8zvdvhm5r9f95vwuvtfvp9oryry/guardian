package net.minecraft.data.server;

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
import net.minecraft.data.DataCache;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.tag.Tag;
import net.minecraft.tag.TagContainer;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class AbstractTagProvider<T> implements DataProvider {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    protected final DataGenerator root;
    protected final Registry<T> registry;
    protected final Map<Tag<T>, Tag.Builder<T>> field_11481 = Maps.newLinkedHashMap();

    protected AbstractTagProvider(DataGenerator dataGenerator, Registry<T> registry) {
        this.root = dataGenerator;
        this.registry = registry;
    }

    protected abstract void configure();

    @Override
    public void run(DataCache dataCache) throws IOException {
        this.field_11481.clear();
        this.configure();
        TagContainer<T> tagContainer = new TagContainer<>(identifierx -> Optional.empty(), "", false, "generated");

        for (Entry<Tag<T>, Tag.Builder<T>> entry : this.field_11481.entrySet()) {
            Identifier identifier = entry.getKey().getId();
            if (!entry.getValue().applyTagGetter(tagContainer::get)) {
                throw new UnsupportedOperationException("Unsupported referencing of tags!");
            }

            Tag<T> tag = entry.getValue().build(identifier);
            JsonObject jsonObject = tag.toJson(this.registry::getId);
            Path path = this.getOutput(identifier);
            tagContainer.add(tag);
            this.method_10511(tagContainer);

            try {
                String string = GSON.toJson(jsonObject);
                String string2 = SHA1.hashUnencodedChars(string).toString();
                if (!Objects.equals(dataCache.getOldSha1(path), string2) || !Files.exists(path)) {
                    Files.createDirectories(path.getParent());

                    try (BufferedWriter bufferedWriter = Files.newBufferedWriter(path)) {
                        bufferedWriter.write(string);
                    }
                }

                dataCache.updateSha1(path, string2);
            } catch (IOException iOException) {
                LOGGER.error("Couldn't save tags to {}", path, iOException);
            }
        }
    }

    protected abstract void method_10511(TagContainer<T> tagContainer);

    protected abstract Path getOutput(Identifier identifier);

    protected Tag.Builder<T> method_10512(Tag<T> tag) {
        return this.field_11481.computeIfAbsent(tag, tagx -> Tag.Builder.create());
    }
}

