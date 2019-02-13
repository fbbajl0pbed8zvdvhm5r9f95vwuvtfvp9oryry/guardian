package net.minecraft.resource.manager;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.unmapped.C_74621486;

public interface ResourceReloadListener {
    CompletableFuture<Void> m_24588393(
        ResourceReloadListener.C_61012229 c_61012229,
        ResourceManager resourceManager,
        C_74621486 c_74621486,
        C_74621486 c_746214862,
        Executor executor,
        Executor executor2
    );

    interface C_61012229 {
        <T> CompletableFuture<T> m_66684198(T object);
    }
}

