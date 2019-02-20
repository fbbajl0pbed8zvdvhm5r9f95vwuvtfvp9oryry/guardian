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
import net.minecraft.unmapped.C_17695012;
import net.minecraft.unmapped.C_40459927;
import net.minecraft.unmapped.C_75765617;
import net.minecraft.unmapped.C_77204483;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SimpleReloadableResourceManager implements ReloadableResourceManager {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Map<String, FallbackResourceManager> packs = Maps.newHashMap();
    private final List<ResourceReloadListener> f_36205670 = Lists.newArrayList();
    private final List<ResourceReloadListener> f_38329839 = Lists.newArrayList();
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
    public boolean m_12351820(Identifier identifier) {
        ResourceManager resourceManager = this.packs.get(identifier.getNamespace());
        return resourceManager != null ? resourceManager.m_12351820(identifier) : false;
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
    public CompletableFuture<C_75765617> reload(Executor executor, Executor executor2, List<Pack> list, CompletableFuture<C_75765617> completableFuture) {
        C_17695012 c_17695012 = this.m_73356589(executor, executor2, completableFuture, list);
        return c_17695012.m_58614058();
    }

    @Override
    public void addListener(ResourceReloadListener resourceReloadListener) {
        this.f_36205670.add(resourceReloadListener);
        this.f_38329839.add(resourceReloadListener);
    }

    protected C_17695012 m_19156312(Executor executor, Executor executor2, List<ResourceReloadListener> list, CompletableFuture<C_75765617> completableFuture) {
        C_17695012 c_17695012;
        if (LOGGER.isDebugEnabled()) {
            c_17695012 = new C_40459927(this, new ArrayList<>(list), executor, executor2, completableFuture);
        } else {
            c_17695012 = C_77204483.m_37427665(this, new ArrayList<>(list), executor, executor2, completableFuture);
        }

        this.f_38329839.clear();
        return c_17695012;
    }

    @Override
    public C_17695012 m_73356589(Executor executor, Executor executor2, CompletableFuture<C_75765617> completableFuture, List<Pack> list) {
        this.clear();
        LOGGER.info("Reloading ResourceManager: {}", list.stream().map(Pack::getName).collect(Collectors.joining(", ")));

        for (Pack pack : list) {
            this.add(pack);
        }

        return this.m_19156312(executor, executor2, this.f_36205670, completableFuture);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public C_17695012 m_24284863(Executor executor, Executor executor2, CompletableFuture<C_75765617> completableFuture) {
        return this.m_19156312(executor, executor2, this.f_38329839, completableFuture);
    }
}

