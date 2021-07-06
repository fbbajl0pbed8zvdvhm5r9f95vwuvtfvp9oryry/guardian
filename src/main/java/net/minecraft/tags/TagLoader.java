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
    private static final String PATH_SUFFIX = ".json";
    private static final int PATH_SUFFIX_LENGTH = ".json".length();
    private final Function<ResourceLocation, Optional<T>> idToValue;
    private final String directory;

    public TagLoader(Function<ResourceLocation, Optional<T>> idToValue, String directory) {
        this.idToValue = idToValue;
        this.directory = directory;
    }

    public Map<ResourceLocation, Tag.Builder> load(ResourceManager resourceManager) {
        Map<ResourceLocation, Tag.Builder> map = Maps.newHashMap();

        for (ResourceLocation resourceLocation : resourceManager.listResources(this.directory, path -> path.endsWith(".json"))) {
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
                                "Couldn't load tag list {} from {} in data pack {} as it is empty or null",
                                resourceLocation2,
                                resourceLocation,
                                resource.getSourceName()
                            );
                        } else {
                            map.computeIfAbsent(resourceLocation2, name -> Tag.Builder.tag()).addFromJson(jsonObject, resource.getSourceName());
                        }
                    } catch (IOException | RuntimeException exception) {
                        LOGGER.error(
                            "Couldn't read tag list {} from {} in data pack {}", resourceLocation2, resourceLocation, resource.getSourceName(), exception
                        );
                    } finally {
                        IOUtils.closeQuietly(resource);
                    }
                }
            } catch (IOException iOException) {
                LOGGER.error("Couldn't read tag list {} from {}", resourceLocation2, resourceLocation, iOException);
            }
        }

        return map;
    }

    private static void visitDependenciesAndElement(
        Map<ResourceLocation, Tag.Builder> builders,
        Multimap<ResourceLocation, ResourceLocation> dependencyNames,
        Set<ResourceLocation> names,
        ResourceLocation name,
        BiConsumer<ResourceLocation, Tag.Builder> visitor
    ) {
        if (names.add(name)) {
            dependencyNames.get(name).forEach(dependencyName -> visitDependenciesAndElement(builders, dependencyNames, names, dependencyName, visitor));
            Tag.Builder builder = builders.get(name);
            if (builder != null) {
                visitor.accept(name, builder);
            }
        }
    }

    private static boolean isCyclic(Multimap<ResourceLocation, ResourceLocation> dependencyNames, ResourceLocation name, ResourceLocation dependencyName) {
        Collection<ResourceLocation> collection = dependencyNames.get(dependencyName);
        return collection.contains(name) ? true : collection.stream().anyMatch(currentDependencyName -> isCyclic(dependencyNames, name, currentDependencyName));
    }

    private static void addDependencyIfNotCyclic(
        Multimap<ResourceLocation, ResourceLocation> dependencyNames, ResourceLocation name, ResourceLocation dependencyName
    ) {
        if (!isCyclic(dependencyNames, name, dependencyName)) {
            dependencyNames.put(name, dependencyName);
        }
    }

    public TagCollection<T> build(Map<ResourceLocation, Tag.Builder> builders) {
        Map<ResourceLocation, Tag<T>> map = Maps.newHashMap();
        Function<ResourceLocation, Tag<T>> function = map::get;
        Function<ResourceLocation, T> function2 = id -> this.idToValue.apply(id).orElse(null);
        Multimap<ResourceLocation, ResourceLocation> multimap = HashMultimap.create();
        builders.forEach((name, builder) -> builder.visitRequiredDependencies(dependencyName -> addDependencyIfNotCyclic(multimap, name, dependencyName)));
        builders.forEach((name, builder) -> builder.visitOptionalDependencies(dependencyName -> addDependencyIfNotCyclic(multimap, name, dependencyName)));
        Set<ResourceLocation> set = Sets.newHashSet();
        builders.keySet()
            .forEach(
                name -> visitDependenciesAndElement(
                    builders,
                    multimap,
                    set,
                    name,
                    (theName, builder) -> builder.build(function, function2)
                        .ifLeft(
                            references -> LOGGER.error(
                                "Couldn't load tag {} as it is missing following references: {}",
                                theName,
                                references.stream().map(Objects::toString).collect(Collectors.joining(","))
                            )
                        )
                        .ifRight(tag -> map.put(theName, (Tag<T>)tag))
                )
            );
        return TagCollection.of(map);
    }

    public TagCollection<T> loadAndBuild(ResourceManager resourceManager) {
        return this.build(this.load(resourceManager));
    }
}

