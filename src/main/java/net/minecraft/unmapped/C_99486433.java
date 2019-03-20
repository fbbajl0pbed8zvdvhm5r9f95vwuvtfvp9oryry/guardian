package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

public class C_99486433<U> {
    private final List<C_99486433<U>.C_32533132<? extends U>> f_43748440 = Lists.newArrayList();
    private final Random f_79724996;

    public C_99486433() {
        this(new Random());
    }

    public C_99486433(Random random) {
        this.f_79724996 = random;
    }

    public void m_76277077(U object, int i) {
        this.f_43748440.add(new C_99486433.C_32533132<>(object, i));
    }

    public void m_11746656() {
        this.f_43748440.forEach(c_32533132 -> c_32533132.m_54223554(this.f_79724996.nextFloat()));
        this.f_43748440.sort(Comparator.comparingDouble(C_99486433.C_32533132::m_62205364));
    }

    public Stream<? extends U> m_38628687() {
        return this.f_43748440.stream().map(C_99486433.C_32533132::m_16550306);
    }

    @Override
    public String toString() {
        return "WeightedList[" + this.f_43748440 + "]";
    }

    class C_32533132<T> {
        private final T f_71977575;
        private final int f_23209541;
        private double f_29743385;

        private C_32533132(T object, int i) {
            this.f_23209541 = i;
            this.f_71977575 = object;
        }

        public double m_62205364() {
            return this.f_29743385;
        }

        public void m_54223554(float f) {
            this.f_29743385 = -Math.pow(f, 1.0F / this.f_23209541);
        }

        public T m_16550306() {
            return this.f_71977575;
        }

        @Override
        public String toString() {
            return "" + this.f_23209541 + ":" + this.f_71977575;
        }
    }
}

