package net.minecraft.client.resource.manager;

import com.google.common.base.Function;
import com.google.common.base.Joiner;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Resource;
import net.minecraft.client.resource.metadata.ResourceMetadataSerializerRegistry;
import net.minecraft.client.resource.pack.ResourcePack;
import net.minecraft.resource.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class SimpleReloadableResourceManager implements ReloadableResourceManager {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Joiner JOINER = Joiner.on(", ");
    private final Map<String, FallbackResourceManager> packs = Maps.newHashMap();
    private final List<ResourceReloadListener> listeners = Lists.newArrayList();
    private final Set<String> namespaces = Sets.newLinkedHashSet();
    private final ResourceMetadataSerializerRegistry metadataSerializers;

    public SimpleReloadableResourceManager(ResourceMetadataSerializerRegistry resourceMetadataSerializerRegistry) {
        this.metadataSerializers = resourceMetadataSerializerRegistry;
    }

    public void add(ResourcePack resourcePack) {
        for (String string : resourcePack.getNamespaces()) {
            this.namespaces.add(string);
            FallbackResourceManager fallbackResourceManager = this.packs.get(string);
            if (fallbackResourceManager == null) {
                fallbackResourceManager = new FallbackResourceManager(this.metadataSerializers);
                this.packs.put(string, fallbackResourceManager);
            }

            fallbackResourceManager.add(resourcePack);
        }
    }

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

    private void clear() {
        this.packs.clear();
        this.namespaces.clear();
    }

    @Override
    public void reload(List<ResourcePack> list) {
        this.clear();
        LOGGER.info("Reloading ResourceManager: {}", new Object[]{JOINER.join(Iterables.transform(list, new Function<ResourcePack, String>() {
            public String apply(@Nullable ResourcePack resourcePack) {
                return resourcePack == null ? "<NULL>" : resourcePack.getName();
            }
        }))});

        for (ResourcePack resourcePack : list) {
            this.add(resourcePack);
        }

        this.reloadListeners();
    }

    @Override
    public void addListener(ResourceReloadListener resourceReloadListener) {
        this.listeners.add(resourceReloadListener);
        resourceReloadListener.reload(this);
    }

    private void reloadListeners() {
        for (ResourceReloadListener resourceReloadListener : this.listeners) {
            resourceReloadListener.reload(this);
        }
    }
}

