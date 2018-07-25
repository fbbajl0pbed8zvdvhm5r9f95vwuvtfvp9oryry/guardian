package net.minecraft.util;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Streams;
import com.google.common.util.concurrent.MoreExecutors;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ForkJoinWorkerThread;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class Scheduler<K, T extends Task<K, T>, R> {
    private static final Logger LOGGER = LogManager.getLogger();
    protected final ExecutorService scheduler;
    private final ExecutorService worker;
    private final AtomicInteger workerId = new AtomicInteger(1);
    private final List<CompletableFuture<R>> currentBatch = Lists.newArrayList();
    private CompletableFuture<R> prevBatch = CompletableFuture.completedFuture(null);
    private CompletableFuture<R> lastBatch = CompletableFuture.completedFuture(null);
    private final Supplier<Map<T, CompletableFuture<R>>> futuresMaps;
    private final Supplier<Map<T, CompletableFuture<Void>>> f_73038811;
    private final T target;

    public Scheduler(String string, int i, T task, Supplier<Map<T, CompletableFuture<R>>> supplier, Supplier<Map<T, CompletableFuture<Void>>> supplier2) {
        this.target = task;
        this.futuresMaps = supplier;
        this.f_73038811 = supplier2;
        if (i == 0) {
            this.scheduler = MoreExecutors.newDirectExecutorService();
        } else {
            this.scheduler = Executors.newSingleThreadExecutor(new SchedulerThreadFactory(string + "-Scheduler"));
        }

        if (i <= 1) {
            this.worker = MoreExecutors.newDirectExecutorService();
        } else {
            this.worker = new ForkJoinPool(i - 1, forkJoinPool -> new ForkJoinWorkerThread(forkJoinPool) {
                {
                    this.setName(string + "-Worker-" + Scheduler.this.workerId.getAndIncrement());
                }
            }, (thread, throwable) -> LOGGER.error(String.format("Caught exception in thread %s", thread), throwable), true);
        }
    }

    public CompletableFuture<R> schedule(K object) {
        CompletableFuture<R> completableFuture = this.prevBatch;
        Supplier<CompletableFuture<R>> supplier = () -> this.getTasks(object).getFuture(completableFuture, this.target);
        CompletableFuture<CompletableFuture<R>> completableFuture2 = CompletableFuture.supplyAsync(supplier, this.scheduler);
        CompletableFuture<R> completableFuture3 = completableFuture2.thenComposeAsync(completableFuturex -> completableFuturex, this.worker);
        this.currentBatch.add(completableFuture3);
        return completableFuture3;
    }

    public CompletableFuture<R> collect() {
        CompletableFuture<R> completableFuture = this.currentBatch.remove(this.currentBatch.size() - 1);
        CompletableFuture<R> completableFuture2 = CompletableFuture.allOf(this.currentBatch.toArray(new CompletableFuture[0]))
            .thenCompose(void_ -> completableFuture);
        this.lastBatch = completableFuture2;
        this.currentBatch.clear();
        this.prevBatch = completableFuture2;
        return completableFuture2;
    }

    protected Scheduler.Tasks getTasks(K object) {
        return this.getTasks(object, true);
    }

    @Nullable
    protected abstract Scheduler.Tasks getTasks(K object, boolean bl);

    public void close() throws InterruptedException {
        this.scheduler.shutdown();
        this.scheduler.awaitTermination(1L, TimeUnit.DAYS);
        this.worker.shutdown();
        this.worker.awaitTermination(1L, TimeUnit.DAYS);
    }

    protected abstract R runTask(K object, T task, Map<K, R> map);

    @Nullable
    public R getResult(K object, boolean bl) {
        Scheduler<K, T, R>.Tasks tasks = this.getTasks(object, bl);
        return (R)(tasks != null ? tasks.getResult() : null);
    }

    public CompletableFuture<R> lastBatch() {
        CompletableFuture<R> completableFuture = this.lastBatch;
        return completableFuture.thenApply(object -> (R)object);
    }

    protected abstract void release(K object, Scheduler.Tasks tasks);

    protected abstract Scheduler.Tasks retain(K object, Scheduler.Tasks tasks);

    public final class Tasks {
        private final Map<T, CompletableFuture<R>> futures = Scheduler.this.futuresMaps.get();
        private final K key;
        private final R result;

        public Tasks(K object, R object2, T task) {
            this.key = object;
            this.result = object2;

            while (task != null) {
                this.futures.put(task, CompletableFuture.completedFuture(object2));
                task = task.getParent();
            }
        }

        public R getResult() {
            return this.result;
        }

        private CompletableFuture<R> getFuture(CompletableFuture<R> completableFuture, T task) {
            Map<K, CompletableFuture<R>> map = new ConcurrentHashMap<>();
            return this.futures
                .computeIfAbsent(
                    task,
                    task2 -> {
                        if (task.getParent() == null) {
                            return CompletableFuture.completedFuture(this.result);
                        }

                        task.prepare(
                            this.key,
                            (object, taskxx) -> {
                                CompletableFuture var10000 = map.put(
                                    object, Scheduler.this.retain(object, Scheduler.this.getTasks(object)).getFuture(completableFuture, (T)taskxx)
                                );
                            }
                        );
                        CompletableFuture<?>[] completableFutures = Streams.concat(Stream.of(completableFuture), map.values().stream())
                            .toArray(CompletableFuture[]::new);
                        CompletableFuture<R> completableFuture2 = CompletableFuture.allOf(completableFutures)
                            .thenApplyAsync(void_ -> Scheduler.this.runTask(this.key, task, Maps.transformValues(map, completableFuturexx -> {
                                try {
                                    return (R)completableFuturexx.get();
                                } catch (InterruptedException | ExecutionException exception) {
                                    throw new RuntimeException(exception);
                                }
                            })), Scheduler.this.worker)
                            .thenApplyAsync(object -> {
                                for (K object2 : map.keySet()) {
                                    Scheduler.this.release(object2, Scheduler.this.getTasks(object2));
                                }

                                return (R)object;
                            }, Scheduler.this.scheduler);
                        this.futures.put(task, completableFuture2);
                        return completableFuture2;
                    }
                );
        }
    }
}

