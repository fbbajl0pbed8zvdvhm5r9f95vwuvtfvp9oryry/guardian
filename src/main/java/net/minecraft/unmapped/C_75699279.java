package net.minecraft.unmapped;

import java.util.Objects;

final class C_75699279<T> implements Comparable<C_75699279<?>> {
    private final C_61669465<T> f_59471998;
    private final int f_52832669;
    private final T f_64233055;
    private final long f_26080083;

    C_75699279(C_61669465<T> c_61669465, int i, T object, long l) {
        this.f_59471998 = c_61669465;
        this.f_52832669 = i;
        this.f_64233055 = object;
        this.f_26080083 = l;
    }

    public int compareTo(C_75699279<?> c_75699279) {
        int i = Integer.compare(this.f_52832669, c_75699279.f_52832669);
        if (i != 0) {
            return i;
        }

        int j = Integer.compare(System.identityHashCode(this.f_59471998), System.identityHashCode(c_75699279.f_59471998));
        return j != 0 ? j : this.f_59471998.m_54387001().compare(this.f_64233055, (T)c_75699279.f_64233055);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof C_75699279)) {
            return false;
        }

        C_75699279<?> c_75699279 = (C_75699279<?>)object;
        return this.f_52832669 == c_75699279.f_52832669
            && Objects.equals(this.f_59471998, c_75699279.f_59471998)
            && Objects.equals(this.f_64233055, c_75699279.f_64233055);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_59471998, this.f_52832669, this.f_64233055);
    }

    @Override
    public String toString() {
        return "Ticket[" + this.f_59471998 + " " + this.f_52832669 + " (" + this.f_64233055 + ")] at " + this.f_26080083;
    }

    public C_61669465<T> m_27494594() {
        return this.f_59471998;
    }

    public int m_19481268() {
        return this.f_52832669;
    }

    public long m_38072331() {
        return this.f_26080083;
    }

    public C_75699279<T> m_99293672(int i) {
        return new C_75699279<>(this.f_59471998, i, this.f_64233055, this.f_26080083);
    }
}

