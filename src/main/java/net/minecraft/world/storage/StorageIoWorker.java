package net.minecraft.world.storage;

import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Either;
import java.io.File;
import java.io.IOException;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Unit;
import net.minecraft.util.Util;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.thread.TaskExecutor;
import net.minecraft.util.thread.TaskQueue;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class StorageIoWorker implements AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger();
    private final AtomicBoolean closed = new AtomicBoolean();
    private final TaskExecutor<TaskQueue.PrioritizedTask> field_24468;
    private final RegionBasedStorage storage;
    private final Map<ChunkPos, StorageIoWorker.Result> results = Maps.newLinkedHashMap();

    protected StorageIoWorker(File file, boolean bl, String string) {
        this.storage = new RegionBasedStorage(file, bl);
        this.field_24468 = new TaskExecutor<>(
            new TaskQueue.Prioritized(StorageIoWorker.Priority.values().length), Util.getIoWorkerExecutor(), "IOWorker-" + string
        );
    }

    public CompletableFuture<Void> setResult(ChunkPos pos, CompoundTag nbt) {
        return this.<CompletableFuture<Void>>run(() -> {
            StorageIoWorker.Result result = this.results.computeIfAbsent(pos, chunkPos -> new StorageIoWorker.Result(nbt));
            result.nbt = nbt;
            return Either.left(result.future);
        }).thenCompose(Function.identity());
    }

    @Nullable
    public CompoundTag getNbt(ChunkPos pos) throws IOException {
        CompletableFuture<CompoundTag> completableFuture = this.run(() -> {
            StorageIoWorker.Result result = this.results.get(pos);
            if (result != null) {
                return Either.left(result.nbt);
            }

            try {
                CompoundTag compoundTag = this.storage.getTagAt(pos);
                return Either.left(compoundTag);
            } catch (Exception exception) {
                LOGGER.warn("Failed to read chunk {}", pos, exception);
                return Either.right(exception);
            }
        });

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

    public CompletableFuture<Void> completeAll() {
        CompletableFuture<Void> completableFuture = this.<CompletableFuture<Void>>run(
                () -> Either.left(CompletableFuture.allOf(this.results.values().stream().map(result -> result.future).toArray(CompletableFuture[]::new)))
            )
            .thenCompose(Function.identity());
        return completableFuture.thenCompose(void_ -> this.run(() -> {
            try {
                this.storage.method_26982();
                return Either.left(null);
            } catch (Exception exception) {
                LOGGER.warn("Failed to synchronized chunks", exception);
                return Either.right(exception);
            }
        }));
    }

    private <T> CompletableFuture<T> run(Supplier<Either<T, Exception>> supplier) {
        return this.field_24468.method_27918(messageListener -> new TaskQueue.PrioritizedTask(StorageIoWorker.Priority.HIGH.ordinal(), () -> {
            if (!this.closed.get()) {
                messageListener.send(supplier.get());
            }

            this.method_27945();
        }));
    }

    private void writeResult() {
        Iterator<Entry<ChunkPos, StorageIoWorker.Result>> iterator = this.results.entrySet().iterator();
        if (iterator.hasNext()) {
            Entry<ChunkPos, StorageIoWorker.Result> entry = iterator.next();
            iterator.remove();
            this.write(entry.getKey(), entry.getValue());
            this.method_27945();
        }
    }

    private void method_27945() {
        this.field_24468.send(new TaskQueue.PrioritizedTask(StorageIoWorker.Priority.LOW.ordinal(), this::writeResult));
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
            CompletableFuture<Unit> completableFuture = this.field_24468
                .ask(messageListener -> new TaskQueue.PrioritizedTask(StorageIoWorker.Priority.HIGH.ordinal(), () -> messageListener.send(Unit.INSTANCE)));

            try {
                completableFuture.join();
            } catch (CompletionException completionException) {
                if (completionException.getCause() instanceof IOException) {
                    throw (IOException)completionException.getCause();
                }

                throw completionException;
            }

            this.field_24468.close();
            this.results.forEach(this::write);
            this.results.clear();

            try {
                this.storage.close();
            } catch (Exception exception) {
                LOGGER.error("Failed to close storage", exception);
            }
        }
    }

    enum Priority {
        HIGH,
        LOW;
    }

    static class Result {
        private CompoundTag nbt;
        private final CompletableFuture<Void> future = new CompletableFuture<>();

        public Result(CompoundTag compoundTag) {
            this.nbt = compoundTag;
        }
    }
}

