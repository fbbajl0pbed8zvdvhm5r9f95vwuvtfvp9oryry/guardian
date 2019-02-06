package net.minecraft.resource.manager;

import java.util.concurrent.CompletableFuture;
import net.minecraft.unmapped.C_74621486;

public interface ResourceReloadListener<T> {
    CompletableFuture<T> m_24588393(ResourceManager resourceManager, C_74621486 c_74621486);

    void m_40864572(ResourceManager resourceManager, T object, C_74621486 c_74621486);
}

