package net.minecraft.unmapped;

import com.google.common.collect.Queues;
import com.mojang.datafixers.util.Pair;
import java.util.Collection;
import java.util.List;
import java.util.Queue;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import javax.annotation.Nullable;

public interface C_3004225<T, F> {
    @Nullable
    F m_8647495();

    boolean m_0658499(T object);

    boolean m_1640009();

    final class C_1872888<T> implements C_3004225<Pair<Integer, T>, T> {
        private final List<Queue<T>> f_9794665;

        public C_1872888(int i) {
            this.f_9794665 = IntStream.range(0, i).mapToObj(ix -> Queues.newConcurrentLinkedQueue()).collect(Collectors.toList());
        }

        @Nullable
        @Override
        public T m_8647495() {
            for (Queue<T> queue : this.f_9794665) {
                T object = queue.poll();
                if (object != null) {
                    return object;
                }
            }

            return null;
        }

        public boolean m_0658499(Pair<Integer, T> pair) {
            int i = pair.getFirst();
            this.f_9794665.get(i).add(pair.getSecond());
            return true;
        }

        @Override
        public boolean m_1640009() {
            return this.f_9794665.stream().allMatch(Collection::isEmpty);
        }
    }

    final class C_5362975<T> implements C_3004225<T, T> {
        private final Queue<T> f_7451299;

        public C_5362975(Queue<T> queue) {
            this.f_7451299 = queue;
        }

        @Nullable
        @Override
        public T m_8647495() {
            return this.f_7451299.poll();
        }

        @Override
        public boolean m_0658499(T object) {
            return this.f_7451299.add(object);
        }

        @Override
        public boolean m_1640009() {
            return this.f_7451299.isEmpty();
        }
    }
}

