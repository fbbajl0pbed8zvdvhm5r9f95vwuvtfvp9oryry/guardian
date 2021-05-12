package net.minecraft.server.packs.resources;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.util.profiling.ProfilerFiller;

public abstract class SimplePreparableReloadListener<T> implements PreparableReloadListener {
    public final CompletableFuture<Void> reload(PreparableReloadListener.PreparationBarrier preparationBarrier, ResourceManager resourceManager, ProfilerFiller profilerFiller, ProfilerFiller profilerFiller2, Executor executor, Executor executor2) {
        CompletableFuture var10000 = CompletableFuture.supplyAsync(() -> {
            return this.prepare(resourceManager, profilerFiller);
        }, executor);
        Objects.requireNonNull(preparationBarrier);
        return var10000.thenCompose(preparationBarrier::wait).thenAcceptAsync((object) -> {
            this.apply(object, resourceManager, profilerFiller2);
        }, executor2);
    }

    protected abstract T prepare(ResourceManager var1, ProfilerFiller var2);

    protected abstract void apply(T var1, ResourceManager var2, ProfilerFiller var3);
}

