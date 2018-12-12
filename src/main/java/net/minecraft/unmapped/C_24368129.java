package net.minecraft.unmapped;

import com.google.common.collect.Queues;
import com.mojang.datafixers.util.Pair;
import java.util.Collection;
import java.util.List;
import java.util.Queue;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import javax.annotation.Nullable;

public interface C_24368129<T, F> {
    @Nullable
    F m_22700430();

    boolean m_38539340(T object);

    boolean m_32080558();

    final class C_59531186<T> implements C_24368129<Pair<Integer, T>, T> {
        private final List<Queue<T>> f_98251000;

        public C_59531186(int i) {
            this.f_98251000 = IntStream.range(0, i).mapToObj(ix -> Queues.newConcurrentLinkedQueue()).collect(Collectors.toList());
        }

        @Nullable
        @Override
        public T m_22700430() {
            for (Queue<T> queue : this.f_98251000) {
                T object = queue.poll();
                if (object != null) {
                    return object;
                }
            }

            return null;
        }

        public boolean m_12651202(Pair<Integer, T> pair) {
            int i = pair.getFirst();
            this.f_98251000.get(i).add(pair.getSecond());
            return true;
        }

        @Override
        public boolean m_32080558() {
            return this.f_98251000.stream().allMatch(Collection::isEmpty);
        }
    }

    final class C_64022545<T> implements C_24368129<T, T> {
        private final Queue<T> f_62716646;

        public C_64022545(Queue<T> queue) {
            this.f_62716646 = queue;
        }

        @Nullable
        @Override
        public T m_22700430() {
            return this.f_62716646.poll();
        }

        @Override
        public boolean m_38539340(T object) {
            return this.f_62716646.add(object);
        }

        @Override
        public boolean m_32080558() {
            return this.f_62716646.isEmpty();
        }
    }
}

