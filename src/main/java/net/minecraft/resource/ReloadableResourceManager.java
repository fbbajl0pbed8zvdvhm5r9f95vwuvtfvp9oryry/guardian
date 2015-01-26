package net.minecraft.resource;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface ReloadableResourceManager extends ResourceManager {
    void reload(List<ResourcePack> resourcePacks);

    void registerListener(ResourceReloadListener listener);
}

