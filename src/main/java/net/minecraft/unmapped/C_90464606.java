package net.minecraft.unmapped;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;

@Environment(EnvType.CLIENT)
public abstract class C_90464606<T> implements ResourceReloadListener {
    @Override
    public final CompletableFuture<Void> m_24588393(
        ResourceReloadListener.C_61012229 c_61012229,
        ResourceManager resourceManager,
        C_74621486 c_74621486,
        C_74621486 c_746214862,
        Executor executor,
        Executor executor2
    ) {
        return CompletableFuture.<T>supplyAsync(() -> this.m_39320202(resourceManager, c_74621486), executor)
            .thenCompose(c_61012229::m_66684198)
            .thenAcceptAsync(object -> this.m_51777210((T)object, resourceManager, c_746214862), executor2);
    }

    protected abstract T m_39320202(ResourceManager resourceManager, C_74621486 c_74621486);

    protected abstract void m_51777210(T object, ResourceManager resourceManager, C_74621486 c_74621486);
}

