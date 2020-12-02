package net.minecraft.tags;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TagLoader<T> {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new Gson();
    private static final int PATH_SUFFIX_LENGTH = ".json".length();
    private final Function<ResourceLocation, Optional<T>> idToValue;
    private final String directory;
    private final String name;

    public TagLoader(Function<ResourceLocation, Optional<T>> function, String string, String string2) {
        this.idToValue = function;
        this.directory = string;
        this.name = string2;
    }

    public CompletableFuture<Map<ResourceLocation, Tag.Builder>> prepare(ResourceManager resourceManager, Executor executor) {
        return CompletableFuture.supplyAsync(
            () -> {
                Map<ResourceLocation, Tag.Builder> map = Maps.newHashMap();

                for (ResourceLocation resourceLocation : resourceManager.listResources(this.directory, stringx -> stringx.endsWith(".json"))) {
                    String string = resourceLocation.getPath();
                    ResourceLocation resourceLocation2 = new ResourceLocation(
                        resourceLocation.getNamespace(), string.substring(this.directory.length() + 1, string.length() - PATH_SUFFIX_LENGTH)
                    );

                    try {
                        for (Resource resource : resourceManager.getResources(resourceLocation)) {
                            try (
                                InputStream inputStream = resource.getInputStream();
                                Reader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
                            ) {
                                JsonObject jsonObject = GsonHelper.fromJson(GSON, reader, JsonObject.class);
                                if (jsonObject == null) {
                                    LOGGER.error(
                                        "Couldn't load {} tag list {} from {} in data pack {} as it is empty or null",
                                        this.name,
                                        resourceLocation2,
                                        resourceLocation,
                                        resource.getSourceName()
                                    );
                                } else {
                                    map.computeIfAbsent(resourceLocation2, resourceLocationx -> Tag.Builder.tag())
                                        .addFromJson(jsonObject, resource.getSourceName());
                                }
                            } catch (IOException | RuntimeException exception) {
                                LOGGER.error(
                                    "Couldn't read {} tag list {} from {} in data pack {}",
                                    this.name,
                                    resourceLocation2,
                                    resourceLocation,
                                    resource.getSourceName(),
                                    exception
                                );
                            } finally {
                                IOUtils.closeQuietly(resource);
                            }
                        }
                    } catch (IOException iOException) {
                        LOGGER.error("Couldn't read {} tag list {} from {}", this.name, resourceLocation2, resourceLocation, iOException);
                    }
                }

                return map;
            },
            executor
        );
    }

    private static void visitDependenciesAndElement(
        Map<ResourceLocation, Tag.Builder> map,
        Multimap<ResourceLocation, ResourceLocation> multimap,
        Set<ResourceLocation> set,
        ResourceLocation resourceLocation,
        BiConsumer<ResourceLocation, Tag.Builder> biConsumer
    ) {
        if (set.add(resourceLocation)) {
            multimap.get(resourceLocation).forEach(resourceLocationx -> visitDependenciesAndElement(map, multimap, set, resourceLocationx, biConsumer));
            Tag.Builder builder = map.get(resourceLocation);
            if (builder != null) {
                biConsumer.accept(resourceLocation, builder);
            }
        }
    }

    private static boolean isCyclic(
        Multimap<ResourceLocation, ResourceLocation> multimap, ResourceLocation resourceLocation, ResourceLocation resourceLocation2
    ) {
        Collection<ResourceLocation> collection = multimap.get(resourceLocation2);
        return collection.contains(resourceLocation)
            ? true
            : collection.stream().anyMatch(resourceLocation2x -> isCyclic(multimap, resourceLocation, resourceLocation2x));
    }

    private static void addDependencyIfNotCyclic(
        Multimap<ResourceLocation, ResourceLocation> multimap, ResourceLocation resourceLocation, ResourceLocation resourceLocation2
    ) {
        if (!isCyclic(multimap, resourceLocation, resourceLocation2)) {
            multimap.put(resourceLocation, resourceLocation2);
        }
    }

    public TagCollection<T> load(Map<ResourceLocation, Tag.Builder> map) {
        Map<ResourceLocation, Tag<T>> map2 = Maps.newHashMap();
        Function<ResourceLocation, Tag<T>> function = map2::get;
        Function<ResourceLocation, T> function2 = resourceLocation -> this.idToValue.apply(resourceLocation).orElse(null);
        Multimap<ResourceLocation, ResourceLocation> multimap = HashMultimap.create();
        map.forEach(
            (resourceLocation, builder) -> builder.visitRequiredDependencies(
                resourceLocation2 -> addDependencyIfNotCyclic(multimap, resourceLocation, resourceLocation2)
            )
        );
        map.forEach(
            (resourceLocation, builder) -> builder.visitOptionalDependencies(
                resourceLocation2 -> addDependencyIfNotCyclic(multimap, resourceLocation, resourceLocation2)
            )
        );
        Set<ResourceLocation> set = Sets.newHashSet();
        map.keySet()
            .forEach(
                resourceLocation -> visitDependenciesAndElement(
                    map,
                    multimap,
                    set,
                    resourceLocation,
                    (resourceLocationx, builder) -> builder.build(function, function2)
                        .ifLeft(
                            collection -> LOGGER.error(
                                "Couldn't load {} tag {} as it is missing following references: {}",
                                this.name,
                                resourceLocationx,
                                collection.stream().map(Objects::toString).collect(Collectors.joining(","))
                            )
                        )
                        .ifRight(tag -> {
                            Tag var10000 = map2.put(resourceLocationx, (Tag<T>)tag);
                        })
                )
            );
        return TagCollection.of(map2);
    }
}

