package net.minecraft.unmapped;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;

@Environment(EnvType.CLIENT)
public abstract class C_0318732<T> implements ResourceReloadListener {
    @Override
    public final CompletableFuture<Void> m_2814469(
        ResourceReloadListener.C_4125937 c_4125937,
        ResourceManager resourceManager,
        C_5142493 c_5142493,
        C_5142493 c_51424932,
        Executor executor,
        Executor executor2
    ) {
        return CompletableFuture.<T>supplyAsync(() -> this.m_5568442(resourceManager, c_5142493), executor)
            .thenCompose(c_4125937::m_1060725)
            .thenAcceptAsync(object -> this.m_0692734((T)object, resourceManager, c_51424932), executor2);
    }

    protected abstract T m_5568442(ResourceManager resourceManager, C_5142493 c_5142493);

    protected abstract void m_0692734(T object, ResourceManager resourceManager, C_5142493 c_5142493);
}

