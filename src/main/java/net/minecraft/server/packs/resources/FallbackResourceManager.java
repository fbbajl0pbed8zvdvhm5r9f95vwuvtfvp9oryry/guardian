package net.minecraft.server.packs.resources;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.io.ByteArrayOutputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import org.slf4j.Logger;

public class FallbackResourceManager implements ResourceManager {
    static final Logger LOGGER = LogUtils.getLogger();
    protected final List<FallbackResourceManager.PackEntry> fallbacks = Lists.newArrayList();
    final PackType type;
    private final String namespace;

    public FallbackResourceManager(PackType type, String namespace) {
        this.type = type;
        this.namespace = namespace;
    }

    public void push(PackResources resources) {
        this.pushInternal(resources.getName(), resources, null);
    }

    public void push(PackResources resources, Predicate<ResourceLocation> filter) {
        this.pushInternal(resources.getName(), resources, filter);
    }

    public void pushFilterOnly(String name, Predicate<ResourceLocation> filter) {
        this.pushInternal(name, null, filter);
    }

    private void pushInternal(String name, @Nullable PackResources resources, @Nullable Predicate<ResourceLocation> filter) {
        this.fallbacks.add(new FallbackResourceManager.PackEntry(name, resources, filter));
    }

    @Override
    public Set<String> getNamespaces() {
        return ImmutableSet.of(this.namespace);
    }

    @Override
    public Optional<Resource> getResource(ResourceLocation location) {
        if (!this.isValidLocation(location)) {
            return Optional.empty();
        }

        for (int i = this.fallbacks.size() - 1; i >= 0; i--) {
            FallbackResourceManager.PackEntry packEntry = this.fallbacks.get(i);
            PackResources packResources = packEntry.resources;
            if (packResources != null && packResources.hasResource(this.type, location)) {
                return Optional.of(
                    new Resource(packResources.getName(), this.createResourceGetter(location, packResources), this.createStackMetadataFinder(location, i))
                );
            }

            if (packEntry.isFiltered(location)) {
                LOGGER.warn("Resource {} not found, but was filtered by pack {}", location, packEntry.name);
                return Optional.empty();
            }
        }

        return Optional.empty();
    }

    Resource.IoSupplier<InputStream> createResourceGetter(ResourceLocation location, PackResources resources) {
        return LOGGER.isDebugEnabled() ? () -> {
            InputStream inputStream = resources.getResource(this.type, location);
            return new FallbackResourceManager.LeakedResourceWarningInputStream(inputStream, location, resources.getName());
        } : () -> resources.getResource(this.type, location);
    }

    private boolean isValidLocation(ResourceLocation location) {
        return !location.getPath().contains("..");
    }

    @Override
    public List<Resource> getResourceStack(ResourceLocation location) {
        if (!this.isValidLocation(location)) {
            return List.of();
        }

        List<FallbackResourceManager.SinglePackResourceThunkSupplier> list = Lists.newArrayList();
        ResourceLocation resourceLocation = getMetadataLocation(location);
        String string = null;

        for (FallbackResourceManager.PackEntry packEntry : this.fallbacks) {
            if (packEntry.isFiltered(location)) {
                if (!list.isEmpty()) {
                    string = packEntry.name;
                }

                list.clear();
            } else if (packEntry.isFiltered(resourceLocation)) {
                list.forEach(FallbackResourceManager.SinglePackResourceThunkSupplier::ignoreMeta);
            }

            PackResources packResources = packEntry.resources;
            if (packResources != null && packResources.hasResource(this.type, location)) {
                list.add(new FallbackResourceManager.SinglePackResourceThunkSupplier(location, resourceLocation, packResources));
            }
        }

        if (list.isEmpty() && string != null) {
            LOGGER.info("Resource {} was filtered by pack {}", location, string);
        }

        return list.stream().map(FallbackResourceManager.SinglePackResourceThunkSupplier::create).toList();
    }

    @Override
    public Map<ResourceLocation, Resource> listResources(String path, Predicate<ResourceLocation> filter) {
        Object2IntMap<ResourceLocation> object2IntMap = new Object2IntOpenHashMap<>();
        int i = this.fallbacks.size();

        for (int j = 0; j < i; j++) {
            FallbackResourceManager.PackEntry packEntry = this.fallbacks.get(j);
            packEntry.filterAll(object2IntMap.keySet());
            if (packEntry.resources != null) {
                for (ResourceLocation resourceLocation : packEntry.resources.getResources(this.type, this.namespace, path, filter)) {
                    object2IntMap.put(resourceLocation, j);
                }
            }
        }

        Map<ResourceLocation, Resource> map = Maps.newTreeMap();

        for (Entry<ResourceLocation> entry : Object2IntMaps.fastIterable(object2IntMap)) {
            int k = entry.getIntValue();
            ResourceLocation resourceLocation2 = entry.getKey();
            PackResources packResources = this.fallbacks.get(k).resources;
            map.put(
                resourceLocation2,
                new Resource(
                    packResources.getName(), this.createResourceGetter(resourceLocation2, packResources), this.createStackMetadataFinder(resourceLocation2, k)
                )
            );
        }

        return map;
    }

    private Resource.IoSupplier<ResourceMetadata> createStackMetadataFinder(ResourceLocation location, int i) {
        return () -> {
            ResourceLocation resourceLocation2 = getMetadataLocation(location);

            for (int j = this.fallbacks.size() - 1; j >= i; j--) {
                FallbackResourceManager.PackEntry packEntry = this.fallbacks.get(j);
                PackResources packResources = packEntry.resources;
                if (packResources != null && packResources.hasResource(this.type, resourceLocation2)) {
                    try (InputStream inputStream = packResources.getResource(this.type, resourceLocation2)) {
                        return ResourceMetadata.fromJsonStream(inputStream);
                    }
                }

                if (packEntry.isFiltered(resourceLocation2)) {
                    break;
                }
            }

            return ResourceMetadata.EMPTY;
        };
    }

