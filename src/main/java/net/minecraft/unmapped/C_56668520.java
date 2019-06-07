package net.minecraft.unmapped;

import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;

public final class C_56668520 implements C_32694969 {
    private final long f_87087798;

    private C_56668520(long l) {
        this.f_87087798 = l;
    }

    public long m_45096073() {
        return this.f_87087798;
    }

    @Override
    public <T> T m_66868116(DynamicOps<T> dynamicOps) {
        return dynamicOps.createLong(this.f_87087798);
    }

    public static C_56668520 m_09774749(Dynamic<?> dynamic) {
        return new C_56668520(dynamic.asNumber(0).longValue());
    }

    public static C_56668520 m_03540289(long l) {
        return new C_56668520(l);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            C_56668520 c_56668520 = (C_56668520)object;
            return this.f_87087798 == c_56668520.f_87087798;
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Long.hashCode(this.f_87087798);
    }

    @Override
    public String toString() {
        return Long.toString(this.f_87087798);
    }
}

