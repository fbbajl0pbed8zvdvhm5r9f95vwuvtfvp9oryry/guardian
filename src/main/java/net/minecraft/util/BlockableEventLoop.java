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

public abstract class BlockableEventLoop implements Executor {
    private static final Logger LOGGER = LogManager.getLogger();
    protected final Queue<Runnable> tasks = Queues.newConcurrentLinkedQueue();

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
            this.tasks.add(runnable);
        } else {
            runnable.run();
        }
    }

    public void runAllTasks() {
        Runnable runnable;
        while ((runnable = this.tasks.poll()) != null) {
            try {
                runnable.run();
            } catch (Exception exception) {
                LOGGER.fatal("Error executing task", exception);
            }
        }
    }

    public boolean shouldScheduleTasks() {
        return !this.isOnSameThread();
    }

    public abstract boolean isOnSameThread();
}

