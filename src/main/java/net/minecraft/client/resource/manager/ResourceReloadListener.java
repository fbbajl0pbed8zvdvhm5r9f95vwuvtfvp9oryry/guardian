package net.minecraft.client.resource.manager;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface ResourceReloadListener {
    void reload(ResourceManager resourceManager);
}

