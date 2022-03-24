package net.minecraft.world.level.chunk.storage;

import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import java.io.IOException;
import java.nio.file.Path;
import java.util.BitSet;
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
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.StreamTagVisitor;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.visitors.CollectFields;
import net.minecraft.nbt.visitors.FieldSelector;
import net.minecraft.util.Unit;
import net.minecraft.util.thread.ProcessorMailbox;
import net.minecraft.util.thread.StrictQueue;
import net.minecraft.world.level.ChunkPos;
import org.slf4j.Logger;

public class IOWorker implements ChunkScanAccess, AutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final AtomicBoolean shutdownRequested = new AtomicBoolean();
    private final ProcessorMailbox<StrictQueue.IntRunnable> mailbox;
    private final RegionFileStorage storage;
    private final Map<ChunkPos, PendingStore> pendingWrites = Maps.newLinkedHashMap();
    private final Long2ObjectLinkedOpenHashMap<CompletableFuture<BitSet>> regionCacheForBlender = new Long2ObjectLinkedOpenHashMap();
    private static final int REGION_CACHE_SIZE = 1024;

    protected IOWorker(Path path, boolean bl, String string) {
        this.storage = new RegionFileStorage(path, bl);
        this.mailbox = new ProcessorMailbox(new StrictQueue.FixedPriorityQueue(IOWorker.Priority.values().length), Util.ioPool(), "IOWorker-" + string);
    }

    public boolean isOldChunkAround(ChunkPos chunkPos, int i) {
        ChunkPos chunkPos2 = new ChunkPos(chunkPos.x - i, chunkPos.z - i);
        ChunkPos chunkPos3 = new ChunkPos(chunkPos.x + i, chunkPos.z + i);

        for(int j = chunkPos2.getRegionX(); j <= chunkPos3.getRegionX(); ++j) {
            for(int k = chunkPos2.getRegionZ(); k <= chunkPos3.getRegionZ(); ++k) {
                BitSet bitSet = (BitSet)this.getOrCreateOldDataForRegion(j, k).join();
                if (!bitSet.isEmpty()) {
                    ChunkPos chunkPos4 = ChunkPos.minFromRegion(j, k);
                    int l = Math.max(chunkPos2.x - chunkPos4.x, 0);
                    int m = Math.max(chunkPos2.z - chunkPos4.z, 0);
                    int n = Math.min(chunkPos3.x - chunkPos4.x, 31);
                    int o = Math.min(chunkPos3.z - chunkPos4.z, 31);

                    for(int p = l; p <= n; ++p) {
                        for(int q = m; q <= o; ++q) {
                            int r = q * 32 + p;
                            if (bitSet.get(r)) {
                                return true;
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    private CompletableFuture<BitSet> getOrCreateOldDataForRegion(int i, int j) {
        long l = ChunkPos.asLong(i, j);
        synchronized(this.regionCacheForBlender) {
            CompletableFuture<BitSet> completableFuture = (CompletableFuture)this.regionCacheForBlender.getAndMoveToFirst(l);
            if (completableFuture == null) {
                completableFuture = this.createOldDataForRegion(i, j);
                this.regionCacheForBlender.putAndMoveToFirst(l, completableFuture);
                if (this.regionCacheForBlender.size() > 1024) {
                    this.regionCacheForBlender.removeLast();
                }
            }

            return completableFuture;
        }
    }

    private CompletableFuture<BitSet> createOldDataForRegion(int i, int j) {
        return CompletableFuture.supplyAsync(() -> {
            ChunkPos chunkPos = ChunkPos.minFromRegion(i, j);
            ChunkPos chunkPos2 = ChunkPos.maxFromRegion(i, j);
            BitSet bitSet = new BitSet();
            ChunkPos.rangeClosed(chunkPos, chunkPos2).forEach((chunkPosx) -> {
                CollectFields collectFields = new CollectFields(new FieldSelector[]{new FieldSelector("Level", IntTag.TYPE, "DataVersion"), new FieldSelector(IntTag.TYPE, "DataVersion"), new FieldSelector("Level", "blending_data", StringTag.TYPE, "old_noise"), new FieldSelector(CompoundTag.TYPE, "blending_data")});
                this.scanChunk(chunkPosx, collectFields).join();
                Tag tag = collectFields.getResult();
                if (tag instanceof CompoundTag compoundTag) {
                    int i = chunkPosx.getRegionLocalZ() * 32 + chunkPosx.getRegionLocalX();
                    bitSet.set(i, this.isOldChunk(compoundTag));
                }

            });
            return bitSet;
        }, Util.backgroundExecutor());
    }

    private boolean isOldChunk(CompoundTag compoundTag) {
        CompoundTag compoundTag3;
        if (compoundTag.contains("Level", 10)) {
            compoundTag3 = compoundTag.getCompound("Level");
            if (compoundTag3.contains("blending_data", 10) || compoundTag3.contains("DataVersion", 99)) {
                compoundTag = compoundTag3;
            }
        }

        if (compoundTag.contains("blending_data", 10)) {
            compoundTag3 = compoundTag.getCompound("blending_data");
            return compoundTag3.contains("old_noise", 99) ? compoundTag3.getBoolean("old_noise") : true;
        } else if (compoundTag.contains("DataVersion", 99)) {
            return compoundTag.getInt("DataVersion") < 2832;
        } else {
            return true;
        }
    }

    public CompletableFuture<Void> store(ChunkPos chunkPos, @Nullable CompoundTag compoundTag) {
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
        CompletableFuture<CompoundTag> completableFuture = this.loadAsync(chunkPos);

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

    protected CompletableFuture<CompoundTag> loadAsync(ChunkPos chunkPos) {
        return this.submitTask(() -> {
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
    }

    public CompletableFuture<Void> synchronize(boolean bl) {
        CompletableFuture<Void> completableFuture = this.submitTask(() -> {
            return Either.left(CompletableFuture.allOf((CompletableFuture[])this.pendingWrites.values().stream().map((pendingStore) -> {
                return pendingStore.result;
            }).toArray((i) -> {
                return new CompletableFuture[i];
            })));
        }).thenCompose(Function.identity());
        return bl ? completableFuture.thenCompose((void_) -> {
            return this.submitTask(() -> {
                try {
                    this.storage.flush();
                    return Either.left((Object)null);
                } catch (Exception var2) {
                    LOGGER.warn((String)"Failed to synchronize chunks", (Throwable)var2);
                    return Either.right(var2);
                }
            });
        }) : completableFuture.thenCompose((void_) -> {
            return this.submitTask(() -> {
                return Either.left((Object)null);
            });
        });
    }

    public CompletableFuture<Void> scanChunk(ChunkPos chunkPos, StreamTagVisitor streamTagVisitor) {
        return this.submitTask(() -> {
            try {
                PendingStore pendingStore = (PendingStore)this.pendingWrites.get(chunkPos);
                if (pendingStore != null) {
                    if (pendingStore.data != null) {
                        pendingStore.data.acceptAsRoot(streamTagVisitor);
                    }
                } else {
                    this.storage.scanChunk(chunkPos, streamTagVisitor);
                }

                return Either.left((Object)null);
            } catch (Exception var4) {
                LOGGER.warn((String)"Failed to bulk scan chunk {}", (Object)chunkPos, (Object)var4);
                return Either.right(var4);
            }
        });
    }

    private <T> CompletableFuture<T> submitTask(Supplier<Either<T, Exception>> supplier) {
        return this.mailbox.askEither((processorHandle) -> {
            return new StrictQueue.IntRunnable(IOWorker.Priority.FOREGROUND.ordinal(), () -> {
                if (!this.shutdownRequested.get()) {
                    processorHandle.tell((Either)supplier.get());
                }

                this.tellStorePending();
            });
        });
    }

    private void storePendingChunk() {
        if (!this.pendingWrites.isEmpty()) {
            Iterator<Map.Entry<ChunkPos, PendingStore>> iterator = this.pendingWrites.entrySet().iterator();
            Map.Entry<ChunkPos, PendingStore> entry = (Map.Entry)iterator.next();
            iterator.remove();
            this.runStore((ChunkPos)entry.getKey(), (PendingStore)entry.getValue());
            this.tellStorePending();
        }
    }

    private void tellStorePending() {
        this.mailbox.tell(new StrictQueue.IntRunnable(IOWorker.Priority.BACKGROUND.ordinal(), this::storePendingChunk));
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
            this.mailbox.ask((processorHandle) -> {
                return new StrictQueue.IntRunnable(IOWorker.Priority.SHUTDOWN.ordinal(), () -> {
                    processorHandle.tell(Unit.INSTANCE);
                });
            }).join();
            this.mailbox.close();

            try {
                this.storage.close();
            } catch (Exception var2) {
                LOGGER.error((String)"Failed to close storage", (Throwable)var2);
            }

        }
    }

    private static enum Priority {
        FOREGROUND,
        BACKGROUND,
        SHUTDOWN;
    }

    static class PendingStore {
        @Nullable
        CompoundTag data;
        final CompletableFuture<Void> result = new CompletableFuture();

        public PendingStore(@Nullable CompoundTag compoundTag) {
            this.data = compoundTag;
        }
    }
}

