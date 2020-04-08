package net.minecraft.tag;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.ImmutableBiMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TagContainer<T> {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new Gson();
    private static final int JSON_EXTENSION_LENGTH = ".json".length();
    private final Tag<T> field_23691 = Tag.of(ImmutableSet.of());
    private BiMap<Identifier, Tag<T>> entries = HashBiMap.create();
    private final Function<Identifier, Optional<T>> getter;
    private final String dataType;
    private final String entryType;

    public TagContainer(Function<Identifier, Optional<T>> getter, String dataType, String string) {
        this.getter = getter;
        this.dataType = dataType;
        this.entryType = string;
    }

    @Nullable
    public Tag<T> get(Identifier id) {
        return this.entries.get(id);
    }

    public Tag<T> getOrCreate(Identifier id) {
        return this.entries.getOrDefault(id, this.field_23691);
    }

    @Environment(EnvType.CLIENT)
    public Tag<T> method_27068() {
        return this.field_23691;
    }

    @Nullable
    public Identifier method_26796(Tag<T> tag) {
        return tag instanceof Tag.Identified ? ((Tag.Identified)tag).getId() : this.entries.inverse().get(tag);
    }

    public Identifier method_26798(Tag<T> tag) {
        Identifier identifier = this.method_26796(tag);
        if (identifier == null) {
            throw new IllegalStateException("Unrecognized tag");
        } else {
            return identifier;
        }
    }

    public Collection<Identifier> getKeys() {
        return this.entries.keySet();
    }

    public CompletableFuture<Map<Identifier, Tag.Builder>> prepareReload(ResourceManager manager, Executor executor) {
        return CompletableFuture.supplyAsync(
            () -> {
                Map<Identifier, Tag.Builder> map = Maps.newHashMap();

                for (Identifier identifier : manager.findResources(this.dataType, stringx -> stringx.endsWith(".json"))) {
                    String string = identifier.getPath();
                    Identifier identifier2 = new Identifier(
                        identifier.getNamespace(), string.substring(this.dataType.length() + 1, string.length() - JSON_EXTENSION_LENGTH)
                    );

                    try {
                        for (Resource resource : manager.getAllResources(identifier)) {
                            try (
                                InputStream inputStream = resource.getInputStream();
                                Reader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
                            ) {
                                JsonObject jsonObject = JsonHelper.deserialize(GSON, reader, JsonObject.class);
                                if (jsonObject == null) {
                                    LOGGER.error(
                                        "Couldn't load {} tag list {} from {} in data pack {} as it is empty or null",
                                        this.entryType,
                                        identifier2,
                                        identifier,
                                        resource.getResourcePackName()
                                    );
                                } else {
                                    map.computeIfAbsent(identifier2, identifierx -> Tag.Builder.create()).read(jsonObject, resource.getResourcePackName());
                                }
                            } catch (IOException | RuntimeException exception) {
                                LOGGER.error(
                                    "Couldn't read {} tag list {} from {} in data pack {}",
                                    this.entryType,
                                    identifier2,
                                    identifier,
                                    resource.getResourcePackName(),
                                    exception
                                );
                            } finally {
                                IOUtils.closeQuietly(resource);
                            }
                        }
                    } catch (IOException iOException) {
                        LOGGER.error("Couldn't read {} tag list {} from {}", this.entryType, identifier2, identifier, iOException);
                    }
                }

                return map;
            },
            executor
        );
    }

    @Environment(EnvType.CLIENT)
    public Collection<Identifier> getTagsFor(T object) {
        List<Identifier> list = Lists.newArrayList();

        for (Entry<Identifier, Tag<T>> entry : this.entries.entrySet()) {
            if (entry.getValue().contains(object)) {
                list.add(entry.getKey());
            }
        }

        return list;
    }

    public void applyReload(Map<Identifier, Tag.Builder> map) {
        Map<Identifier, Tag<T>> map2 = Maps.newHashMap();
        Function<Identifier, Tag<T>> function = map2::get;
        Function<Identifier, T> function2 = identifier -> this.getter.apply(identifier).orElse(null);

        while (!map.isEmpty()) {
            boolean bl = false;
            Iterator<Entry<Identifier, Tag.Builder>> iterator = map.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry<Identifier, Tag.Builder> entry = iterator.next();
                Optional<Tag<T>> optional = entry.getValue().build(function, function2);
                if (optional.isPresent()) {
                    map2.put(entry.getKey(), optional.get());
                    iterator.remove();
                    bl = true;
                }
            }

            if (!bl) {
                break;
            }
        }

        map.forEach(
            (identifier, builder) -> LOGGER.error(
                "Couldn't load {} tag {} as it is missing following references: {}",
                this.entryType,
                identifier,
                builder.streamUnresolvedEntries(function, function2).map(Objects::toString).collect(Collectors.joining(","))
            )
        );
        this.setEntries(map2);
    }

    protected void setEntries(Map<Identifier, Tag<T>> entries) {
        this.entries = ImmutableBiMap.copyOf(entries);
    }

    public Map<Identifier, Tag<T>> getEntries() {
        return this.entries;
    }
}

