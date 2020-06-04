package net.minecraft.server.packs.resources;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.util.Unit;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SimpleReloadableResourceManager implements ReloadableResourceManager {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Map<String, FallbackResourceManager> namespacedPacks = Maps.newHashMap();
    private final List<PreparableReloadListener> listeners = Lists.newArrayList();
    private final List<PreparableReloadListener> recentlyRegistered = Lists.newArrayList();
    private final Set<String> namespaces = Sets.newLinkedHashSet();
    private final List<PackResources> packs = Lists.newArrayList();
    private final PackType type;

    public SimpleReloadableResourceManager(PackType packType) {
        this.type = packType;
    }

    public void add(PackResources packResources) {
        this.packs.add(packResources);

        FallbackResourceManager fallbackResourceManager;
        for(Iterator var2 = packResources.getNamespaces(this.type).iterator(); var2.hasNext(); fallbackResourceManager.add(packResources)) {
            String string = (String)var2.next();
            this.namespaces.add(string);
            fallbackResourceManager = (FallbackResourceManager)this.namespacedPacks.get(string);
            if (fallbackResourceManager == null) {
                fallbackResourceManager = new FallbackResourceManager(this.type, string);
                this.namespacedPacks.put(string, fallbackResourceManager);
            }
        }

    }

    @Environment(EnvType.CLIENT)
    public Set<String> getNamespaces() {
        return this.namespaces;
    }

    public Resource getResource(ResourceLocation resourceLocation) throws IOException {
        ResourceManager resourceManager = (ResourceManager)this.namespacedPacks.get(resourceLocation.getNamespace());
        if (resourceManager != null) {
            return resourceManager.getResource(resourceLocation);
        } else {
            throw new FileNotFoundException(resourceLocation.toString());
        }
    }

    public List<Resource> getResources(ResourceLocation resourceLocation) throws IOException {
        ResourceManager resourceManager = (ResourceManager)this.namespacedPacks.get(resourceLocation.getNamespace());
        if (resourceManager != null) {
            return resourceManager.getResources(resourceLocation);
        } else {
            throw new FileNotFoundException(resourceLocation.toString());
        }
    }

    @Environment(EnvType.CLIENT)
    public boolean hasResource(ResourceLocation resourceLocation) {
        ResourceManager resourceManager = (ResourceManager)this.namespacedPacks.get(resourceLocation.getNamespace());
        return resourceManager != null ? resourceManager.hasResource(resourceLocation) : false;
    }

    public Collection<ResourceLocation> listResources(ResourceLocation resourceLocation, Predicate<String> predicate) {
        ResourceManager resourceManager = (ResourceManager)this.namespacedPacks.get(resourceLocation.getNamespace());
        return (Collection)(resourceManager != null ? resourceManager.listResources(resourceLocation.getPath(), predicate) : ImmutableSet.of());
    }

    public Collection<ResourceLocation> listResources(String string, Predicate<String> predicate) {
        Set<ResourceLocation> set = Sets.newHashSet();
        Iterator var4 = this.namespacedPacks.values().iterator();

        while(var4.hasNext()) {
            FallbackResourceManager fallbackResourceManager = (FallbackResourceManager)var4.next();
            set.addAll(fallbackResourceManager.listResources(string, predicate));
        }

        List<ResourceLocation> list = Lists.newArrayList((Iterable)set);
        Collections.sort(list);
        return list;
    }

    private void clear() {
        this.namespacedPacks.clear();
        this.namespaces.clear();
        this.packs.forEach(PackResources::close);
        this.packs.clear();
    }

    public void close() {
        this.clear();
    }

    public void registerReloadListener(PreparableReloadListener preparableReloadListener) {
        this.listeners.add(preparableReloadListener);
        this.recentlyRegistered.add(preparableReloadListener);
    }

    protected ReloadInstance createReload(Executor executor, Executor executor2, List<PreparableReloadListener> list, CompletableFuture<Unit> completableFuture) {
        Object reloadInstance2;
        if (LOGGER.isDebugEnabled()) {
            reloadInstance2 = new ProfiledReloadInstance(this, Lists.newArrayList((Iterable)list), executor, executor2, completableFuture);
        } else {
            reloadInstance2 = SimpleReloadInstance.of(this, Lists.newArrayList((Iterable)list), executor, executor2, completableFuture);
        }

        this.recentlyRegistered.clear();
        return (ReloadInstance)reloadInstance2;
    }

    public ReloadInstance createFullReload(Executor executor, Executor executor2, CompletableFuture<Unit> completableFuture, List<PackResources> list) {
        this.clear();
        LOGGER.info("Reloading ResourceManager: {}", () -> {
            return (String)list.stream().map(PackResources::getName).collect(Collectors.joining(", "));
        });
        Iterator var5 = list.iterator();

        while(var5.hasNext()) {
            PackResources packResources = (PackResources)var5.next();

            try {
                this.add(packResources);
            } catch (Exception var8) {
                LOGGER.error((String)"Failed to add resource pack {}", (Object)packResources.getName(), (Object)var8);
                return new FailingReloadInstance(new ResourcePackLoadingFailure(packResources, var8));
            }
        }

        return this.createReload(executor, executor2, this.listeners, completableFuture);
    }

    @Environment(EnvType.CLIENT)
    public Stream<PackResources> listPacks() {
        return this.packs.stream();
    }

    static class FailingReloadInstance implements ReloadInstance {
        private final ResourcePackLoadingFailure exception;
        private final CompletableFuture<Unit> failedFuture;

        public FailingReloadInstance(ResourcePackLoadingFailure resourcePackLoadingFailure) {
            this.exception = resourcePackLoadingFailure;
            this.failedFuture = new CompletableFuture();
            this.failedFuture.completeExceptionally(resourcePackLoadingFailure);
        }

        public CompletableFuture<Unit> done() {
            return this.failedFuture;
        }

        @Environment(EnvType.CLIENT)
        public float getActualProgress() {
            return 0.0F;
        }

        @Environment(EnvType.CLIENT)
        public boolean isApplying() {
            return false;
        }

        @Environment(EnvType.CLIENT)
        public boolean isDone() {
            return true;
        }

        @Environment(EnvType.CLIENT)
        public void checkExceptions() {
            throw this.exception;
        }
    }

    public static class ResourcePackLoadingFailure extends RuntimeException {
        private final PackResources pack;

        public ResourcePackLoadingFailure(PackResources packResources, Throwable throwable) {
            super(packResources.getName(), throwable);
            this.pack = packResources;
        }

        @Environment(EnvType.CLIENT)
        public PackResources getPack() {
            return this.pack;
        }
    }
}

