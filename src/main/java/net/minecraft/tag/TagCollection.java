package net.minecraft.tag;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.util.JsonUtils;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TagCollection<T> {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new Gson();
    private static final int EXTENSION_LENGTH = ".json".length();
    private final Map<Identifier, Tag<T>> tags = Maps.newHashMap();
    private final Function<Identifier, T> getter;
    private final Predicate<Identifier> validator;
    private final String dir;
    private final boolean ordered;
    private final String name;

    public TagCollection(Predicate<Identifier> predicate, Function<Identifier, T> function, String string, boolean bl, String string2) {
        this.validator = predicate;
        this.getter = function;
        this.dir = string;
        this.ordered = bl;
        this.name = string2;
    }

    public void add(Tag<T> tag) {
        if (this.tags.containsKey(tag.getId())) {
            throw new IllegalArgumentException("Duplicate " + this.name + " tag '" + tag.getId() + "'");
        }

        this.tags.put(tag.getId(), tag);
    }

    @Nullable
    public Tag<T> get(Identifier identifier) {
        return this.tags.get(identifier);
    }

    public Tag<T> getOrEmpty(Identifier identifier) {
        Tag<T> tag = this.tags.get(identifier);
        return tag == null ? new Tag<>(identifier) : tag;
    }

    public Collection<Identifier> getKeys() {
        return this.tags.keySet();
    }

    @Environment(EnvType.CLIENT)
    public Collection<Identifier> getMatching(T object) {
        List<Identifier> list = Lists.newArrayList();

        for (Entry<Identifier, Tag<T>> entry : this.tags.entrySet()) {
            if (entry.getValue().contains(object)) {
                list.add(entry.getKey());
            }
        }

        return list;
    }

    public void clear() {
        this.tags.clear();
    }

    public void load(ResourceManager resourceManager) {
        Map<Identifier, Tag.Builder<T>> map = Maps.newHashMap();

        for (Identifier identifier : resourceManager.listResources(this.dir, string -> string.endsWith(".json"))) {
            String string = identifier.getPath();
            Identifier identifier2 = new Identifier(identifier.getNamespace(), string.substring(this.dir.length() + 1, string.length() - EXTENSION_LENGTH));

            try {
                for (Resource resource : resourceManager.getResources(identifier)) {
                    try {
                        JsonObject jsonObject = JsonUtils.fromJson(GSON, IOUtils.toString(resource.asStream(), StandardCharsets.UTF_8), JsonObject.class);
                        if (jsonObject == null) {
                            LOGGER.error(
                                "Couldn't load "
                                    + this.name
                                    + " tag list "
                                    + identifier2
                                    + " from "
                                    + identifier
                                    + " in data pack "
                                    + resource.getSourceName()
                                    + " as it's empty or null"
                            );
                        } else {
                            Tag.Builder<T> builder = map.getOrDefault(identifier2, Tag.Builder.create());
                            builder.add(this.validator, this.getter, jsonObject);
                            map.put(identifier2, builder);
                        }
                    } catch (IOException | RuntimeException exception) {
                        LOGGER.error(
                            "Couldn't read " + this.name + " tag list " + identifier2 + " from " + identifier + " in data pack " + resource.getSourceName(),
                            exception
                        );
                    } finally {
                        IOUtils.closeQuietly(resource);
                    }
                }
            } catch (IOException iOException) {
                LOGGER.error("Couldn't read " + this.name + " tag list " + identifier2 + " from " + identifier, iOException);
            }
        }

        while (!map.isEmpty()) {
            boolean bl = false;
            Iterator<Entry<Identifier, Tag.Builder<T>>> iterator = map.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry<Identifier, Tag.Builder<T>> entry = iterator.next();
                if (entry.getValue().canBuild(this::get)) {
                    bl = true;
                    this.add(entry.getValue().build(entry.getKey()));
                    iterator.remove();
                }
            }

            if (!bl) {
                for (Entry<Identifier, Tag.Builder<T>> entry2 : map.entrySet()) {
                    LOGGER.error(
                        "Couldn't load "
                            + this.name
                            + " tag "
                            + entry2.getKey()
                            + " as it either references another tag that doesn't exist, or ultimately references itself"
                    );
                }
                break;
            }
        }

        for (Entry<Identifier, Tag.Builder<T>> entry3 : map.entrySet()) {
            this.add(entry3.getValue().setOrdered(this.ordered).build(entry3.getKey()));
        }
    }

    public Map<Identifier, Tag<T>> getAll() {
        return this.tags;
    }
}

