package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

public class C_1648449<U> {
    private final List<C_1648449<U>.C_8794941<? extends U>> f_7752511 = Lists.newArrayList();
    private final Random f_9666169;

    public C_1648449() {
        this(new Random());
    }

    public C_1648449(Random random) {
        this.f_9666169 = random;
    }

    public void m_9006100(U object, int i) {
        this.f_7752511.add(new C_1648449.C_8794941<>(object, i));
    }

    public void m_8434635() {
        this.f_7752511.forEach(c_8794941 -> c_8794941.m_3451561(this.f_9666169.nextFloat()));
        this.f_7752511.sort(Comparator.comparingDouble(C_1648449.C_8794941::m_3649205));
    }

    public Stream<? extends U> m_7673117() {
        return this.f_7752511.stream().map(C_1648449.C_8794941::m_9884904);
    }

    @Override
    public String toString() {
        return "WeightedList[" + this.f_7752511 + "]";
    }

    class C_8794941<T> {
        private final T f_9608031;
        private final int f_3580187;
        private double f_9724347;

        private C_8794941(T object, int i) {
            this.f_3580187 = i;
            this.f_9608031 = object;
        }

        public double m_3649205() {
            return this.f_9724347;
        }

        public void m_3451561(float f) {
            this.f_9724347 = -Math.pow(f, 1.0F / this.f_3580187);
        }

        public T m_9884904() {
            return this.f_9608031;
        }

        @Override
        public String toString() {
            return "" + this.f_3580187 + ":" + this.f_9608031;
        }
    }
}

