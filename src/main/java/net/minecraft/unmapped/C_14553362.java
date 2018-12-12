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

public class C_14553362 {
    private static final Logger f_40862957 = LogManager.getLogger();
    public static final int f_15873912 = ServerChunkCache.f_31875654 + 2;
    private final List<Long2ObjectLinkedOpenHashMap<List<Runnable>>> f_27604618 = IntStream.range(0, f_15873912)
        .mapToObj(i -> new Long2ObjectLinkedOpenHashMap())
        .collect(Collectors.toList());
    private volatile int f_01988547 = f_15873912;
    private final AtomicInteger f_76991580 = new AtomicInteger();
    private final AtomicInteger f_16504373 = new AtomicInteger();
    private final String f_39513950;

    public C_14553362(String string) {
        this.f_39513950 = string;
    }

    protected void m_88488027(int i, ChunkPos chunkPos, int j) {
        if (i < f_15873912) {
            Long2ObjectMap<List<Runnable>> long2ObjectMap = this.f_27604618.get(i);
            List<Runnable> list = long2ObjectMap.remove(chunkPos.toLong());
            if (i == this.f_01988547) {
                while (this.f_01988547 < f_15873912 && this.f_27604618.get(this.f_01988547).isEmpty()) {
                    this.f_01988547++;
                }
            }

            if (list != null && !list.isEmpty()) {
                this.f_27604618.get(j).computeIfAbsent(chunkPos.toLong(), l -> Lists.newArrayList()).addAll(list);
                this.f_01988547 = Math.min(this.f_01988547, j);
            }
        }
    }

    protected void m_39969797(Runnable runnable, ChunkPos chunkPos, int i) {
        this.f_27604618.get(i).computeIfAbsent(chunkPos.toLong(), l -> Lists.newArrayList()).add(runnable);
        this.f_01988547 = Math.min(this.f_01988547, i);
        this.f_76991580.getAndIncrement();
    }

    @Nullable
    public Runnable m_70453633() {
        if (this.f_01988547 >= f_15873912) {
            return null;
        }

        int i = this.f_01988547;
        Long2ObjectLinkedOpenHashMap<List<Runnable>> long2ObjectLinkedOpenHashMap = this.f_27604618.get(i);
        new ChunkPos(long2ObjectLinkedOpenHashMap.firstLongKey());
        List<Runnable> list = long2ObjectLinkedOpenHashMap.removeFirst();

        while (this.f_01988547 < f_15873912 && this.f_27604618.get(this.f_01988547).isEmpty()) {
            this.f_01988547++;
        }

        this.f_16504373.addAndGet(list.size());
        return () -> list.forEach(Runnable::run);
    }

    protected void m_18382585() {
        this.f_76991580.set(0);
        this.f_16504373.set(0);
    }

    protected int m_00213819() {
        return this.f_76991580.get();
    }

    protected int m_12584693() {
        return this.f_16504373.get();
    }

    @Override
    public String toString() {
        return this.f_39513950 + " " + this.f_01988547 + "...";
    }
}

