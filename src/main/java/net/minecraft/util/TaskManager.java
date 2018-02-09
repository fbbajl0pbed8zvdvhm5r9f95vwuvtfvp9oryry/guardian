package net.minecraft.util;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TaskManager<K, T extends Task<K, T>, R> {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Scheduler<K, T, R> scheduler;
    private boolean started = false;
    private int remaining = 1000;

    public TaskManager(Scheduler<K, T, R> scheduler) {
        this.scheduler = scheduler;
    }

    public void close() throws InterruptedException, ExecutionException {
        this.scheduler.close();
    }

    public void startBatch() {
        if (this.started) {
            throw new RuntimeException("Batch already started.");
        }

        this.remaining = 1000;
        this.started = true;
    }

    public CompletableFuture<R> addToBatch(K object) {
        if (!this.started) {
            throw new RuntimeException("Batch not properly started. Please use startBatch to create a new batch.");
        }

        CompletableFuture<R> completableFuture = this.scheduler.schedule(object);
        this.remaining--;
        if (this.remaining == 0) {
            completableFuture = this.scheduler.collect();
            this.remaining = 1000;
        }

        return completableFuture;
    }

    public CompletableFuture<R> endBatch() {
        if (!this.started) {
            throw new RuntimeException("Batch not properly started. Please use startBatch to create a new batch.");
        }

        if (this.remaining != 1000) {
            this.scheduler.collect();
        }

        this.started = false;
        return this.scheduler.lastBatch();
    }
}

