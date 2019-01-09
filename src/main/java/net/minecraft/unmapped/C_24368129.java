package net.minecraft.unmapped;

import com.google.common.collect.Queues;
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

    final class C_51074559 implements Runnable {
        private final int f_27681770;
        private final Runnable f_85375416;

        public C_51074559(int i, Runnable runnable) {
            this.f_27681770 = i;
            this.f_85375416 = runnable;
        }

        @Override
        public void run() {
            this.f_85375416.run();
        }

        public int m_50038651() {
            return this.f_27681770;
        }
    }

    final class C_59531186 implements C_24368129<C_24368129.C_51074559, Runnable> {
        private final List<Queue<Runnable>> f_98251000;

        public C_59531186(int i) {
            this.f_98251000 = IntStream.range(0, i).mapToObj(ix -> Queues.newConcurrentLinkedQueue()).collect(Collectors.toList());
        }

        @Nullable
        public Runnable m_99085921() {
            for (Queue<Runnable> queue : this.f_98251000) {
                Runnable runnable = queue.poll();
                if (runnable != null) {
                    return runnable;
                }
            }

            return null;
        }

        public boolean m_12651202(C_24368129.C_51074559 c_51074559) {
            int i = c_51074559.m_50038651();
            this.f_98251000.get(i).add(c_51074559);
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

