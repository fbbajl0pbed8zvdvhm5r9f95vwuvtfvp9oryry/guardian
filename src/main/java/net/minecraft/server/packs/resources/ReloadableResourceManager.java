package net.minecraft.server.packs.resources;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.server.packs.PackResources;
import net.minecraft.util.Unit;

public interface ReloadableResourceManager extends ResourceManager, AutoCloseable {
    default CompletableFuture<Unit> reload(
        Executor backgroundExecutor, Executor gameExecutor, List<PackResources> resourcePacks, CompletableFuture<Unit> waitingFor
    ) {
        return this.createReload(backgroundExecutor, gameExecutor, waitingFor, resourcePacks).done();
    }

    ReloadInstance createReload(Executor executor, Executor executor2, CompletableFuture<Unit> completableFuture, List<PackResources> list);

    void registerReloadListener(PreparableReloadListener listener);

    @Override
    void close();
}