    private static void applyPackFiltersToExistingResources(
        FallbackResourceManager.PackEntry packEntry, Map<ResourceLocation, FallbackResourceManager.EntryStack> map
    ) {
        Iterator<java.util.Map.Entry<ResourceLocation, FallbackResourceManager.EntryStack>> iterator = map.entrySet().iterator();

        while (iterator.hasNext()) {
            java.util.Map.Entry<ResourceLocation, FallbackResourceManager.EntryStack> entry = iterator.next();
            ResourceLocation resourceLocation = entry.getKey();
            FallbackResourceManager.EntryStack entryStack = entry.getValue();
            if (packEntry.isFiltered(resourceLocation)) {
                iterator.remove();
            } else if (packEntry.isFiltered(entryStack.metadataLocation())) {
                entryStack.entries.forEach(FallbackResourceManager.SinglePackResourceThunkSupplier::ignoreMeta);
            }
        }
    }

    private void listPackResources(
        FallbackResourceManager.PackEntry entry, String path, Predicate<ResourceLocation> filter, Map<ResourceLocation, FallbackResourceManager.EntryStack> map
    ) {
        PackResources packResources = entry.resources;
        if (packResources != null) {
            for (ResourceLocation resourceLocation : packResources.getResources(this.type, this.namespace, path, filter)) {
                ResourceLocation resourceLocation2 = getMetadataLocation(resourceLocation);
                map.computeIfAbsent(resourceLocation, resourceLocation2x -> new FallbackResourceManager.EntryStack(resourceLocation2, Lists.newArrayList()))
                    .entries()
                    .add(new FallbackResourceManager.SinglePackResourceThunkSupplier(resourceLocation, resourceLocation2, packResources));
            }
        }
    }

    @Override
    public Map<ResourceLocation, List<Resource>> listResourceStacks(String path, Predicate<ResourceLocation> filter) {
        Map<ResourceLocation, FallbackResourceManager.EntryStack> map = Maps.newHashMap();

        for (FallbackResourceManager.PackEntry packEntry : this.fallbacks) {
            applyPackFiltersToExistingResources(packEntry, map);
            this.listPackResources(packEntry, path, filter, map);
        }

        TreeMap<ResourceLocation, List<Resource>> treeMap = Maps.newTreeMap();
        map.forEach((resourceLocation, entryStack) -> treeMap.put(resourceLocation, entryStack.createThunks()));
        return treeMap;
    }

    @Override
    public Stream<PackResources> listPacks() {
        return this.fallbacks.stream().map(packEntry -> packEntry.resources).filter(Objects::nonNull);
    }

    static ResourceLocation getMetadataLocation(ResourceLocation location) {
        return new ResourceLocation(location.getNamespace(), location.getPath() + ".mcmeta");
    }

    record EntryStack(ResourceLocation metadataLocation, List<FallbackResourceManager.SinglePackResourceThunkSupplier> entries) {
        List<Resource> createThunks() {
            return this.entries().stream().map(FallbackResourceManager.SinglePackResourceThunkSupplier::create).toList();
        }
    }

    static class LeakedResourceWarningInputStream extends FilterInputStream {
        private final String message;
        private boolean closed;

        public LeakedResourceWarningInputStream(InputStream inputStream, ResourceLocation resourceLocation, String packName) {
            super(inputStream);
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            new Exception().printStackTrace(new PrintStream(byteArrayOutputStream));
            this.message = "Leaked resource: '" + resourceLocation + "' loaded from pack: '" + packName + "'\n" + byteArrayOutputStream;
        }

        @Override
        public void close() throws IOException {
            super.close();
            this.closed = true;
        }

        @Override
        protected void finalize() throws Throwable {
            if (!this.closed) {
                FallbackResourceManager.LOGGER.warn(this.message);
            }

            super.finalize();
        }
    }

    record PackEntry(String name, @Nullable PackResources resources, @Nullable Predicate<ResourceLocation> filter) {
        public void filterAll(Collection<ResourceLocation> locations) {
            if (this.filter != null) {
                locations.removeIf(this.filter);
            }
        }

        public boolean isFiltered(ResourceLocation location) {
            return this.filter != null && this.filter.test(location);
        }
    }

    class SinglePackResourceThunkSupplier {
        private final ResourceLocation location;
        private final ResourceLocation metadataLocation;
        private final PackResources source;
        private boolean shouldGetMeta = true;

        SinglePackResourceThunkSupplier(ResourceLocation location, ResourceLocation metadataLocation, PackResources source) {
            this.source = source;
            this.location = location;
            this.metadataLocation = metadataLocation;
        }

        public void ignoreMeta() {
            this.shouldGetMeta = false;
        }

        public Resource create() {
            String string = this.source.getName();
            return this.shouldGetMeta ? new Resource(string, FallbackResourceManager.this.createResourceGetter(this.location, this.source), () -> {
                if (this.source.hasResource(FallbackResourceManager.this.type, this.metadataLocation)) {
                    try (InputStream inputStream = this.source.getResource(FallbackResourceManager.this.type, this.metadataLocation)) {
                        return ResourceMetadata.fromJsonStream(inputStream);
                    }
                } else {
                    return ResourceMetadata.EMPTY;
                }
            }) : new Resource(string, FallbackResourceManager.this.createResourceGetter(this.location, this.source));
        }
    }
}

