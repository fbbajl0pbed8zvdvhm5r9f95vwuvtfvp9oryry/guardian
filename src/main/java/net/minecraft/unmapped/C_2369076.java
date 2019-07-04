package net.minecraft.unmapped;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Either;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.util.math.ChunkPos;

public class C_2369076<T> {
    public static final int f_9708739 = C_6792903.f_6981430 + 2;
    private final List<Long2ObjectLinkedOpenHashMap<List<Optional<T>>>> f_0360171 = IntStream.range(0, f_9708739)
        .mapToObj(ix -> new Long2ObjectLinkedOpenHashMap())
        .collect(Collectors.toList());
    private volatile int f_6137017 = f_9708739;
    private final String f_3535468;
    private final LongSet f_6745198 = new LongOpenHashSet();
    private final int f_4883008;

    public C_2369076(String string, int i) {
        this.f_3535468 = string;
        this.f_4883008 = i;
    }

    protected void m_9530975(int i, ChunkPos chunkPos, int j) {
        if (i < f_9708739) {
            Long2ObjectLinkedOpenHashMap<List<Optional<T>>> long2ObjectLinkedOpenHashMap = this.f_0360171.get(i);
            List<Optional<T>> list = long2ObjectLinkedOpenHashMap.remove(chunkPos.toLong());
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

    protected void m_5376406(Optional<T> optional, long l, int i) {
        this.f_0360171.get(i).computeIfAbsent(l, lx -> Lists.newArrayList()).add(optional);
        this.f_6137017 = Math.min(this.f_6137017, i);
    }

    protected void m_0899361(long l, boolean bl) {
        for (Long2ObjectLinkedOpenHashMap<List<Optional<T>>> long2ObjectLinkedOpenHashMap : this.f_0360171) {
            List<Optional<T>> list = long2ObjectLinkedOpenHashMap.get(l);
            if (list != null) {
                if (bl) {
                    list.clear();
                } else {
                    list.removeIf(optional -> !optional.isPresent());
                }

                if (list.isEmpty()) {
                    long2ObjectLinkedOpenHashMap.remove(l);
                }
            }
        }

        while (this.f_6137017 < f_9708739 && this.f_0360171.get(this.f_6137017).isEmpty()) {
            this.f_6137017++;
        }

        this.f_6745198.remove(l);
    }

    private Runnable m_3717729(long l) {
        return () -> this.f_6745198.add(l);
    }

    @Nullable
    public Stream<Either<T, Runnable>> m_9224220() {
        if (this.f_6745198.size() >= this.f_4883008) {
            return null;
        }

        if (this.f_6137017 >= f_9708739) {
            return null;
        }

        int i = this.f_6137017;
        Long2ObjectLinkedOpenHashMap<List<Optional<T>>> long2ObjectLinkedOpenHashMap = this.f_0360171.get(i);
        long l = long2ObjectLinkedOpenHashMap.firstLongKey();
        List<Optional<T>> list = long2ObjectLinkedOpenHashMap.removeFirst();

        while (this.f_6137017 < f_9708739 && this.f_0360171.get(this.f_6137017).isEmpty()) {
            this.f_6137017++;
        }

        return list.stream().map(optional -> optional.map(Either::left).orElseGet(() -> Either.right(this.m_3717729(l))));
    }

    @Override
    public String toString() {
        return this.f_3535468 + " " + this.f_6137017 + "...";
    }

    @VisibleForTesting
    LongSet m_6498012() {
        return new LongOpenHashSet(this.f_6745198);
    }
}

