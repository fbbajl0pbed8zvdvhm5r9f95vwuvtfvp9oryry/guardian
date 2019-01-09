package net.minecraft.unmapped;

import com.google.common.collect.Queues;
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

    final class C_0574021 implements Runnable {
        private final int f_7328567;
        private final Runnable f_3108506;

        public C_0574021(int i, Runnable runnable) {
            this.f_7328567 = i;
            this.f_3108506 = runnable;
        }

        @Override
        public void run() {
            this.f_3108506.run();
        }

        public int m_3332106() {
            return this.f_7328567;
        }
    }

    final class C_1872888 implements C_3004225<C_3004225.C_0574021, Runnable> {
        private final List<Queue<Runnable>> f_9794665;

        public C_1872888(int i) {
            this.f_9794665 = IntStream.range(0, i).mapToObj(ix -> Queues.newConcurrentLinkedQueue()).collect(Collectors.toList());
        }

        @Nullable
        public Runnable m_8647495() {
            for (Queue<Runnable> queue : this.f_9794665) {
                Runnable runnable = queue.poll();
                if (runnable != null) {
                    return runnable;
                }
            }

            return null;
        }

        public boolean m_0658499(C_3004225.C_0574021 c_0574021) {
            int i = c_0574021.m_3332106();
            this.f_9794665.get(i).add(c_0574021);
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

