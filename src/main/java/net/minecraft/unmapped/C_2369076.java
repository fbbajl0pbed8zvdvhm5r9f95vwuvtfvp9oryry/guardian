package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.minecraft.server.world.chunk.ServerChunkCache;
import net.minecraft.util.math.ChunkPos;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_2369076 {
    private static final Logger f_5828773 = LogManager.getLogger();
    public static final int f_9708739 = ServerChunkCache.f_8714914 + 2;
    private final List<Long2ObjectLinkedOpenHashMap<List<Runnable>>> f_0360171 = IntStream.range(0, f_9708739)
        .mapToObj(i -> new Long2ObjectLinkedOpenHashMap())
        .collect(Collectors.toList());
    private volatile int f_6137017 = f_9708739;
    private final AtomicInteger f_0717504 = new AtomicInteger();
    private final AtomicInteger f_5967790 = new AtomicInteger();
    private final String f_3535468;

    public C_2369076(String string) {
        this.f_3535468 = string;
    }

    protected void m_9530975(int i, ChunkPos chunkPos, int j) {
        if (i < f_9708739) {
            Long2ObjectMap<List<Runnable>> long2ObjectMap = this.f_0360171.get(i);
            List<Runnable> list = long2ObjectMap.remove(chunkPos.toLong());
            if (i == this.f_6137017) {
                while (this.f_6137017 < f_9708739 && this.f_0360171.get(this.f_6137017).isEmpty()) {
                    this.f_6137017++;
                }
            }

            if (list != null && !list.isEmpty()) {
                this.f_0360171.get(j).computeIfAbsent(chunkPos.toLong(), l -> Lists.newArrayList()).addAll(list);
                this.f_6137017 = Math.min(this.f_6137017, j);
            }
        }
    }

    protected void m_5376406(Runnable runnable, ChunkPos chunkPos, int i) {
        this.f_0360171.get(i).computeIfAbsent(chunkPos.toLong(), l -> Lists.newArrayList()).add(runnable);
        this.f_6137017 = Math.min(this.f_6137017, i);
        this.f_0717504.getAndIncrement();
    }

    @Nullable
    public Runnable m_4386384() {
        if (this.f_6137017 >= f_9708739) {
            return null;
        }

        int i = this.f_6137017;
        Long2ObjectLinkedOpenHashMap<List<Runnable>> long2ObjectLinkedOpenHashMap = this.f_0360171.get(i);
        new ChunkPos(long2ObjectLinkedOpenHashMap.firstLongKey());
        List<Runnable> list = long2ObjectLinkedOpenHashMap.removeFirst();

        while (this.f_6137017 < f_9708739 && this.f_0360171.get(this.f_6137017).isEmpty()) {
            this.f_6137017++;
        }

        this.f_5967790.addAndGet(list.size());
        return () -> list.forEach(Runnable::run);
    }

    protected void m_9485540() {
        this.f_0717504.set(0);
        this.f_5967790.set(0);
    }

    protected int m_3597317() {
        return this.f_0717504.get();
    }

    protected int m_6185222() {
        return this.f_5967790.get();
    }

    @Override
    public String toString() {
        return this.f_3535468 + " " + this.f_6137017 + "...";
    }
}

