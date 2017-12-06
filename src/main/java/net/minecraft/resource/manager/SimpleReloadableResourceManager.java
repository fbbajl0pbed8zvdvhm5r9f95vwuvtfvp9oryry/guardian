package net.minecraft.resource.manager;

import com.google.common.base.Function;
import com.google.common.base.Joiner;
import com.google.common.base.Stopwatch;
import com.google.common.collect.Iterables;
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
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.pack.Pack;
import net.minecraft.resource.pack.PackType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SimpleReloadableResourceManager implements ReloadableResourceManager {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Joiner JOINER = Joiner.on(", ");
    private final Map<String, FallbackResourceManager> packs = Maps.newHashMap();
    private final List<ResourceReloadListener> listeners = Lists.newArrayList();
    private final Set<String> namespaces = Sets.newLinkedHashSet();
    private final PackType type;

    public SimpleReloadableResourceManager(PackType packType) {
        this.type = packType;
    }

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
    public Collection<Identifier> listResources(String string, Predicate<String> predicate) {
        Set<Identifier> set = Sets.newHashSet();

        for (FallbackResourceManager fallbackResourceManager : this.packs.values()) {
            set.addAll(fallbackResourceManager.listResources(string, predicate));
        }

        List<Identifier> list = Lists.newArrayList(set);
        Collections.sort(list);
        return list;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List<Resource> getResources(Identifier identifier) throws IOException {
        ResourceManager resourceManager = this.packs.get(identifier.getNamespace());
        if (resourceManager != null) {
            return resourceManager.getResources(identifier);
        } else {
            throw new FileNotFoundException(identifier.toString());
        }
    }

    private void clear() {
        this.packs.clear();
        this.namespaces.clear();
    }

    @Override
    public void reload(List<Pack> list) {
        this.clear();
        LOGGER.info("Reloading ResourceManager: {}", JOINER.join(Iterables.transform(list, new Function<Pack, String>() {
            public String apply(@Nullable Pack pack) {
                return pack == null ? "<NULL>" : pack.getName();
            }
        })));

        for (Pack pack : list) {
            this.add(pack);
        }

        if (LOGGER.isDebugEnabled()) {
            this.reloadListenersWithProfiling();
        } else {
            this.reloadListeners();
        }
    }

    @Override
    public void addListener(ResourceReloadListener resourceReloadListener) {
        this.listeners.add(resourceReloadListener);
        if (LOGGER.isDebugEnabled()) {
            LOGGER.info(this.reloadListenerWithProfiling(resourceReloadListener));
        } else {
            resourceReloadListener.reload(this);
        }
    }

    private void reloadListeners() {
        for (ResourceReloadListener resourceReloadListener : this.listeners) {
            resourceReloadListener.reload(this);
        }
    }

    private void reloadListenersWithProfiling() {
        LOGGER.info("Reloading all resources! {} listeners to update.", this.listeners.size());
        List<String> list = Lists.newArrayList();
        Stopwatch stopwatch = Stopwatch.createStarted();

        for (ResourceReloadListener resourceReloadListener : this.listeners) {
            list.add(this.reloadListenerWithProfiling(resourceReloadListener));
        }

        stopwatch.stop();
        LOGGER.info("----");
        LOGGER.info("Complete resource reload took " + stopwatch.elapsed(TimeUnit.MILLISECONDS) + " ms");

        for (String string : list) {
            LOGGER.info(string);
        }

        LOGGER.info("----");
    }

    private String reloadListenerWithProfiling(ResourceReloadListener resourceReloadListener) {
        Stopwatch stopwatch = Stopwatch.createStarted();
        resourceReloadListener.reload(this);
        stopwatch.stop();
        return "Resource reload for " + resourceReloadListener.getClass().getSimpleName() + " took " + stopwatch.elapsed(TimeUnit.MILLISECONDS) + " ms";
    }
}

