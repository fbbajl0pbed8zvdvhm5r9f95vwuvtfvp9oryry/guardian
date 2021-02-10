package net.minecraft.server.packs.resources;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.util.Unit;
import net.minecraft.util.profiling.InactiveProfiler;

public class SimpleReloadInstance<S> implements ReloadInstance {
    protected final ResourceManager resourceManager;
    protected final CompletableFuture<Unit> allPreparations = new CompletableFuture();
    protected final CompletableFuture<List<S>> allDone;
    private final Set<PreparableReloadListener> preparingListeners;
    private final int listenerCount;
    private int startedReloads;
    private int finishedReloads;
    private final AtomicInteger startedTaskCounter = new AtomicInteger();
    private final AtomicInteger doneTaskCounter = new AtomicInteger();

    public static SimpleReloadInstance<Void> of(ResourceManager resourceManager, List<PreparableReloadListener> list, Executor executor, Executor executor2, CompletableFuture<Unit> completableFuture) {
        return new SimpleReloadInstance(executor, executor2, resourceManager, list, (preparationBarrier, resourceManagerx, preparableReloadListener, executor2x, executor3) -> {
            return preparableReloadListener.reload(preparationBarrier, resourceManagerx, InactiveProfiler.INSTANCE, InactiveProfiler.INSTANCE, executor, executor3);
        }, completableFuture);
    }

    protected SimpleReloadInstance(Executor executor, final Executor executor2, ResourceManager resourceManager, List<PreparableReloadListener> list, StateFactory<S> stateFactory, CompletableFuture<Unit> completableFuture) {
        this.resourceManager = resourceManager;
        this.listenerCount = list.size();
        this.startedTaskCounter.incrementAndGet();
        AtomicInteger var10001 = this.doneTaskCounter;
        completableFuture.thenRun(var10001::incrementAndGet);
        List<CompletableFuture<S>> list2 = Lists.newArrayList();
        final CompletableFuture<?> completableFuture2 = completableFuture;
        this.preparingListeners = Sets.newHashSet((Iterable)list);

        CompletableFuture completableFuture4;
        for(Iterator var9 = list.iterator(); var9.hasNext(); completableFuture2 = completableFuture4) {
            final PreparableReloadListener preparableReloadListener = (PreparableReloadListener)var9.next();
            completableFuture4 = stateFactory.create(new PreparableReloadListener.PreparationBarrier() {
                public <T> CompletableFuture<T> wait(T object) {
                    executor2.execute(() -> {
                        SimpleReloadInstance.this.preparingListeners.remove(preparableReloadListener);
                        if (SimpleReloadInstance.this.preparingListeners.isEmpty()) {
                            SimpleReloadInstance.this.allPreparations.complete(Unit.INSTANCE);
                        }

                    });
                    return SimpleReloadInstance.this.allPreparations.thenCombine(completableFuture2, (unit, object2) -> {
                        return object;
                    });
                }
            }, resourceManager, preparableReloadListener, (runnable) -> {
                this.startedTaskCounter.incrementAndGet();
                executor.execute(() -> {
                    runnable.run();
                    this.doneTaskCounter.incrementAndGet();
                });
            }, (runnable) -> {
                ++this.startedReloads;
                executor2.execute(() -> {
                    runnable.run();
                    ++this.finishedReloads;
                });
            });
            list2.add(completableFuture4);
        }

        this.allDone = Util.sequenceFailFast(list2);
    }

    public CompletableFuture<Unit> done() {
        return this.allDone.thenApply((list) -> {
            return Unit.INSTANCE;
        });
    }

    @Environment(EnvType.CLIENT)
    public float getActualProgress() {
        int i = this.listenerCount - this.preparingListeners.size();
        float f = (float)(this.doneTaskCounter.get() * 2 + this.finishedReloads * 2 + i * 1);
        float g = (float)(this.startedTaskCounter.get() * 2 + this.startedReloads * 2 + this.listenerCount * 1);
        return f / g;
    }

    @Environment(EnvType.CLIENT)
    public boolean isApplying() {
        return this.allPreparations.isDone();
    }

    @Environment(EnvType.CLIENT)
    public boolean isDone() {
        return this.allDone.isDone();
    }

    @Environment(EnvType.CLIENT)
    public void checkExceptions() {
        if (this.allDone.isCompletedExceptionally()) {
            this.allDone.join();
        }

    }

    public interface StateFactory<S> {
        CompletableFuture<S> create(PreparableReloadListener.PreparationBarrier var1, ResourceManager var2, PreparableReloadListener var3, Executor var4, Executor var5);
    }
}

