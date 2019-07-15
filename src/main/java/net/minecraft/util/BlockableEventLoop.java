package net.minecraft.util;

import com.google.common.collect.Queues;
import java.util.Queue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.locks.LockSupport;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_70178026;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class BlockableEventLoop<R extends Runnable> implements C_70178026<R>, Executor {
    private final String name;
    private static final Logger LOGGER = LogManager.getLogger();
    private final Queue<R> tasks = Queues.newConcurrentLinkedQueue();
    private int blockingCount;

    protected BlockableEventLoop(String string) {
        this.name = string;
    }

    protected abstract R wrapTask(Runnable runnable);

    protected abstract boolean shouldRun(R runnable);

    public boolean isOnSameThread() {
        return Thread.currentThread() == this.getThread();
    }

    protected abstract Thread getThread();

    protected boolean shouldScheduleTasks() {
        return !this.isOnSameThread();
    }

    public int getPendingTasksCount() {
        return this.tasks.size();
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Environment(EnvType.CLIENT)
    public <V> CompletableFuture<V> submit(Supplier<V> supplier) {
        return this.shouldScheduleTasks() ? CompletableFuture.supplyAsync(supplier, this) : CompletableFuture.completedFuture(supplier.get());
    }

    private CompletableFuture<Void> submitAsync(Runnable runnable) {
        return CompletableFuture.supplyAsync(() -> {
            runnable.run();
            return null;
        }, this);
    }

    public CompletableFuture<Void> submit(Runnable runnable) {
        if (this.shouldScheduleTasks()) {
            return this.submitAsync(runnable);
        }

        runnable.run();
        return CompletableFuture.completedFuture(null);
    }

    public void executeBlocking(Runnable runnable) {
        if (!this.isOnSameThread()) {
            this.submitAsync(runnable).join();
        } else {
            runnable.run();
        }
    }

    public void tell(R runnable) {
        this.tasks.add(runnable);
        LockSupport.unpark(this.getThread());
    }

    @Override
    public void execute(Runnable runnable) {
        if (this.shouldScheduleTasks()) {
            this.tell(this.wrapTask(runnable));
        } else {
            runnable.run();
        }
    }

    protected void runAllTasks() {
        while (this.runNextTask()) {
        }
    }

    @Environment(EnvType.CLIENT)
    protected void clearTasks() {
        this.tasks.clear();
    }

    protected boolean runNextTask() {
        R runnable = this.tasks.peek();
        if (runnable == null) {
            return false;
        }

        if (this.blockingCount == 0 && !this.shouldRun(runnable)) {
            return false;
        }

        this.runTask(this.tasks.remove());
        return true;
    }

    public void managedBlock(BooleanSupplier booleanSupplier) {
        this.blockingCount++;

        try {
            while (!booleanSupplier.getAsBoolean()) {
                if (!this.runNextTask()) {
                    this.waitForTasks();
                }
            }
        } finally {
            this.blockingCount--;
        }
    }

    protected void waitForTasks() {
        Thread.yield();
        LockSupport.parkNanos("waiting for tasks", 100000L);
    }

    protected void runTask(R runnable) {
        try {
            runnable.run();
        } catch (Exception exception) {
            LOGGER.fatal("Error executing task on {}", this.getName(), exception);
        }
    }
}

