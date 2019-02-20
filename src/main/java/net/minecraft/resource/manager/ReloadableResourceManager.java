package net.minecraft.resource.manager;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.pack.Pack;
import net.minecraft.unmapped.C_3804018;
import net.minecraft.unmapped.C_8987975;

public interface ReloadableResourceManager extends ResourceManager {
    CompletableFuture<C_8987975> reload(Executor executor, Executor executor2, List<Pack> list, CompletableFuture<C_8987975> completableFuture);

    @Environment(EnvType.CLIENT)
    C_3804018 m_1522584(Executor executor, Executor executor2, CompletableFuture<C_8987975> completableFuture);

    @Environment(EnvType.CLIENT)
    C_3804018 m_1631674(Executor executor, Executor executor2, CompletableFuture<C_8987975> completableFuture, List<Pack> list);

    void addListener(ResourceReloadListener resourceReloadListener);
}

