package net.minecraft.unmapped;

import java.util.concurrent.CompletableFuture;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;

public interface C_4439974 extends ResourceReloadListener<Void> {
    @Override
    default CompletableFuture<Void> m_4229852(ResourceManager resourceManager, C_5142493 c_5142493) {
        return CompletableFuture.completedFuture(null);
    }

    default void m_1532676(ResourceManager resourceManager, Void void_, C_5142493 c_5142493) {
        this.m_8394980(resourceManager);
    }

    void m_8394980(ResourceManager resourceManager);
}

