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

public class C_14553362<T> {
    public static final int f_15873912 = C_60332046.f_58123094 + 2;
    private final List<Long2ObjectLinkedOpenHashMap<List<Optional<T>>>> f_27604618 = IntStream.range(0, f_15873912)
        .mapToObj(ix -> new Long2ObjectLinkedOpenHashMap())
        .collect(Collectors.toList());
    private volatile int f_01988547 = f_15873912;
    private final String f_39513950;
    private final LongSet f_39081516 = new LongOpenHashSet();
    private final int f_78807296;

    public C_14553362(String string, int i) {
        this.f_39513950 = string;
        this.f_78807296 = i;
    }

    protected void m_88488027(int i, ChunkPos chunkPos, int j) {
        if (i < f_15873912) {
            Long2ObjectLinkedOpenHashMap<List<Optional<T>>> long2ObjectLinkedOpenHashMap = this.f_27604618.get(i);
            List<Optional<T>> list = long2ObjectLinkedOpenHashMap.remove(chunkPos.toLong());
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

    protected void m_39969797(Optional<T> optional, long l, int i) {
        this.f_27604618.get(i).computeIfAbsent(l, lx -> Lists.newArrayList()).add(optional);
        this.f_01988547 = Math.min(this.f_01988547, i);
    }

    protected void m_16849198(long l, boolean bl) {
        for (Long2ObjectLinkedOpenHashMap<List<Optional<T>>> long2ObjectLinkedOpenHashMap : this.f_27604618) {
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

        while (this.f_01988547 < f_15873912 && this.f_27604618.get(this.f_01988547).isEmpty()) {
            this.f_01988547++;
        }

        this.f_39081516.remove(l);
    }

    private Runnable m_37809689(long l) {
        return () -> this.f_39081516.add(l);
    }

    @Nullable
    public Stream<Either<T, Runnable>> m_48736842() {
        if (this.f_39081516.size() >= this.f_78807296) {
            return null;
        }

        if (this.f_01988547 >= f_15873912) {
            return null;
        }

        int i = this.f_01988547;
        Long2ObjectLinkedOpenHashMap<List<Optional<T>>> long2ObjectLinkedOpenHashMap = this.f_27604618.get(i);
        long l = long2ObjectLinkedOpenHashMap.firstLongKey();
        List<Optional<T>> list = long2ObjectLinkedOpenHashMap.removeFirst();

        while (this.f_01988547 < f_15873912 && this.f_27604618.get(this.f_01988547).isEmpty()) {
            this.f_01988547++;
        }

        return list.stream().map(optional -> optional.map(Either::left).orElseGet(() -> Either.right(this.m_37809689(l))));
    }

    @Override
    public String toString() {
        return this.f_39513950 + " " + this.f_01988547 + "...";
    }

    @VisibleForTesting
    LongSet m_30586856() {
        return new LongOpenHashSet(this.f_39081516);
    }
}

