package com.mojang.realmsclient.gui.task;

import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.TimeSource;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class DataFetcher {
    static final Logger LOGGER = LogUtils.getLogger();
    final Executor executor;
    final TimeUnit resolution;
    final TimeSource timeSource;

    public DataFetcher(Executor executor, TimeUnit timeUnit, TimeSource timeSource) {
        this.executor = executor;
        this.resolution = timeUnit;
        this.timeSource = timeSource;
    }

    public <T> Task<T> createTask(String string, Callable<T> callable, Duration duration, RepeatedDelayStrategy repeatedDelayStrategy) {
        long l = this.resolution.convert(duration);
        if (l == 0L) {
            throw new IllegalArgumentException("Period of " + duration + " too short for selected resolution of " + this.resolution);
        } else {
            return new Task(string, callable, l, repeatedDelayStrategy);
        }
    }

    public Subscription createSubscription() {
        return new Subscription();
    }

    @Environment(EnvType.CLIENT)
    public class Task<T> {
        private final String id;
        private final Callable<T> updater;
        private final long period;
        private final RepeatedDelayStrategy repeatStrategy;
        @Nullable
        private CompletableFuture<ComputationResult<T>> pendingTask;
        @Nullable
        SuccessfulComputationResult<T> lastResult;
        private long nextUpdate = -1L;

        Task(String string, Callable<T> callable, long l, RepeatedDelayStrategy repeatedDelayStrategy) {
            this.id = string;
            this.updater = callable;
            this.period = l;
            this.repeatStrategy = repeatedDelayStrategy;
        }

        void updateIfNeeded(long l) {
            if (this.pendingTask != null) {
                ComputationResult<T> computationResult = (ComputationResult)this.pendingTask.getNow((Object)null);
                if (computationResult == null) {
                    return;
                }

                this.pendingTask = null;
                long m = computationResult.time;
                computationResult.value().ifLeft((object) -> {
                    this.lastResult = new SuccessfulComputationResult(object, m);
                    this.nextUpdate = m + this.period * this.repeatStrategy.delayCyclesAfterSuccess();
                }).ifRight((exception) -> {
                    long mx = this.repeatStrategy.delayCyclesAfterFailure();
                    DataFetcher.LOGGER.warn("Failed to process task {}, will repeat after {} cycles", this.id, mx, exception);
                    this.nextUpdate = m + this.period * mx;
                });
            }

            if (this.nextUpdate <= l) {
                this.pendingTask = CompletableFuture.supplyAsync(() -> {
                    long m;
                    try {
                        T object = this.updater.call();
                        m = DataFetcher.this.timeSource.get(DataFetcher.this.resolution);
                        return new ComputationResult(Either.left(object), m);
                    } catch (Exception var4) {
                        m = DataFetcher.this.timeSource.get(DataFetcher.this.resolution);
                        return new ComputationResult(Either.right(var4), m);
                    }
                }, DataFetcher.this.executor);
            }

        }

        public void reset() {
            this.pendingTask = null;
            this.lastResult = null;
            this.nextUpdate = -1L;
        }
    }

    @Environment(EnvType.CLIENT)
    public class Subscription {
        private final List<SubscribedTask<?>> subscriptions = new ArrayList();

        public <T> void subscribe(Task<T> task, Consumer<T> consumer) {
            SubscribedTask<T> subscribedTask = DataFetcher.this.new SubscribedTask(task, consumer);
            this.subscriptions.add(subscribedTask);
            subscribedTask.runCallbackIfNeeded();
        }

        public void forceUpdate() {
            Iterator var1 = this.subscriptions.iterator();

            while(var1.hasNext()) {
                SubscribedTask<?> subscribedTask = (SubscribedTask)var1.next();
                subscribedTask.runCallback();
            }

        }

        public void tick() {
            Iterator var1 = this.subscriptions.iterator();

            while(var1.hasNext()) {
                SubscribedTask<?> subscribedTask = (SubscribedTask)var1.next();
                subscribedTask.update(DataFetcher.this.timeSource.get(DataFetcher.this.resolution));
            }

        }

        public void reset() {
            Iterator var1 = this.subscriptions.iterator();

            while(var1.hasNext()) {
                SubscribedTask<?> subscribedTask = (SubscribedTask)var1.next();
                subscribedTask.reset();
            }

        }
    }

    @Environment(EnvType.CLIENT)
    private class SubscribedTask<T> {
        private final Task<T> task;
        private final Consumer<T> output;
        private long lastCheckTime = -1L;

        SubscribedTask(Task<T> task, Consumer<T> consumer) {
            this.task = task;
            this.output = consumer;
        }

        void update(long l) {
            this.task.updateIfNeeded(l);
            this.runCallbackIfNeeded();
        }

        void runCallbackIfNeeded() {
            SuccessfulComputationResult<T> successfulComputationResult = this.task.lastResult;
            if (successfulComputationResult != null && this.lastCheckTime < successfulComputationResult.time) {
                this.output.accept(successfulComputationResult.value);
                this.lastCheckTime = successfulComputationResult.time;
            }

        }

        void runCallback() {
            SuccessfulComputationResult<T> successfulComputationResult = this.task.lastResult;
            if (successfulComputationResult != null) {
                this.output.accept(successfulComputationResult.value);
                this.lastCheckTime = successfulComputationResult.time;
            }

        }

        void reset() {
            this.task.reset();
            this.lastCheckTime = -1L;
        }
    }

    @Environment(EnvType.CLIENT)
    private static record SuccessfulComputationResult<T>(T value, long time) {
        SuccessfulComputationResult(T object, long l) {
            this.value = object;
            this.time = l;
        }

        public T value() {
            return this.value;
        }

        public long time() {
            return this.time;
        }
    }

    @Environment(EnvType.CLIENT)
    private static record ComputationResult<T>(Either<T, Exception> value, long time) {
        ComputationResult(Either<T, Exception> either, long l) {
            this.value = either;
            this.time = l;
        }

        public Either<T, Exception> value() {
            return this.value;
        }

        public long time() {
            return this.time;
        }
    }
}

