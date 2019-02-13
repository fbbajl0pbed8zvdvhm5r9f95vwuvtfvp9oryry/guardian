package net.minecraft.util;

import com.google.common.collect.Queues;
import java.util.Queue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class BlockableEventLoop<R extends Runnable> implements Executor {
    private static final Logger LOGGER = LogManager.getLogger();
    protected final Queue<R> tasks = Queues.newConcurrentLinkedQueue();
    private boolean f_98664911 = false;

    @Environment(EnvType.CLIENT)
    public <V> CompletableFuture<V> submit(Supplier<V> supplier) {
        Validate.notNull(supplier);
        return this.shouldScheduleTasks() ? CompletableFuture.supplyAsync(supplier, this) : CompletableFuture.completedFuture(supplier.get());
    }

    public CompletableFuture<Object> submitAsync(Runnable runnable) {
        Validate.notNull(runnable);
        if (this.shouldScheduleTasks()) {
            return CompletableFuture.supplyAsync(() -> {
                runnable.run();
                return null;
            }, this);
        }

        runnable.run();
        return CompletableFuture.completedFuture(null);
    }

    @Override
    public void execute(Runnable runnable) {
        if (this.shouldScheduleTasks()) {
            this.tasks.add(this.wrapTask(runnable));
        } else {
            runnable.run();
        }
    }

    protected abstract R wrapTask(Runnable runnable);

    protected boolean runNextTask() {
        R runnable = this.tasks.poll();
        if (runnable == null) {
            return false;
        }

        this.f_98664911 = true;

        try {
            runnable.run();
        } catch (Exception exception) {
            LOGGER.fatal("Error executing task", exception);
        } finally {
            this.f_98664911 = false;
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    protected void runAllTasks() {
        while (this.runNextTask()) {
        }
    }

    protected <T> T m_49526158(CompletableFuture<T> completableFuture) {
        while (!completableFuture.isDone()) {
            this.runNextTask();
            Thread.yield();
        }

        return completableFuture.join();
    }

    public boolean shouldScheduleTasks() {
        return this.f_98664911 || !this.isOnSameThread();
    }

    public abstract boolean isOnSameThread();
}

