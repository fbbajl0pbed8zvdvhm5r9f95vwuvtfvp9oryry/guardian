package net.minecraft.client.resource.manager;

import com.google.common.base.Joiner;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.io.FileNotFoundException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.Resource;
import net.minecraft.client.resource.metadata.ResourceMetadataSerializerRegistry;
import net.minecraft.client.resource.pack.ResourcePack;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class SimpleReloadableResourceManager implements ReloadableResourceManager {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Joiner JOINER = Joiner.on(", ");
    private final Map packs = Maps.newHashMap();
    private final List listeners = Lists.newArrayList();
    private final Set namespaces = Sets.newLinkedHashSet();
    private final ResourceMetadataSerializerRegistry metadataSerializers;

    public SimpleReloadableResourceManager(ResourceMetadataSerializerRegistry var1) {
        this.metadataSerializers = var1;
    }

    public void add(ResourcePack var1) {
        for (String var3 : var1.getNamespaces()) {
            this.namespaces.add(var3);
            FallbackResourceManager var4 = (FallbackResourceManager)this.packs.get(var3);
            if (var4 == null) {
                var4 = new FallbackResourceManager(this.metadataSerializers);
                this.packs.put(var3, var4);
            }

            var4.add(var1);
        }
    }

    @Override
    public Set getNamespaces() {
        return this.namespaces;
    }

    @Override
    public Resource getResource(Identifier var1) {
        ResourceManager var2 = (ResourceManager)this.packs.get(var1.getNamespace());
        if (var2 != null) {
            return var2.getResource(var1);
        } else {
            throw new FileNotFoundException(var1.toString());
        }
    }

    @Override
    public List getResources(Identifier var1) {
        ResourceManager var2 = (ResourceManager)this.packs.get(var1.getNamespace());
        if (var2 != null) {
            return var2.getResources(var1);
        } else {
            throw new FileNotFoundException(var1.toString());
        }
    }

    private void clear() {
        this.packs.clear();
        this.namespaces.clear();
    }

    @Override
    public void reload(List var1) {
        this.clear();
        LOGGER.info("Reloading ResourceManager: " + JOINER.join(Iterables.transform(var1, new SimpleReloadableResourceManager__90469539(this))));

        for (ResourcePack var3 : var1) {
            this.add(var3);
        }

        this.reloadListeners();
    }

    @Override
    public void addListener(ResourceReloadListener var1) {
        this.listeners.add(var1);
        var1.reload(this);
    }

    private void reloadListeners() {
        for (ResourceReloadListener var2 : this.listeners) {
            var2.reload(this);
        }
    }
}

