package net.minecraft.world.level.chunk.storage;

import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Either;
import java.io.File;
import java.io.IOException;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Unit;
import net.minecraft.util.thread.ProcessorMailbox;
import net.minecraft.util.thread.StrictQueue;
import net.minecraft.world.level.ChunkPos;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class IOWorker implements AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger();
    private final AtomicBoolean shutdownRequested = new AtomicBoolean();
    private final ProcessorMailbox<StrictQueue.IntRunnable> mailbox;
    private final RegionFileStorage storage;
    private final Map<ChunkPos, PendingStore> pendingWrites = Maps.newLinkedHashMap();

    protected IOWorker(File file, boolean bl, String string) {
        this.storage = new RegionFileStorage(file, bl);
        this.mailbox = new ProcessorMailbox(new StrictQueue.FixedPriorityQueue(IOWorker.Priority.values().length), Util.ioPool(), "IOWorker-" + string);
    }

    public CompletableFuture<Void> store(ChunkPos chunkPos, CompoundTag compoundTag) {
        return this.submitTask(() -> {
            PendingStore pendingStore = (PendingStore)this.pendingWrites.computeIfAbsent(chunkPos, (chunkPosx) -> {
                return new PendingStore(compoundTag);
            });
            pendingStore.data = compoundTag;
            return Either.left(pendingStore.result);
        }).thenCompose(Function.identity());
    }

    @Nullable
    public CompoundTag load(ChunkPos chunkPos) throws IOException {
        CompletableFuture<CompoundTag> completableFuture = this.submitTask(() -> {
            PendingStore pendingStore = (PendingStore)this.pendingWrites.get(chunkPos);
            if (pendingStore != null) {
                return Either.left(pendingStore.data);
            } else {
                try {
                    CompoundTag compoundTag = this.storage.read(chunkPos);
                    return Either.left(compoundTag);
                } catch (Exception var4) {
                    LOGGER.warn((String)"Failed to read chunk {}", (Object)chunkPos, (Object)var4);
                    return Either.right(var4);
                }
            }
        });

        try {
            return (CompoundTag)completableFuture.join();
        } catch (CompletionException var4) {
            if (var4.getCause() instanceof IOException) {
                throw (IOException)var4.getCause();
            } else {
                throw var4;
            }
        }
    }

    public CompletableFuture<Void> synchronize() {
        CompletableFuture<Void> completableFuture = this.submitTask(() -> {
            return Either.left(CompletableFuture.allOf((CompletableFuture[])this.pendingWrites.values().stream().map((pendingStore) -> {
                return pendingStore.result;
            }).toArray((i) -> {
                return new CompletableFuture[i];
            })));
        }).thenCompose(Function.identity());
        return completableFuture.thenCompose((void_) -> {
            return this.submitTask(() -> {
                try {
                    this.storage.flush();
                    return Either.left((Object)null);
                } catch (Exception var2) {
                    LOGGER.warn((String)"Failed to synchronized chunks", (Throwable)var2);
                    return Either.right(var2);
                }
            });
        });
    }

    private <T> CompletableFuture<T> submitTask(Supplier<Either<T, Exception>> supplier) {
        return this.mailbox.askEither((processorHandle) -> {
            return new StrictQueue.IntRunnable(IOWorker.Priority.HIGH.ordinal(), () -> {
                if (!this.shutdownRequested.get()) {
                    processorHandle.tell(supplier.get());
                }

                this.tellStorePending();
            });
        });
    }

    private void storePendingChunk() {
        Iterator<Map.Entry<ChunkPos, PendingStore>> iterator = this.pendingWrites.entrySet().iterator();
        if (iterator.hasNext()) {
            Map.Entry<ChunkPos, PendingStore> entry = (Map.Entry)iterator.next();
            iterator.remove();
            this.runStore((ChunkPos)entry.getKey(), (PendingStore)entry.getValue());
            this.tellStorePending();
        }
    }

    private void tellStorePending() {
        this.mailbox.tell(new StrictQueue.IntRunnable(IOWorker.Priority.LOW.ordinal(), this::storePendingChunk));
    }

    private void runStore(ChunkPos chunkPos, PendingStore pendingStore) {
        try {
            this.storage.write(chunkPos, pendingStore.data);
            pendingStore.result.complete((Object)null);
        } catch (Exception var4) {
            LOGGER.error((String)"Failed to store chunk {}", (Object)chunkPos, (Object)var4);
            pendingStore.result.completeExceptionally(var4);
        }

    }

    public void close() throws IOException {
        if (this.shutdownRequested.compareAndSet(false, true)) {
            CompletableFuture<Unit> completableFuture = this.mailbox.ask((processorHandle) -> {
                return new StrictQueue.IntRunnable(IOWorker.Priority.HIGH.ordinal(), () -> {
                    processorHandle.tell(Unit.INSTANCE);
                });
            });

            try {
                completableFuture.join();
            } catch (CompletionException var4) {
                if (var4.getCause() instanceof IOException) {
                    throw (IOException)var4.getCause();
                }

                throw var4;
            }

            this.mailbox.close();
            this.pendingWrites.forEach(this::runStore);
            this.pendingWrites.clear();

            try {
                this.storage.close();
            } catch (Exception var3) {
                LOGGER.error((String)"Failed to close storage", (Throwable)var3);
            }

        }
    }

    static class PendingStore {
        private CompoundTag data;
        private final CompletableFuture<Void> result = new CompletableFuture();

        public PendingStore(CompoundTag compoundTag) {
            this.data = compoundTag;
        }
    }

    static enum Priority {
        HIGH,
        LOW;
    }
}

