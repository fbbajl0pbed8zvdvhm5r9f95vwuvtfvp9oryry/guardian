package net.minecraft.unmapped;

import java.util.BitSet;
import java.util.Objects;
import org.apache.commons.lang3.ObjectUtils;

public final class C_14068168<A, B> {
    protected final C_78771397<A, B> f_16769381;
    protected final BitSet f_98367337;

    public C_14068168(C_78771397<A, B> c_78771397, BitSet bitSet) {
        this.f_16769381 = c_78771397;
        this.f_98367337 = bitSet;
    }

    public static <A, B> C_14068168<A, B> m_93682829(C_78771397<A, B> c_78771397, BitSet bitSet) {
        return new C_14068168<>(c_78771397, bitSet);
    }

    public static <A> C_14068168<A, A> m_19849292(C_50967849<A> c_50967849) {
        return new C_14068168<>(C_78771397.m_39388608(c_50967849), new BitSet());
    }

    public <C> C_14068168<C, B> m_99819015(C_14068168<C, A> c_14068168) {
        BitSet bitSet;
        if (this.f_16769381.m_18281443() instanceof C_38778525.C_10384424 && c_14068168.f_16769381.m_18281443() instanceof C_38778525.C_10384424) {
            bitSet = ObjectUtils.clone(this.f_98367337);
            bitSet.or(c_14068168.f_98367337);
        } else {
            bitSet = this.f_98367337;
        }

        return m_93682829(this.f_16769381.m_07623733(c_14068168.f_16769381), bitSet);
    }

    public BitSet m_24310443() {
        return this.f_98367337;
    }

    public C_78771397<A, B> m_17381176() {
        return this.f_16769381;
    }

    @Override
    public String toString() {
        return "RR[" + this.f_16769381 + "]";
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            C_14068168<?, ?> c_14068168 = (C_14068168<?, ?>)object;
            return Objects.equals(this.f_16769381, c_14068168.f_16769381);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_16769381);
    }
}

