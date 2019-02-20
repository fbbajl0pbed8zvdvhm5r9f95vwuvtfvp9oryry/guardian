package net.minecraft.resource.manager;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.pack.Pack;
import net.minecraft.unmapped.C_17695012;
import net.minecraft.unmapped.C_75765617;

public interface ReloadableResourceManager extends ResourceManager {
    CompletableFuture<C_75765617> reload(Executor executor, Executor executor2, List<Pack> list, CompletableFuture<C_75765617> completableFuture);

    @Environment(EnvType.CLIENT)
    C_17695012 m_24284863(Executor executor, Executor executor2, CompletableFuture<C_75765617> completableFuture);

    @Environment(EnvType.CLIENT)
    C_17695012 m_73356589(Executor executor, Executor executor2, CompletableFuture<C_75765617> completableFuture, List<Pack> list);

    void addListener(ResourceReloadListener resourceReloadListener);
}

