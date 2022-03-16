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
import java.io.FileNotFoundException;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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

    public Resource getResource(ResourceLocation resourceLocation) throws IOException {
        this.validateLocation(resourceLocation);
        PackResources packResources = null;
        ResourceLocation resourceLocation2 = getMetadataLocation(resourceLocation);
        boolean bl = false;
        Iterator var5 = Lists.reverse(this.fallbacks).iterator();

        PackEntry packEntry;
        do {
            if (!var5.hasNext()) {
                throw new FileNotFoundException(resourceLocation.toString());
            }

            packEntry = (PackEntry)var5.next();
            PackResources packResources2 = packEntry.resources;
            if (packResources2 != null) {
                if (!bl) {
                    if (packResources2.hasResource(this.type, resourceLocation2)) {
                        packResources = packResources2;
                        bl = true;
                    } else {
                        bl = packEntry.isFiltered(resourceLocation2);
                    }
                }

                if (packResources2.hasResource(this.type, resourceLocation)) {
                    InputStream inputStream = null;
                    if (packResources != null) {
                        inputStream = this.getWrappedResource(resourceLocation2, packResources);
                    }

                    return new SimpleResource(packResources2.getName(), resourceLocation, this.getWrappedResource(resourceLocation, packResources2), inputStream);
                }
            }
        } while(!packEntry.isFiltered(resourceLocation));

        throw new FileNotFoundException("" + resourceLocation + " (filtered by: " + packEntry.name + ")");
    }

    public boolean hasResource(ResourceLocation resourceLocation) {
        if (!this.isValidLocation(resourceLocation)) {
            return false;
        } else {
            Iterator var2 = Lists.reverse(this.fallbacks).iterator();

            PackEntry packEntry;
            do {
                if (!var2.hasNext()) {
                    return false;
                }

                packEntry = (PackEntry)var2.next();
                if (packEntry.hasResource(this.type, resourceLocation)) {
                    return true;
                }
            } while(!packEntry.isFiltered(resourceLocation));

            return false;
        }
    }

    protected InputStream getWrappedResource(ResourceLocation resourceLocation, PackResources packResources) throws IOException {
        InputStream inputStream = packResources.getResource(this.type, resourceLocation);
        return (InputStream)(LOGGER.isDebugEnabled() ? new LeakedResourceWarningInputStream(inputStream, resourceLocation, packResources.getName()) : inputStream);
    }

    private void validateLocation(ResourceLocation resourceLocation) throws IOException {
        if (!this.isValidLocation(resourceLocation)) {
            throw new IOException("Invalid relative path to resource: " + resourceLocation);
        }
    }

    private boolean isValidLocation(ResourceLocation resourceLocation) {
        return !resourceLocation.getPath().contains("..");
    }

    public List<ResourceThunk> getResourceStack(ResourceLocation resourceLocation) throws IOException {
        this.validateLocation(resourceLocation);
        List<SinglePackResourceThunkSupplier> list = Lists.newArrayList();
        ResourceLocation resourceLocation2 = getMetadataLocation(resourceLocation);
        String string = null;
        Iterator var5 = this.fallbacks.iterator();

        while(var5.hasNext()) {
            PackEntry packEntry = (PackEntry)var5.next();
            if (packEntry.isFiltered(resourceLocation)) {
                list.clear();
                string = packEntry.name;
            } else if (packEntry.isFiltered(resourceLocation2)) {
                list.forEach(SinglePackResourceThunkSupplier::ignoreMeta);
            }

            PackResources packResources = packEntry.resources;
            if (packResources != null && packResources.hasResource(this.type, resourceLocation)) {
                list.add(new SinglePackResourceThunkSupplier(resourceLocation, resourceLocation2, packResources));
            }
        }

        if (list.isEmpty()) {
            if (string != null) {
                throw new FileNotFoundException("" + resourceLocation + " (filtered by: " + string + ")");
            } else {
                throw new FileNotFoundException(resourceLocation.toString());
            }
        } else {
            return list.stream().map(SinglePackResourceThunkSupplier::create).toList();
        }
    }

    public Map<ResourceLocation, ResourceThunk> listResources(String string, Predicate<ResourceLocation> predicate) {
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

        Map<ResourceLocation, ResourceThunk> map = Maps.newTreeMap();
        ObjectIterator var13 = Object2IntMaps.fastIterable(object2IntMap).iterator();

        while(var13.hasNext()) {
            Object2IntMap.Entry<ResourceLocation> entry = (Object2IntMap.Entry)var13.next();
            int k = entry.getIntValue();
            ResourceLocation resourceLocation2 = (ResourceLocation)entry.getKey();
            PackResources packResources = ((PackEntry)this.fallbacks.get(k)).resources;
            String string2 = packResources.getName();
            map.put(resourceLocation2, new ResourceThunk(string2, () -> {
                ResourceLocation resourceLocation2x = getMetadataLocation(resourceLocation2);
                InputStream inputStream = null;

                for(int j = this.fallbacks.size() - 1; j >= k; --j) {
                    PackEntry packEntry = (PackEntry)this.fallbacks.get(j);
                    PackResources packResources2 = packEntry.resources;
                    if (packResources2 != null && packResources2.hasResource(this.type, resourceLocation2x)) {
                        inputStream = this.getWrappedResource(resourceLocation2x, packResources2);
                        break;
                    }

                    if (packEntry.isFiltered(resourceLocation2x)) {
                        break;
                    }
                }

                return new SimpleResource(string2, resourceLocation2, this.getWrappedResource(resourceLocation2, packResources), inputStream);
            }));
        }

        return map;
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

    public Map<ResourceLocation, List<ResourceThunk>> listResourceStacks(String string, Predicate<ResourceLocation> predicate) {
        Map<ResourceLocation, EntryStack> map = Maps.newHashMap();
        Iterator var4 = this.fallbacks.iterator();

        while(var4.hasNext()) {
            PackEntry packEntry = (PackEntry)var4.next();
            applyPackFiltersToExistingResources(packEntry, map);
            this.listPackResources(packEntry, string, predicate, map);
        }

        TreeMap<ResourceLocation, List<ResourceThunk>> treeMap = Maps.newTreeMap();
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

        boolean hasResource(PackType packType, ResourceLocation resourceLocation) {
            return this.resources != null && this.resources.hasResource(packType, resourceLocation);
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

        public ResourceThunk create() {
            String string = this.source.getName();
            return this.shouldGetMeta ? new ResourceThunk(string, () -> {
                InputStream inputStream = this.source.hasResource(FallbackResourceManager.this.type, this.metadataLocation) ? FallbackResourceManager.this.getWrappedResource(this.metadataLocation, this.source) : null;
                return new SimpleResource(string, this.location, FallbackResourceManager.this.getWrappedResource(this.location, this.source), inputStream);
            }) : new ResourceThunk(string, () -> {
                return new SimpleResource(string, this.location, FallbackResourceManager.this.getWrappedResource(this.location, this.source), (InputStream)null);
            });
        }
    }

    static record EntryStack(ResourceLocation metadataLocation, List<SinglePackResourceThunkSupplier> entries) {
        EntryStack(ResourceLocation resourceLocation, List<SinglePackResourceThunkSupplier> list) {
            this.metadataLocation = resourceLocation;
            this.entries = list;
        }

        List<ResourceThunk> createThunks() {
            return this.entries().stream().map(SinglePackResourceThunkSupplier::create).toList();
        }

        public ResourceLocation metadataLocation() {
            return this.metadataLocation;
        }

        public List<SinglePackResourceThunkSupplier> entries() {
            return this.entries;
        }
    }
}

