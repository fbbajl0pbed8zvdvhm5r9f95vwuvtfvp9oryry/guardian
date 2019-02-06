package net.minecraft.resource.manager;

import java.util.concurrent.CompletableFuture;
import net.minecraft.unmapped.C_5142493;

public interface ResourceReloadListener<T> {
    CompletableFuture<T> m_4229852(ResourceManager resourceManager, C_5142493 c_5142493);

    void m_1532676(ResourceManager resourceManager, T object, C_5142493 c_5142493);
}

