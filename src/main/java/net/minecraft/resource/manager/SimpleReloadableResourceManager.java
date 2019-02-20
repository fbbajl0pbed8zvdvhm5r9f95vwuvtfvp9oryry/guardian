package net.minecraft.resource.manager;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.pack.Pack;
import net.minecraft.resource.pack.PackType;
import net.minecraft.unmapped.C_3176637;
import net.minecraft.unmapped.C_3804018;
import net.minecraft.unmapped.C_4064883;
import net.minecraft.unmapped.C_8987975;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SimpleReloadableResourceManager implements ReloadableResourceManager {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Map<String, FallbackResourceManager> packs = Maps.newHashMap();
    private final List<ResourceReloadListener> f_4495338 = Lists.newArrayList();
    private final List<ResourceReloadListener> f_4237625 = Lists.newArrayList();
    private final Set<String> namespaces = Sets.newLinkedHashSet();
    private final PackType type;
    private final Thread thread;

    public SimpleReloadableResourceManager(PackType packType, Thread thread) {
        this.type = packType;
        this.thread = thread;
    }

    @Override
    public void add(Pack pack) {
        for (String string : pack.getNamespaces(this.type)) {
            this.namespaces.add(string);
            FallbackResourceManager fallbackResourceManager = this.packs.get(string);
            if (fallbackResourceManager == null) {
                fallbackResourceManager = new FallbackResourceManager(this.type);
                this.packs.put(string, fallbackResourceManager);
            }

            fallbackResourceManager.add(pack);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Set<String> getNamespaces() {
        return this.namespaces;
    }

    @Override
    public Resource getResource(Identifier identifier) throws IOException {
        ResourceManager resourceManager = this.packs.get(identifier.getNamespace());
        if (resourceManager != null) {
            return resourceManager.getResource(identifier);
        } else {
            throw new FileNotFoundException(identifier.toString());
        }
    }

    @Override
    public List<Resource> getResources(Identifier identifier) throws IOException {
        ResourceManager resourceManager = this.packs.get(identifier.getNamespace());
        if (resourceManager != null) {
            return resourceManager.getResources(identifier);
        } else {
            throw new FileNotFoundException(identifier.toString());
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean m_2428323(Identifier identifier) {
        ResourceManager resourceManager = this.packs.get(identifier.getNamespace());
        return resourceManager != null ? resourceManager.m_2428323(identifier) : false;
    }

    @Override
    public Collection<Identifier> listResources(String string, Predicate<String> predicate) {
        Set<Identifier> set = Sets.newHashSet();

        for (FallbackResourceManager fallbackResourceManager : this.packs.values()) {
            set.addAll(fallbackResourceManager.listResources(string, predicate));
        }

        List<Identifier> list = Lists.newArrayList(set);
        Collections.sort(list);
        return list;
    }

    private void clear() {
        this.packs.clear();
        this.namespaces.clear();
    }

    @Override
    public CompletableFuture<C_8987975> reload(Executor executor, Executor executor2, List<Pack> list, CompletableFuture<C_8987975> completableFuture) {
        C_3804018 c_3804018 = this.m_1631674(executor, executor2, completableFuture, list);
        return c_3804018.m_6559868();
    }

    @Override
    public void addListener(ResourceReloadListener resourceReloadListener) {
        this.f_4495338.add(resourceReloadListener);
        this.f_4237625.add(resourceReloadListener);
    }

    protected C_3804018 m_0108250(Executor executor, Executor executor2, List<ResourceReloadListener> list, CompletableFuture<C_8987975> completableFuture) {
        C_3804018 c_3804018;
        if (LOGGER.isDebugEnabled()) {
            c_3804018 = new C_3176637(this, new ArrayList<>(list), executor, executor2, completableFuture);
        } else {
            c_3804018 = C_4064883.m_2578623(this, new ArrayList<>(list), executor, executor2, completableFuture);
        }

        this.f_4237625.clear();
        return c_3804018;
    }

    @Override
    public C_3804018 m_1631674(Executor executor, Executor executor2, CompletableFuture<C_8987975> completableFuture, List<Pack> list) {
        this.clear();
        LOGGER.info("Reloading ResourceManager: {}", list.stream().map(Pack::getName).collect(Collectors.joining(", ")));

        for (Pack pack : list) {
            this.add(pack);
        }

        return this.m_0108250(executor, executor2, this.f_4495338, completableFuture);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public C_3804018 m_1522584(Executor executor, Executor executor2, CompletableFuture<C_8987975> completableFuture) {
        return this.m_0108250(executor, executor2, this.f_4237625, completableFuture);
    }
}

