package net.minecraft.server.packs.resources;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.io.FileNotFoundException;
import java.io.IOException;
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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.Pack;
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
    private final PackType type;
    private final Thread mainThread;

    public SimpleReloadableResourceManager(PackType packType, Thread thread) {
        this.type = packType;
        this.mainThread = thread;
    }

    public void add(Pack pack) {
        for (String string : pack.getNamespaces(this.type)) {
            this.namespaces.add(string);
            FallbackResourceManager fallbackResourceManager = this.namespacedPacks.get(string);
            if (fallbackResourceManager == null) {
                fallbackResourceManager = new FallbackResourceManager(this.type, string);
                this.namespacedPacks.put(string, fallbackResourceManager);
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
    public Resource getResource(ResourceLocation resourceLocation) throws IOException {
        ResourceManager resourceManager = this.namespacedPacks.get(resourceLocation.getNamespace());
        if (resourceManager != null) {
            return resourceManager.getResource(resourceLocation);
        } else {
            throw new FileNotFoundException(resourceLocation.toString());
        }
    }

    @Override
    public List<Resource> getResources(ResourceLocation resourceLocation) throws IOException {
        ResourceManager resourceManager = this.namespacedPacks.get(resourceLocation.getNamespace());
        if (resourceManager != null) {
            return resourceManager.getResources(resourceLocation);
        } else {
            throw new FileNotFoundException(resourceLocation.toString());
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasResource(ResourceLocation resourceLocation) {
        ResourceManager resourceManager = this.namespacedPacks.get(resourceLocation.getNamespace());
        return resourceManager != null ? resourceManager.hasResource(resourceLocation) : false;
    }

    @Override
    public Collection<ResourceLocation> listResources(String string, Predicate<String> predicate) {
        Set<ResourceLocation> set = Sets.newHashSet();

        for (FallbackResourceManager fallbackResourceManager : this.namespacedPacks.values()) {
            set.addAll(fallbackResourceManager.listResources(string, predicate));
        }

        List<ResourceLocation> list = Lists.newArrayList(set);
        Collections.sort(list);
        return list;
    }

    private void clear() {
        this.namespacedPacks.clear();
        this.namespaces.clear();
    }

    @Override
    public CompletableFuture<Unit> reload(Executor executor, Executor executor2, List<Pack> list, CompletableFuture<Unit> completableFuture) {
        ReloadInstance reloadInstance = this.createFullReload(executor, executor2, completableFuture, list);
        return reloadInstance.done();
    }

    @Override
    public void registerReloadListener(PreparableReloadListener preparableReloadListener) {
        this.listeners.add(preparableReloadListener);
        this.recentlyRegistered.add(preparableReloadListener);
    }

    protected ReloadInstance createReload(Executor executor, Executor executor2, List<PreparableReloadListener> list, CompletableFuture<Unit> completableFuture) {
        ReloadInstance reloadInstance;
        if (LOGGER.isDebugEnabled()) {
            reloadInstance = new ProfiledReloadInstance(this, Lists.newArrayList(list), executor, executor2, completableFuture);
        } else {
            reloadInstance = SimpleReloadInstance.of(this, Lists.newArrayList(list), executor, executor2, completableFuture);
        }

        this.recentlyRegistered.clear();
        return reloadInstance;
    }

    @Override
    public ReloadInstance createFullReload(Executor executor, Executor executor2, CompletableFuture<Unit> completableFuture, List<Pack> list) {
        this.clear();
        LOGGER.info("Reloading ResourceManager: {}", list.stream().map(Pack::getName).collect(Collectors.joining(", ")));

        for (Pack pack : list) {
            try {
                this.add(pack);
            } catch (Exception exception) {
                LOGGER.error("Failed to add resource pack {}", pack.getName(), exception);
                return new SimpleReloadableResourceManager.FailingReloadInstance(
                    new SimpleReloadableResourceManager.ResourcePackLoadingFailure(pack, exception)
                );
            }
        }

        return this.createReload(executor, executor2, this.listeners, completableFuture);
    }

    static class FailingReloadInstance implements ReloadInstance {
        private final SimpleReloadableResourceManager.ResourcePackLoadingFailure exception;
        private final CompletableFuture<Unit> failedFuture;

        public FailingReloadInstance(SimpleReloadableResourceManager.ResourcePackLoadingFailure resourcePackLoadingFailure) {
            this.exception = resourcePackLoadingFailure;
            this.failedFuture = new CompletableFuture<>();
            this.failedFuture.completeExceptionally(resourcePackLoadingFailure);
        }

        @Override
        public CompletableFuture<Unit> done() {
            return this.failedFuture;
        }

        @Environment(EnvType.CLIENT)
        @Override
        public float getActualProgress() {
            return 0.0F;
        }

        @Environment(EnvType.CLIENT)
        @Override
        public boolean isApplying() {
            return false;
        }

        @Environment(EnvType.CLIENT)
        @Override
        public boolean isDone() {
            return true;
        }

        @Environment(EnvType.CLIENT)
        @Override
        public void checkExceptions() {
            throw this.exception;
        }
    }

    public static class ResourcePackLoadingFailure extends RuntimeException {
        private final Pack pack;

        public ResourcePackLoadingFailure(Pack pack, Throwable throwable) {
            super(pack.getName(), throwable);
            this.pack = pack;
        }

        @Environment(EnvType.CLIENT)
        public Pack getPack() {
            return this.pack;
        }
    }
}

