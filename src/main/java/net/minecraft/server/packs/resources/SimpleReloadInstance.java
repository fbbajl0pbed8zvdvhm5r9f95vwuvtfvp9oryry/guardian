package net.minecraft.server.packs.resources;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.util.Unit;
import net.minecraft.util.profiling.InactiveProfiler;

public class SimpleReloadInstance<S> implements ReloadInstance {
    protected final ResourceManager resourceManager;
    protected final CompletableFuture<Unit> allPreparations = new CompletableFuture<>();
    protected final CompletableFuture<List<S>> allDone;
    private final Set<PreparableReloadListener> preparingListeners;
    private final int listenerCount;
    private int startedReloads;
    private int finishedReloads;
    private final AtomicInteger startedTaskCounter = new AtomicInteger();
    private final AtomicInteger doneTaskCounter = new AtomicInteger();

    public static SimpleReloadInstance<Void> of(
        ResourceManager resourceManager,
        List<PreparableReloadListener> listeners,
        Executor backgroundExecutor,
        Executor gameExecutor,
        CompletableFuture<Unit> alsoWaitedFor
    ) {
        return new SimpleReloadInstance<>(
            backgroundExecutor,
            gameExecutor,
            resourceManager,
            listeners,
            (preparationBarrier, resourceManagerx, preparableReloadListener, executor2, executor3) -> preparableReloadListener.reload(
                preparationBarrier, resourceManagerx, InactiveProfiler.INSTANCE, InactiveProfiler.INSTANCE, backgroundExecutor, executor3
            ),
            alsoWaitedFor
        );
    }

    protected SimpleReloadInstance(
        Executor executor,
        final Executor executor2,
        ResourceManager resourceManager,
        List<PreparableReloadListener> list,
        SimpleReloadInstance.StateFactory<S> stateFactory,
        CompletableFuture<Unit> completableFuture
    ) {
        this.resourceManager = resourceManager;
        this.listenerCount = list.size();
        this.startedTaskCounter.incrementAndGet();
        completableFuture.thenRun(this.doneTaskCounter::incrementAndGet);
        List<CompletableFuture<S>> list2 = Lists.newArrayList();
        CompletableFuture<?> completableFuture2 = completableFuture;
        this.preparingListeners = Sets.newHashSet(list);

        for (final PreparableReloadListener preparableReloadListener : list) {
            final CompletableFuture<?> completableFuture3 = completableFuture2;
            CompletableFuture<S> completableFuture4 = stateFactory.create(
                new PreparableReloadListener.PreparationBarrier() {
                    @Override
                    public <T> CompletableFuture<T> wait(T backgroundResult) {
                        executor2.execute(() -> {
                            SimpleReloadInstance.this.preparingListeners.remove(preparableReloadListener);
                            if (SimpleReloadInstance.this.preparingListeners.isEmpty()) {
                                SimpleReloadInstance.this.allPreparations.complete(Unit.INSTANCE);
                            }
                        });
                        return SimpleReloadInstance.this.allPreparations
                            .thenCombine((CompletionStage<? extends T>)completableFuture3, (unit, object2) -> backgroundResult);
                    }
                },
                resourceManager,
                preparableReloadListener,
                runnable -> {
                    this.startedTaskCounter.incrementAndGet();
                    executor.execute(() -> {
                        runnable.run();
                        this.doneTaskCounter.incrementAndGet();
                    });
                },
                runnable -> {
                    this.startedReloads++;
                    executor2.execute(() -> {
                        runnable.run();
                        this.finishedReloads++;
                    });
                }
            );
            list2.add(completableFuture4);
            completableFuture2 = completableFuture4;
        }

        this.allDone = Util.sequence(list2);
    }

    @Override
    public CompletableFuture<Unit> done() {
        return this.allDone.thenApply(list -> Unit.INSTANCE);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float getActualProgress() {
        int i = this.listenerCount - this.preparingListeners.size();
        float f = this.doneTaskCounter.get() * 2 + this.finishedReloads * 2 + i * 1;
        float g = this.startedTaskCounter.get() * 2 + this.startedReloads * 2 + this.listenerCount * 1;
        return f / g;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isApplying() {
        return this.allPreparations.isDone();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isDone() {
        return this.allDone.isDone();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void checkExceptions() {
        if (this.allDone.isCompletedExceptionally()) {
            this.allDone.join();
        }
    }

    public interface StateFactory<S> {
        CompletableFuture<S> create(
            PreparableReloadListener.PreparationBarrier preparationBarrier,
            ResourceManager resourceManager,
            PreparableReloadListener preparableReloadListener,
            Executor executor,
            Executor executor2
        );
    }
}

