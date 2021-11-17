package net.minecraft.world.storage;

import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Either;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.class_6830;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.scanner.NbtScanner;
import net.minecraft.util.Unit;
import net.minecraft.util.Util;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.thread.TaskExecutor;
import net.minecraft.util.thread.TaskQueue;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class StorageIoWorker implements class_6830, AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger();
    private final AtomicBoolean closed = new AtomicBoolean();
    private final TaskExecutor<TaskQueue.PrioritizedTask> executor;
    private final RegionBasedStorage storage;
    private final Map<ChunkPos, StorageIoWorker.Result> results = Maps.newLinkedHashMap();

    protected StorageIoWorker(Path directory, boolean dsync, String name) {
        this.storage = new RegionBasedStorage(directory, dsync);
        this.executor = new TaskExecutor<>(new TaskQueue.Prioritized(StorageIoWorker.Priority.values().length), Util.getIoWorkerExecutor(), "IOWorker-" + name);
    }

    public CompletableFuture<Void> setResult(ChunkPos pos, @Nullable NbtCompound nbt) {
        return this.<CompletableFuture<Void>>run(() -> {
            StorageIoWorker.Result result = this.results.computeIfAbsent(pos, chunkPos -> new StorageIoWorker.Result(nbt));
            result.nbt = nbt;
            return Either.left(result.future);
        }).thenCompose(Function.identity());
    }

    @Nullable
    public NbtCompound getNbt(ChunkPos pos) throws IOException {
        CompletableFuture<NbtCompound> completableFuture = this.readChunkData(pos);

        try {
            return completableFuture.join();
        } catch (CompletionException completionException) {
            if (completionException.getCause() instanceof IOException) {
                throw (IOException)completionException.getCause();
            } else {
                throw completionException;
            }
        }
    }

    protected CompletableFuture<NbtCompound> readChunkData(ChunkPos pos) {
        return this.run(() -> {
            StorageIoWorker.Result result = this.results.get(pos);
            if (result != null) {
                return Either.left(result.nbt);
            }

            try {
                NbtCompound nbtCompound = this.storage.getTagAt(pos);
                return Either.left(nbtCompound);
            } catch (Exception exception) {
                LOGGER.warn("Failed to read chunk {}", pos, exception);
                return Either.right(exception);
            }
        });
    }

    public CompletableFuture<Void> completeAll(boolean sync) {
        CompletableFuture<Void> completableFuture = this.<CompletableFuture<Void>>run(
                () -> Either.left(CompletableFuture.allOf(this.results.values().stream().map(result -> result.future).toArray(CompletableFuture[]::new)))
            )
            .thenCompose(Function.identity());
        return sync ? completableFuture.thenCompose(void_ -> this.run(() -> {
            try {
                this.storage.sync();
                return Either.left(null);
            } catch (Exception exception) {
                LOGGER.warn("Failed to synchronize chunks", exception);
                return Either.right(exception);
            }
        })) : completableFuture.thenCompose(void_ -> this.run(() -> Either.left(null)));
    }

    @Override
    public CompletableFuture<Void> method_39795(ChunkPos chunkPos, NbtScanner nbtScanner) {
        return this.run(() -> {
            try {
                StorageIoWorker.Result result = this.results.get(chunkPos);
                if (result != null) {
                    if (result.nbt != null) {
                        result.nbt.accept(nbtScanner);
                    }
                } else {
                    this.storage.method_39802(chunkPos, nbtScanner);
                }

                return Either.left(null);
            } catch (Exception exception) {
                LOGGER.warn("Failed to bulk scan chunk {}", chunkPos, exception);
                return Either.right(exception);
            }
        });
    }

    private <T> CompletableFuture<T> run(Supplier<Either<T, Exception>> task) {
        return this.executor.askFallible(messageListener -> new TaskQueue.PrioritizedTask(StorageIoWorker.Priority.FOREGROUND.ordinal(), () -> {
            if (!this.closed.get()) {
                messageListener.send(task.get());
            }

            this.writeRemainingResults();
        }));
    }

    private void writeResult() {
        if (!this.results.isEmpty()) {
            Iterator<Entry<ChunkPos, StorageIoWorker.Result>> iterator = this.results.entrySet().iterator();
            Entry<ChunkPos, StorageIoWorker.Result> entry = iterator.next();
            iterator.remove();
            this.write(entry.getKey(), entry.getValue());
            this.writeRemainingResults();
        }
    }

    private void writeRemainingResults() {
        this.executor.send(new TaskQueue.PrioritizedTask(StorageIoWorker.Priority.BACKGROUND.ordinal(), this::writeResult));
    }

    private void write(ChunkPos pos, StorageIoWorker.Result result) {
        try {
            this.storage.write(pos, result.nbt);
            result.future.complete(null);
        } catch (Exception exception) {
            LOGGER.error("Failed to store chunk {}", pos, exception);
            result.future.completeExceptionally(exception);
        }
    }

    @Override
    public void close() throws IOException {
        if (this.closed.compareAndSet(false, true)) {
            this.executor
                .ask(messageListener -> new TaskQueue.PrioritizedTask(StorageIoWorker.Priority.SHUTDOWN.ordinal(), () -> messageListener.send(Unit.INSTANCE)))
                .join();
            this.executor.close();

            try {
                this.storage.close();
            } catch (Exception exception) {
                LOGGER.error("Failed to close storage", exception);
            }
        }
    }

    enum Priority {
        FOREGROUND,
        BACKGROUND,
        SHUTDOWN;
    }

    static class Result {
        @Nullable
        NbtCompound nbt;
        final CompletableFuture<Void> future = new CompletableFuture<>();

        public Result(@Nullable NbtCompound nbt) {
            this.nbt = nbt;
        }
    }
}

