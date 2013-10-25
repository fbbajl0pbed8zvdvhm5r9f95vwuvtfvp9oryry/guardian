package net.minecraft.resource;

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
import net.minecraft.client.class_1661;
import net.minecraft.client.resource.FallbackResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.MetadataSerializer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ReloadableResourceManagerImpl implements ReloadableResourceManager {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Joiner JOINER = Joiner.on(", ");
    private final Map fallbackManagers = Maps.newHashMap();
    private final List listeners = Lists.newArrayList();
    private final Set namespaces = Sets.newLinkedHashSet();
    private final MetadataSerializer metaSerializer;

    public ReloadableResourceManagerImpl(MetadataSerializer var1) {
        this.metaSerializer = var1;
    }

    public void add(ResourcePack var1) {
        for (String var3 : var1.getNamespaces()) {
            this.namespaces.add(var3);
            FallbackResourceManager var4 = (FallbackResourceManager)this.fallbackManagers.get(var3);
            if (var4 == null) {
                var4 = new FallbackResourceManager(this.metaSerializer);
                this.fallbackManagers.put(var3, var4);
            }

            var4.addResourcePack(var1);
        }
    }

    @Override
    public Set getAllNamespaces() {
        return this.namespaces;
    }

    @Override
    public Resource getResource(Identifier var1) {
        ResourceManager var2 = (ResourceManager)this.fallbackManagers.get(var1.getNamespace());
        if (var2 != null) {
            return var2.getResource(var1);
        } else {
            throw new FileNotFoundException(var1.toString());
        }
    }

    @Override
    public List getAllResources(Identifier var1) {
        ResourceManager var2 = (ResourceManager)this.fallbackManagers.get(var1.getNamespace());
        if (var2 != null) {
            return var2.getAllResources(var1);
        } else {
            throw new FileNotFoundException(var1.toString());
        }
    }

    private void clear() {
        this.fallbackManagers.clear();
        this.namespaces.clear();
    }

    @Override
    public void reload(List var1) {
        this.clear();
        LOGGER.info("Reloading ResourceManager: " + JOINER.join(Iterables.transform(var1, new class_1661(this))));

        for (ResourcePack var3 : var1) {
            this.add(var3);
        }

        this.notifyListeners();
    }

    @Override
    public void registerListener(ResourceReloadListener var1) {
        this.listeners.add(var1);
        var1.reload(this);
    }

    private void notifyListeners() {
        for (ResourceReloadListener var2 : this.listeners) {
            var2.reload(this);
        }
    }
}

