package net.minecraft.unmapped;

import java.util.concurrent.CompletableFuture;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;

public interface C_75610005 extends ResourceReloadListener<Void> {
    @Override
    default CompletableFuture<Void> m_24588393(ResourceManager resourceManager, C_74621486 c_74621486) {
        return CompletableFuture.completedFuture(null);
    }

    default void m_94649675(ResourceManager resourceManager, Void void_, C_74621486 c_74621486) {
        this.m_94505059(resourceManager);
    }

    void m_94505059(ResourceManager resourceManager);
}

