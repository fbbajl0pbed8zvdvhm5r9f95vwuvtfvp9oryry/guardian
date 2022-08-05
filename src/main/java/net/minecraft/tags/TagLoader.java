package net.minecraft.tags;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;
import com.google.common.collect.ImmutableSet.Builder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;

public class TagLoader<T> {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String PATH_SUFFIX = ".json";
    private static final int PATH_SUFFIX_LENGTH = ".json".length();
    final Function<ResourceLocation, Optional<T>> idToValue;
    private final String directory;

    public TagLoader(Function<ResourceLocation, Optional<T>> idToValue, String directory) {
        this.idToValue = idToValue;
        this.directory = directory;
    }

    public Map<ResourceLocation, List<TagLoader.EntryWithSource>> load(ResourceManager resourceManager) {
        Map<ResourceLocation, List<TagLoader.EntryWithSource>> map = Maps.newHashMap();

        for (Entry<ResourceLocation, List<Resource>> entry : resourceManager.listResourceStacks(
                this.directory, resourceLocationx -> resourceLocationx.getPath().endsWith(".json")
            )
            .entrySet()) {
            ResourceLocation resourceLocation = entry.getKey();
            String string = resourceLocation.getPath();
            ResourceLocation resourceLocation2 = new ResourceLocation(
                resourceLocation.getNamespace(), string.substring(this.directory.length() + 1, string.length() - PATH_SUFFIX_LENGTH)
            );

            for (Resource resource : entry.getValue()) {
                try (Reader reader = resource.openAsReader()) {
                    JsonElement jsonElement = JsonParser.parseReader(reader);
                    List<TagLoader.EntryWithSource> list = map.computeIfAbsent(resourceLocation2, resourceLocationx -> new ArrayList<>());
                    TagFile tagFile = TagFile.CODEC.parse(new Dynamic<>(JsonOps.INSTANCE, jsonElement)).getOrThrow(false, LOGGER::error);
                    if (tagFile.replace()) {
                        list.clear();
                    }

                    String string2 = resource.sourcePackId();
                    tagFile.entries().forEach(tagEntry -> list.add(new TagLoader.EntryWithSource(tagEntry, string2)));
                } catch (Exception exception) {
                    LOGGER.error("Couldn't read tag list {} from {} in data pack {}", resourceLocation2, resourceLocation, resource.sourcePackId(), exception);
                }
            }
        }

        return map;
    }

    private static void visitDependenciesAndElement(
        Map<ResourceLocation, List<TagLoader.EntryWithSource>> builders,
        Multimap<ResourceLocation, ResourceLocation> dependencyNames,
        Set<ResourceLocation> names,
        ResourceLocation name,
        BiConsumer<ResourceLocation, List<TagLoader.EntryWithSource>> visitor
    ) {
        if (names.add(name)) {
            dependencyNames.get(name).forEach(resourceLocation -> visitDependenciesAndElement(builders, dependencyNames, names, resourceLocation, visitor));
            List<TagLoader.EntryWithSource> list = builders.get(name);
            if (list != null) {
                visitor.accept(name, list);
            }
        }
    }

    private static boolean isCyclic(Multimap<ResourceLocation, ResourceLocation> dependencyNames, ResourceLocation name, ResourceLocation dependencyName) {
        Collection<ResourceLocation> collection = dependencyNames.get(dependencyName);
        return collection.contains(name) ? true : collection.stream().anyMatch(resourceLocation2 -> isCyclic(dependencyNames, name, resourceLocation2));
    }

    private static void addDependencyIfNotCyclic(
        Multimap<ResourceLocation, ResourceLocation> dependencyNames, ResourceLocation name, ResourceLocation dependencyName
    ) {
        if (!isCyclic(dependencyNames, name, dependencyName)) {
            dependencyNames.put(name, dependencyName);
        }
    }

    private Either<Collection<TagLoader.EntryWithSource>, Collection<T>> build(TagEntry.Lookup<T> lookup, List<TagLoader.EntryWithSource> list) {
        Builder<T> builder = ImmutableSet.builder();
        List<TagLoader.EntryWithSource> list2 = new ArrayList<>();

        for (TagLoader.EntryWithSource entryWithSource : list) {
            if (!entryWithSource.entry().build(lookup, builder::add)) {
                list2.add(entryWithSource);
            }
        }

        return list2.isEmpty() ? Either.right(builder.build()) : Either.left(list2);
    }

    public Map<ResourceLocation, Collection<T>> build(Map<ResourceLocation, List<TagLoader.EntryWithSource>> builders) {
        final Map<ResourceLocation, Collection<T>> map = Maps.newHashMap();
        TagEntry.Lookup<T> lookup = new TagEntry.Lookup<T>() {
            @Nullable
            @Override
            public T element(ResourceLocation elementLocation) {
                return TagLoader.this.idToValue.apply(elementLocation).orElse(null);
            }

            @Nullable
            @Override
            public Collection<T> tag(ResourceLocation tagLocation) {
                return map.get(tagLocation);
            }
        };
        Multimap<ResourceLocation, ResourceLocation> multimap = HashMultimap.create();
        builders.forEach(
            (resourceLocation, list) -> list.forEach(
                entryWithSource -> entryWithSource.entry
                    .visitRequiredDependencies(dependencyName -> addDependencyIfNotCyclic(multimap, resourceLocation, dependencyName))
            )
        );
        builders.forEach(
            (resourceLocation, list) -> list.forEach(
                entryWithSource -> entryWithSource.entry
                    .visitOptionalDependencies(resourceLocation2 -> addDependencyIfNotCyclic(multimap, resourceLocation, resourceLocation2))
            )
        );
        Set<ResourceLocation> set = Sets.newHashSet();
        builders.keySet()
            .forEach(
                resourceLocation -> visitDependenciesAndElement(
                    builders,
                    multimap,
                    set,
                    resourceLocation,
                    (resourceLocationx, list) -> this.build(lookup, list)
                        .ifLeft(
                            collection -> LOGGER.error(
                                "Couldn't load tag {} as it is missing following references: {}",
                                resourceLocationx,
                                collection.stream().map(Objects::toString).collect(Collectors.joining(", "))
                            )
                        )
                        .ifRight(collection -> map.put(resourceLocationx, (Collection<T>)collection))
                )
            );
        return map;
    }

    public Map<ResourceLocation, Collection<T>> loadAndBuild(ResourceManager resourceManager) {
        return this.build(this.load(resourceManager));
    }

    public record EntryWithSource(TagEntry entry, String source) {
        @Override
        public String toString() {
            return this.entry + " (from " + this.source + ")";
        }
    }
}

