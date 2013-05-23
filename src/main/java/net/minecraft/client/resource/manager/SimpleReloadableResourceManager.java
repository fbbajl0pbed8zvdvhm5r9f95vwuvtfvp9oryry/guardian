package net.minecraft.client.resource.manager;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.io.FileNotFoundException;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.Resource;
import net.minecraft.client.resource.pack.ResourcePack;

@Environment(EnvType.CLIENT)
public class SimpleReloadableResourceManager implements ReloadableResourceManager {
    private final Map packs = Maps.newHashMap();
    private final List listeners = Lists.newArrayList();

    public void add(ResourcePack var1) {
        for (String var3 : var1.getNamespaces()) {
            FallbackResourceManager var4 = (FallbackResourceManager)this.packs.get(var3);
            if (var4 == null) {
                var4 = new FallbackResourceManager();
                this.packs.put(var3, var4);
            }

            var4.add(var1);
        }
    }

    @Override
    public Resource getResource(String var1) {
        return this.getResource(new Identifier(var1));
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

    private void clear() {
        this.packs.clear();
    }

    @Override
    public void reload(ResourcePack... var1) {
        this.clear();

        for (ResourcePack var5 : var1) {
            this.add(var5);
        }

        this.reloadListeners();
    }

    @Override
    public void addListener(ResourceReloadListener var1) {
        this.listeners.add(var1);
    }

    private void reloadListeners() {
        for (ResourceReloadListener var2 : this.listeners) {
            var2.reload(this);
        }
    }
}

