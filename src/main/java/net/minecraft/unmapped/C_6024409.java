package net.minecraft.unmapped;

import java.util.BitSet;
import java.util.Objects;
import org.apache.commons.lang3.ObjectUtils;

public final class C_6024409<A, B> {
    protected final C_2344460<A, B> f_5147441;
    protected final BitSet f_9358021;

    public C_6024409(C_2344460<A, B> c_2344460, BitSet bitSet) {
        this.f_5147441 = c_2344460;
        this.f_9358021 = bitSet;
    }

    public static <A, B> C_6024409<A, B> m_3473324(C_2344460<A, B> c_2344460, BitSet bitSet) {
        return new C_6024409<>(c_2344460, bitSet);
    }

    public static <A> C_6024409<A, A> m_9107684(C_9475358<A> c_9475358) {
        return new C_6024409<>(C_2344460.m_0056011(c_9475358), new BitSet());
    }

    public <C> C_6024409<C, B> m_2705785(C_6024409<C, A> c_6024409) {
        BitSet bitSet;
        if (this.f_5147441.m_5056772() instanceof C_9978253.C_5636018 && c_6024409.f_5147441.m_5056772() instanceof C_9978253.C_5636018) {
            bitSet = ObjectUtils.clone(this.f_9358021);
            bitSet.or(c_6024409.f_9358021);
        } else {
            bitSet = this.f_9358021;
        }

        return m_3473324(this.f_5147441.m_1025983(c_6024409.f_5147441), bitSet);
    }

    public BitSet m_9722118() {
        return this.f_9358021;
    }

    public C_2344460<A, B> m_3758623() {
        return this.f_5147441;
    }

    @Override
    public String toString() {
        return "RR[" + this.f_5147441 + "]";
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            C_6024409<?, ?> c_6024409 = (C_6024409<?, ?>)object;
            return Objects.equals(this.f_5147441, c_6024409.f_5147441);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_5147441);
    }
}

