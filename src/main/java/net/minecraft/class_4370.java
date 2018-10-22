package net.minecraft;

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
import net.minecraft.tag.Tag;
import net.minecraft.tag.TagContainer;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class class_4370<T> implements class_4345 {
    private static final Logger field_21484 = LogManager.getLogger();
    private static final Gson field_21485 = new GsonBuilder().setPrettyPrinting().create();
    protected final class_4344 field_21481;
    protected final Registry<T> field_21482;
    protected final Map<Tag<T>, Tag.Builder<T>> field_21483 = Maps.newLinkedHashMap();

    protected class_4370(class_4344 lvt1, Registry<T> registry) {
        this.field_21481 = lvt1;
        this.field_21482 = registry;
    }

    protected abstract void method_20081();

    @Override
    public void method_19996(class_4346 lvt1) throws IOException {
        this.field_21483.clear();
        this.method_20081();
        TagContainer<T> tagContainer = new TagContainer<>(identifierx -> false, identifierx -> null, "", false, "generated");

        for (Entry<Tag<T>, Tag.Builder<T>> entry : this.field_21483.entrySet()) {
            Identifier identifier = entry.getKey().getId();
            if (!entry.getValue().applyTagGetter(tagContainer::method_21486)) {
                throw new UnsupportedOperationException("Unsupported referencing of tags!");
            }

            Tag<T> tag = entry.getValue().build(identifier);
            JsonObject jsonObject = tag.toJson(this.field_21482::getId);
            Path path = this.method_20078(identifier);
            tagContainer.method_21488(tag);
            this.method_20080(tagContainer);

            try {
                String string = field_21485.toJson(jsonObject);
                String string2 = field_21406.hashUnencodedChars(string).toString();
                if (!Objects.equals(lvt1.method_19998(path), string2) || !Files.exists(path)) {
                    Files.createDirectories(path.getParent());

                    try (BufferedWriter bufferedWriter = Files.newBufferedWriter(path)) {
                        bufferedWriter.write(string);
                    }
                }

                lvt1.method_19999(path, string2);
            } catch (IOException iOException) {
                field_21484.error("Couldn't save tags to {}", path, iOException);
            }
        }
    }

    protected abstract void method_20080(TagContainer<T> tagContainer);

    protected abstract Path method_20078(Identifier identifier);

    protected Tag.Builder<T> method_20079(Tag<T> tag) {
        return this.field_21483.computeIfAbsent(tag, tagx -> Tag.Builder.create());
    }
}

