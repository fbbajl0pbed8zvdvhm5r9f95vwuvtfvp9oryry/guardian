package net.minecraft.server.packs.resources;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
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
    protected final List<PackEntry> fallbacks = Lists.newArrayList();
    final PackType type;
    private final String namespace;

    public FallbackResourceManager(PackType packType, String string) {
        this.type = packType;
        this.namespace = string;
    }

    public void push(PackResources packResources) {
        this.pushInternal(packResources.getName(), packResources, (Predicate)null);
    }

    public void push(PackResources packResources, Predicate<ResourceLocation> predicate) {
        this.pushInternal(packResources.getName(), packResources, predicate);
    }

    public void pushFilterOnly(String string, Predicate<ResourceLocation> predicate) {
        this.pushInternal(string, (PackResources)null, predicate);
    }

    private void pushInternal(String string, @Nullable PackResources packResources, @Nullable Predicate<ResourceLocation> predicate) {
        this.fallbacks.add(new PackEntry(string, packResources, predicate));
    }

    public Set<String> getNamespaces() {
        return ImmutableSet.of(this.namespace);
    }

    public Optional<Resource> getResource(ResourceLocation resourceLocation) {
        if (!this.isValidLocation(resourceLocation)) {
            return Optional.empty();
        } else {
            for(int i = this.fallbacks.size() - 1; i >= 0; --i) {
                PackEntry packEntry = (PackEntry)this.fallbacks.get(i);
                PackResources packResources = packEntry.resources;
                if (packResources != null && packResources.hasResource(this.type, resourceLocation)) {
                    return Optional.of(new Resource(packResources.getName(), this.createResourceGetter(resourceLocation, packResources), this.createStackMetadataFinder(resourceLocation, i)));
                }

                if (packEntry.isFiltered(resourceLocation)) {
                    LOGGER.warn((String)"Resource {} not found, but was filtered by pack {}", (Object)resourceLocation, (Object)packEntry.name);
                    return Optional.empty();
                }
            }

            return Optional.empty();
        }
    }

    Resource.IoSupplier<InputStream> createResourceGetter(ResourceLocation resourceLocation, PackResources packResources) {
        return LOGGER.isDebugEnabled() ? () -> {
            InputStream inputStream = packResources.getResource(this.type, resourceLocation);
            return new LeakedResourceWarningInputStream(inputStream, resourceLocation, packResources.getName());
        } : () -> {
            return packResources.getResource(this.type, resourceLocation);
        };
    }

    private boolean isValidLocation(ResourceLocation resourceLocation) {
        return !resourceLocation.getPath().contains("..");
    }

    public List<Resource> getResourceStack(ResourceLocation resourceLocation) {
        if (!this.isValidLocation(resourceLocation)) {
            return List.of();
        } else {
            List<SinglePackResourceThunkSupplier> list = Lists.newArrayList();
            ResourceLocation resourceLocation2 = getMetadataLocation(resourceLocation);
            String string = null;
            Iterator var5 = this.fallbacks.iterator();

            while(var5.hasNext()) {
                PackEntry packEntry = (PackEntry)var5.next();
                if (packEntry.isFiltered(resourceLocation)) {
                    if (!list.isEmpty()) {
                        string = packEntry.name;
                    }

                    list.clear();
                } else if (packEntry.isFiltered(resourceLocation2)) {
                    list.forEach(SinglePackResourceThunkSupplier::ignoreMeta);
                }

                PackResources packResources = packEntry.resources;
                if (packResources != null && packResources.hasResource(this.type, resourceLocation)) {
                    list.add(new SinglePackResourceThunkSupplier(resourceLocation, resourceLocation2, packResources));
                }
            }

            if (list.isEmpty() && string != null) {
                LOGGER.info((String)"Resource {} was filtered by pack {}", (Object)resourceLocation, (Object)string);
            }

            return list.stream().map(SinglePackResourceThunkSupplier::create).toList();
        }
    }

    public Map<ResourceLocation, Resource> listResources(String string, Predicate<ResourceLocation> predicate) {
        Object2IntMap<ResourceLocation> object2IntMap = new Object2IntOpenHashMap();
        int i = this.fallbacks.size();

        for(int j = 0; j < i; ++j) {
            PackEntry packEntry = (PackEntry)this.fallbacks.get(j);
            packEntry.filterAll(object2IntMap.keySet());
            if (packEntry.resources != null) {
                Iterator var7 = packEntry.resources.getResources(this.type, this.namespace, string, predicate).iterator();

                while(var7.hasNext()) {
                    ResourceLocation resourceLocation = (ResourceLocation)var7.next();
                    object2IntMap.put(resourceLocation, j);
                }
            }
        }

        Map<ResourceLocation, Resource> map = Maps.newTreeMap();
        ObjectIterator var12 = Object2IntMaps.fastIterable(object2IntMap).iterator();

        while(var12.hasNext()) {
            Object2IntMap.Entry<ResourceLocation> entry = (Object2IntMap.Entry)var12.next();
            int k = entry.getIntValue();
            ResourceLocation resourceLocation2 = (ResourceLocation)entry.getKey();
            PackResources packResources = ((PackEntry)this.fallbacks.get(k)).resources;
            map.put(resourceLocation2, new Resource(packResources.getName(), this.createResourceGetter(resourceLocation2, packResources), this.createStackMetadataFinder(resourceLocation2, k)));
        }

        return map;
    }

    private Resource.IoSupplier<ResourceMetadata> createStackMetadataFinder(ResourceLocation resourceLocation, int i) {
        return () -> {
            ResourceLocation resourceLocation2 = getMetadataLocation(resourceLocation);

            for(int j = this.fallbacks.size() - 1; j >= i; --j) {
                PackEntry packEntry = (PackEntry)this.fallbacks.get(j);
                PackResources packResources = packEntry.resources;
                if (packResources != null && packResources.hasResource(this.type, resourceLocation2)) {
                    InputStream inputStream = packResources.getResource(this.type, resourceLocation2);

                    ResourceMetadata var8;
                    try {
                        var8 = ResourceMetadata.fromJsonStream(inputStream);
                    } catch (Throwable var11) {
                        if (inputStream != null) {
                            try {
                                inputStream.close();
                            } catch (Throwable var10) {
                                var11.addSuppressed(var10);
                            }
                        }

                        throw var11;
                    }

                    if (inputStream != null) {
                        inputStream.close();
                    }

                    return var8;
                }

                if (packEntry.isFiltered(resourceLocation2)) {
                    break;
                }
            }

            return ResourceMetadata.EMPTY;
        };
    }

    private static void applyPackFiltersToExistingResources(PackEntry packEntry, Map<ResourceLocation, EntryStack> map) {
        Iterator<Map.Entry<ResourceLocation, EntryStack>> iterator = map.entrySet().iterator();

        while(iterator.hasNext()) {
            Map.Entry<ResourceLocation, EntryStack> entry = (Map.Entry)iterator.next();
            ResourceLocation resourceLocation = (ResourceLocation)entry.getKey();
            EntryStack entryStack = (EntryStack)entry.getValue();
            if (packEntry.isFiltered(resourceLocation)) {
                iterator.remove();
            } else if (packEntry.isFiltered(entryStack.metadataLocation())) {
                entryStack.entries.forEach(SinglePackResourceThunkSupplier::ignoreMeta);
            }
        }

    }

    private void listPackResources(PackEntry packEntry, String string, Predicate<ResourceLocation> predicate, Map<ResourceLocation, EntryStack> map) {
        PackResources packResources = packEntry.resources;
        if (packResources != null) {
            Iterator var6 = packResources.getResources(this.type, this.namespace, string, predicate).iterator();

            while(var6.hasNext()) {
                ResourceLocation resourceLocation = (ResourceLocation)var6.next();
                ResourceLocation resourceLocation2 = getMetadataLocation(resourceLocation);
                ((EntryStack)map.computeIfAbsent(resourceLocation, (resourceLocation2x) -> {
                    return new EntryStack(resourceLocation2, Lists.newArrayList());
                })).entries().add(new SinglePackResourceThunkSupplier(resourceLocation, resourceLocation2, packResources));
            }

        }
    }

    public Map<ResourceLocation, List<Resource>> listResourceStacks(String string, Predicate<ResourceLocation> predicate) {
        Map<ResourceLocation, EntryStack> map = Maps.newHashMap();
        Iterator var4 = this.fallbacks.iterator();

        while(var4.hasNext()) {
            PackEntry packEntry = (PackEntry)var4.next();
            applyPackFiltersToExistingResources(packEntry, map);
            this.listPackResources(packEntry, string, predicate, map);
        }

        TreeMap<ResourceLocation, List<Resource>> treeMap = Maps.newTreeMap();
        map.forEach((resourceLocation, entryStack) -> {
            treeMap.put(resourceLocation, entryStack.createThunks());
        });
        return treeMap;
    }

    public Stream<PackResources> listPacks() {
        return this.fallbacks.stream().map((packEntry) -> {
            return packEntry.resources;
        }).filter(Objects::nonNull);
    }

    static ResourceLocation getMetadataLocation(ResourceLocation resourceLocation) {
        return new ResourceLocation(resourceLocation.getNamespace(), resourceLocation.getPath() + ".mcmeta");
    }

    private static record PackEntry(String name, @Nullable PackResources resources, @Nullable Predicate<ResourceLocation> filter) {
        PackEntry(String string, @Nullable PackResources packResources, @Nullable Predicate<ResourceLocation> predicate) {
            this.name = string;
            this.resources = packResources;
            this.filter = predicate;
        }

        public void filterAll(Collection<ResourceLocation> collection) {
            if (this.filter != null) {
                collection.removeIf(this.filter);
            }

        }

        public boolean isFiltered(ResourceLocation resourceLocation) {
            return this.filter != null && this.filter.test(resourceLocation);
        }

        public String name() {
            return this.name;
        }

        @Nullable
        public PackResources resources() {
            return this.resources;
        }

        @Nullable
        public Predicate<ResourceLocation> filter() {
            return this.filter;
        }
    }

    class SinglePackResourceThunkSupplier {
        private final ResourceLocation location;
        private final ResourceLocation metadataLocation;
        private final PackResources source;
        private boolean shouldGetMeta = true;

        SinglePackResourceThunkSupplier(ResourceLocation resourceLocation, ResourceLocation resourceLocation2, PackResources packResources) {
            this.source = packResources;
            this.location = resourceLocation;
            this.metadataLocation = resourceLocation2;
        }

        public void ignoreMeta() {
            this.shouldGetMeta = false;
        }

        public Resource create() {
            String string = this.source.getName();
            return this.shouldGetMeta ? new Resource(string, FallbackResourceManager.this.createResourceGetter(this.location, this.source), () -> {
                if (this.source.hasResource(FallbackResourceManager.this.type, this.metadataLocation)) {
                    InputStream inputStream = this.source.getResource(FallbackResourceManager.this.type, this.metadataLocation);

                    ResourceMetadata var2;
                    try {
                        var2 = ResourceMetadata.fromJsonStream(inputStream);
                    } catch (Throwable var5) {
                        if (inputStream != null) {
                            try {
                                inputStream.close();
                            } catch (Throwable var4) {
                                var5.addSuppressed(var4);
                            }
                        }

                        throw var5;
                    }

                    if (inputStream != null) {
                        inputStream.close();
                    }

                    return var2;
                } else {
                    return ResourceMetadata.EMPTY;
                }
            }) : new Resource(string, FallbackResourceManager.this.createResourceGetter(this.location, this.source));
        }
    }

    static record EntryStack(ResourceLocation metadataLocation, List<SinglePackResourceThunkSupplier> entries) {
        EntryStack(ResourceLocation resourceLocation, List<SinglePackResourceThunkSupplier> list) {
            this.metadataLocation = resourceLocation;
            this.entries = list;
        }

        List<Resource> createThunks() {
            return this.entries().stream().map(SinglePackResourceThunkSupplier::create).toList();
        }

        public ResourceLocation metadataLocation() {
            return this.metadataLocation;
        }

        public List<SinglePackResourceThunkSupplier> entries() {
            return this.entries;
        }
    }

    private static class LeakedResourceWarningInputStream extends FilterInputStream {
        private final String message;
        private boolean closed;

        public LeakedResourceWarningInputStream(InputStream inputStream, ResourceLocation resourceLocation, String string) {
            super(inputStream);
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            (new Exception()).printStackTrace(new PrintStream(byteArrayOutputStream));
            this.message = "Leaked resource: '" + resourceLocation + "' loaded from pack: '" + string + "'\n" + byteArrayOutputStream;
        }

        public void close() throws IOException {
            super.close();
            this.closed = true;
        }

        protected void finalize() throws Throwable {
            if (!this.closed) {
                FallbackResourceManager.LOGGER.warn(this.message);
            }

            super.finalize();
        }
    }
}

