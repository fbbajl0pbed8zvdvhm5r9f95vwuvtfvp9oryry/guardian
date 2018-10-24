package net.minecraft.unmapped;

import java.util.Objects;

final class C_1583565<T> implements Comparable<C_1583565<?>> {
    private final C_0971125<T> f_2101017;
    private final int f_5634084;
    private final T f_9660858;
    private final long f_4779798;

    C_1583565(C_0971125<T> c_0971125, int i, T object, long l) {
        this.f_2101017 = c_0971125;
        this.f_5634084 = i;
        this.f_9660858 = object;
        this.f_4779798 = l;
    }

    public int compareTo(C_1583565<?> c_1583565) {
        int i = Integer.compare(this.f_5634084, c_1583565.f_5634084);
        if (i != 0) {
            return i;
        }

        int j = Integer.compare(System.identityHashCode(this.f_2101017), System.identityHashCode(c_1583565.f_2101017));
        return j != 0 ? j : this.f_2101017.m_3305697().compare(this.f_9660858, (T)c_1583565.f_9660858);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof C_1583565)) {
            return false;
        }

        C_1583565<?> c_1583565 = (C_1583565<?>)object;
        return this.f_5634084 == c_1583565.f_5634084
            && Objects.equals(this.f_2101017, c_1583565.f_2101017)
            && Objects.equals(this.f_9660858, c_1583565.f_9660858);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_2101017, this.f_5634084, this.f_9660858);
    }

    @Override
    public String toString() {
        return "Ticket[" + this.f_2101017 + " " + this.f_5634084 + " (" + this.f_9660858 + ")] at " + this.f_4779798;
    }

    public C_0971125<T> m_4867989() {
        return this.f_2101017;
    }

    public int m_1084080() {
        return this.f_5634084;
    }

    public long m_3622139() {
        return this.f_4779798;
    }

    public C_1583565<T> m_4202420(int i) {
        return new C_1583565<>(this.f_2101017, i, this.f_9660858, this.f_4779798);
    }
}

