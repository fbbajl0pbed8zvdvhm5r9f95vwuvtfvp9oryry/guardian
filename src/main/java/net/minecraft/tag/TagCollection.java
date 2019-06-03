package net.minecraft.tag;

import com.google.common.collect.ImmutableMap;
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
import java.util.Optional;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.Utils;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TagCollection<T> {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new Gson();
    private static final int EXTENSION_LENGTH = ".json".length();
    private Map<Identifier, Tag<T>> tags = ImmutableMap.of();
    private final Function<Identifier, Optional<T>> getter;
    private final String dir;
    private final boolean ordered;
    private final String name;

    public TagCollection(Function<Identifier, Optional<T>> function, String string, boolean bl, String string2) {
        this.getter = function;
        this.dir = string;
        this.ordered = bl;
        this.name = string2;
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

    public CompletableFuture<Map<Identifier, Tag.Builder<T>>> load(ResourceManager resourceManager, Executor executor) {
        return CompletableFuture.supplyAsync(
            () -> {
                Map<Identifier, Tag.Builder<T>> map = Maps.newHashMap();

                for (Identifier identifier : resourceManager.listResources(this.dir, stringx -> stringx.endsWith(".json"))) {
                    String string = identifier.getPath();
                    Identifier identifier2 = new Identifier(
                        identifier.getNamespace(), string.substring(this.dir.length() + 1, string.length() - EXTENSION_LENGTH)
                    );

                    try {
                        for (Resource resource : resourceManager.getResources(identifier)) {
                            try (
                                InputStream inputStream = resource.asStream();
                                Reader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
                            ) {
                                JsonObject jsonObject = JsonUtils.fromJson(GSON, reader, JsonObject.class);
                                if (jsonObject == null) {
                                    LOGGER.error(
                                        "Couldn't load {} tag list {} from {} in data pack {} as it's empty or null",
                                        this.name,
                                        identifier2,
                                        identifier,
                                        resource.getSourceName()
                                    );
                                } else {
                                    map.computeIfAbsent(
                                            identifier2, identifierx -> Utils.make(Tag.Builder.create(), builder -> builder.setOrdered(this.ordered))
                                        )
                                        .add(this.getter, jsonObject);
                                }
                            } catch (IOException | RuntimeException exception) {
                                LOGGER.error(
                                    "Couldn't read {} tag list {} from {} in data pack {}",
                                    this.name,
                                    identifier2,
                                    identifier,
                                    resource.getSourceName(),
                                    exception
                                );
                            } finally {
                                IOUtils.closeQuietly(resource);
                            }
                        }
                    } catch (IOException iOException) {
                        LOGGER.error("Couldn't read {} tag list {} from {}", this.name, identifier2, identifier, iOException);
                    }
                }

                return map;
            },
            executor
        );
    }

    public void m_13503122(Map<Identifier, Tag.Builder<T>> map) {
        Map<Identifier, Tag<T>> map2 = Maps.newHashMap();

        while (!map.isEmpty()) {
            boolean bl = false;
            Iterator<Entry<Identifier, Tag.Builder<T>>> iterator = map.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry<Identifier, Tag.Builder<T>> entry = iterator.next();
                Tag.Builder<T> builder = entry.getValue();
                if (builder.canBuild(map2::get)) {
                    bl = true;
                    Identifier identifier = entry.getKey();
                    map2.put(identifier, builder.build(identifier));
                    iterator.remove();
                }
            }

            if (!bl) {
                map.forEach(
                    (identifierx, builderx) -> LOGGER.error(
                        "Couldn't load {} tag {} as it either references another tag that doesn't exist, or ultimately references itself",
                        this.name,
                        identifierx
                    )
                );
                break;
            }
        }

        map.forEach((identifierx, builderx) -> {
            Tag var10000 = map2.put(identifierx, builderx.build(identifierx));
        });
        this.m_79337830(map2);
    }

    protected void m_79337830(Map<Identifier, Tag<T>> map) {
        this.tags = ImmutableMap.copyOf(map);
    }

    public Map<Identifier, Tag<T>> getAll() {
        return this.tags;
    }
}

