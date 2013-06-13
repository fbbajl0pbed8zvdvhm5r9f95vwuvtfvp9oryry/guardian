package net.minecraft.client.resource.manager;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface ReloadableResourceManager extends ResourceManager {
    void reload(List list);

    void addListener(ResourceReloadListener resourceReloadListener);
}

