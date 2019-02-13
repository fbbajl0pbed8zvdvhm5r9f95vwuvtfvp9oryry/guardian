package net.minecraft.unmapped;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;

public interface C_4439974 extends ResourceReloadListener {
    @Override
    default CompletableFuture<Void> m_4229852(
        ResourceReloadListener.C_4125937 c_4125937,
        ResourceManager resourceManager,
        C_5142493 c_5142493,
        C_5142493 c_51424932,
        Executor executor,
        Executor executor2
    ) {
        return c_4125937.m_1060725(C_8987975.f_8720562).thenRunAsync(() -> this.m_8394980(resourceManager), executor2);
    }

    void m_8394980(ResourceManager resourceManager);
}

