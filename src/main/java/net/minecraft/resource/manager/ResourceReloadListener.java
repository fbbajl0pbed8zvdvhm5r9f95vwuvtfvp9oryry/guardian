package net.minecraft.resource.manager;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.unmapped.C_5142493;

public interface ResourceReloadListener {
    CompletableFuture<Void> m_2814469(
        ResourceReloadListener.C_4125937 c_4125937,
        ResourceManager resourceManager,
        C_5142493 c_5142493,
        C_5142493 c_51424932,
        Executor executor,
        Executor executor2
    );

    interface C_4125937 {
        <T> CompletableFuture<T> m_1060725(T object);
    }
}

