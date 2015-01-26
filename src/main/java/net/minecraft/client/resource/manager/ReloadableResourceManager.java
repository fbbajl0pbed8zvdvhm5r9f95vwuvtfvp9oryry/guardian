package net.minecraft.client.resource.manager;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.pack.ResourcePack;

@Environment(EnvType.CLIENT)
public interface ReloadableResourceManager extends ResourceManager {
    void reload(List<ResourcePack> list);

    void addListener(ResourceReloadListener resourceReloadListener);
}

