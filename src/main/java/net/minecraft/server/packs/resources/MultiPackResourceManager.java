package net.minecraft.server.packs.resources;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;

public class MultiPackResourceManager implements CloseableResourceManager {
    private final Map<String, FallbackResourceManager> namespacedManagers;
    private final List<PackResources> packs;

    public MultiPackResourceManager(PackType type, List<PackResources> packResources) {
        this.packs = List.copyOf(packResources);
        Map<String, FallbackResourceManager> map = new HashMap<>();

        for (PackResources packResources2 : packResources) {
            for (String string : packResources2.getNamespaces(type)) {
                map.computeIfAbsent(string, stringx -> new FallbackResourceManager(type, stringx)).add(packResources2);
            }
        }

        this.namespacedManagers = map;
    }

    @Override
    public Set<String> getNamespaces() {
        return this.namespacedManagers.keySet();
    }

    @Override
    public Resource getResource(ResourceLocation resourceLocation) throws IOException {
        ResourceManager resourceManager = this.namespacedManagers.get(resourceLocation.getNamespace());
        if (resourceManager != null) {
            return resourceManager.getResource(resourceLocation);
        } else {
            throw new FileNotFoundException(resourceLocation.toString());
        }
    }

    @Override
    public boolean hasResource(ResourceLocation path) {
        ResourceManager resourceManager = this.namespacedManagers.get(path.getNamespace());
        return resourceManager != null ? resourceManager.hasResource(path) : false;
    }

    @Override
    public List<Resource> getResources(ResourceLocation resourceLocation) throws IOException {
        ResourceManager resourceManager = this.namespacedManagers.get(resourceLocation.getNamespace());
        if (resourceManager != null) {
            return resourceManager.getResources(resourceLocation);
        } else {
            throw new FileNotFoundException(resourceLocation.toString());
        }
    }

    @Override
    public Collection<ResourceLocation> listResources(String path, Predicate<String> filter) {
        Set<ResourceLocation> set = Sets.newHashSet();

        for (FallbackResourceManager fallbackResourceManager : this.namespacedManagers.values()) {
            set.addAll(fallbackResourceManager.listResources(path, filter));
        }

        List<ResourceLocation> list = Lists.newArrayList(set);
        Collections.sort(list);
        return list;
    }

    @Override
    public Stream<PackResources> listPacks() {
        return this.packs.stream();
    }

    @Override
    public void close() {
        this.packs.forEach(PackResources::close);
    }
}

