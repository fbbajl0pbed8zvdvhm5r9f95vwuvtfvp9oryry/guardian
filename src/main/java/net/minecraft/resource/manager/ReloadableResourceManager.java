package net.minecraft.resource.manager;

import java.util.List;
import net.minecraft.resource.pack.Pack;

public interface ReloadableResourceManager extends ResourceManager {
    void reload(List<Pack> list);

    void addListener(ResourceReloadListener resourceReloadListener);
}

