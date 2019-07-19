package net.minecraft.server.level;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Either;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.world.level.ChunkPos;

public class ChunkTaskPriorityQueue<T> {
    public static final int PRIORITY_LEVEL_COUNT;
    private final List<Long2ObjectLinkedOpenHashMap<List<Optional<T>>>> taskQueue;
    private volatile int firstQueue;
    private final String name;
    private final LongSet acquired;
    private final int maxTasks;

    public ChunkTaskPriorityQueue(String string, int i) {
        this.taskQueue = (List)IntStream.range(0, PRIORITY_LEVEL_COUNT).mapToObj((ix) -> {
            return new Long2ObjectLinkedOpenHashMap();
        }).collect(Collectors.toList());
        this.firstQueue = PRIORITY_LEVEL_COUNT;
        this.acquired = new LongOpenHashSet();
        this.name = string;
        this.maxTasks = i;
    }

    protected void resortChunkTasks(int i, ChunkPos chunkPos, int j) {
        if (i < PRIORITY_LEVEL_COUNT) {
            Long2ObjectLinkedOpenHashMap<List<Optional<T>>> long2ObjectLinkedOpenHashMap = (Long2ObjectLinkedOpenHashMap)this.taskQueue.get(i);
            List<Optional<T>> list = (List)long2ObjectLinkedOpenHashMap.remove(chunkPos.toLong());
            if (i == this.firstQueue) {
                while(this.firstQueue < PRIORITY_LEVEL_COUNT && ((Long2ObjectLinkedOpenHashMap)this.taskQueue.get(this.firstQueue)).isEmpty()) {
                    ++this.firstQueue;
                }
            }

            if (list != null && !list.isEmpty()) {
                ((List)((Long2ObjectLinkedOpenHashMap)this.taskQueue.get(j)).computeIfAbsent(chunkPos.toLong(), (l) -> {
                    return Lists.newArrayList();
                })).addAll(list);
                this.firstQueue = Math.min(this.firstQueue, j);
            }

        }
    }

    protected void submit(Optional<T> optional, long l, int i) {
        ((List)((Long2ObjectLinkedOpenHashMap)this.taskQueue.get(i)).computeIfAbsent(l, (lx) -> {
            return Lists.newArrayList();
        })).add(optional);
        this.firstQueue = Math.min(this.firstQueue, i);
    }

    protected void release(long l, boolean bl) {
        Iterator var4 = this.taskQueue.iterator();

        while(var4.hasNext()) {
            Long2ObjectLinkedOpenHashMap<List<Optional<T>>> long2ObjectLinkedOpenHashMap = (Long2ObjectLinkedOpenHashMap)var4.next();
            List<Optional<T>> list = (List)long2ObjectLinkedOpenHashMap.get(l);
            if (list != null) {
                if (bl) {
                    list.clear();
                } else {
                    list.removeIf((optional) -> {
                        return !optional.isPresent();
                    });
                }

                if (list.isEmpty()) {
                    long2ObjectLinkedOpenHashMap.remove(l);
                }
            }
        }

        while(this.firstQueue < PRIORITY_LEVEL_COUNT && ((Long2ObjectLinkedOpenHashMap)this.taskQueue.get(this.firstQueue)).isEmpty()) {
            ++this.firstQueue;
        }

        this.acquired.remove(l);
    }

    private Runnable acquire(long l) {
        return () -> {
            this.acquired.add(l);
        };
    }

    @Nullable
    public Stream<Either<T, Runnable>> pop() {
        if (this.acquired.size() >= this.maxTasks) {
            return null;
        } else if (this.firstQueue >= PRIORITY_LEVEL_COUNT) {
            return null;
        } else {
            int i = this.firstQueue;
            Long2ObjectLinkedOpenHashMap<List<Optional<T>>> long2ObjectLinkedOpenHashMap = (Long2ObjectLinkedOpenHashMap)this.taskQueue.get(i);
            long l = long2ObjectLinkedOpenHashMap.firstLongKey();

            List list;
            for(list = (List)long2ObjectLinkedOpenHashMap.removeFirst(); this.firstQueue < PRIORITY_LEVEL_COUNT && ((Long2ObjectLinkedOpenHashMap)this.taskQueue.get(this.firstQueue)).isEmpty(); ++this.firstQueue) {
            }

            return list.stream().map((optional) -> {
                return (Either)optional.map(Either::left).orElseGet(() -> {
                    return Either.right(this.acquire(l));
                });
            });
        }
    }

    public String toString() {
        return this.name + " " + this.firstQueue + "...";
    }

    @VisibleForTesting
    LongSet getAcquired() {
        return new LongOpenHashSet(this.acquired);
    }

    static {
        PRIORITY_LEVEL_COUNT = ChunkMap.MAX_CHUNK_DISTANCE + 2;
    }
}

