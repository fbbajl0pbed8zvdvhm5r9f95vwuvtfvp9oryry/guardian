package net.minecraft.unmapped;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;

public interface C_75610005 extends ResourceReloadListener {
    @Override
    default CompletableFuture<Void> m_24588393(
        ResourceReloadListener.C_61012229 c_61012229,
        ResourceManager resourceManager,
        C_74621486 c_74621486,
        C_74621486 c_746214862,
        Executor executor,
        Executor executor2
    ) {
        return c_61012229.m_66684198(C_75765617.INSTANCE).thenRunAsync(() -> this.m_94505059(resourceManager), executor2);
    }

    void m_94505059(ResourceManager resourceManager);
}

