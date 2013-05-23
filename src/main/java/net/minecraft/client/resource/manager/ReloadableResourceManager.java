package net.minecraft.client.resource.manager;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.pack.ResourcePack;

@Environment(EnvType.CLIENT)
public interface ReloadableResourceManager extends ResourceManager {
    void reload(ResourcePack... resourcePacks);

    void addListener(ResourceReloadListener resourceReloadListener);
}

