package net.minecraft.unmapped;

import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;

public final class C_9463392 implements C_1106167 {
    private final long f_0683818;

    private C_9463392(long l) {
        this.f_0683818 = l;
    }

    public long m_1237344() {
        return this.f_0683818;
    }

    @Override
    public <T> T m_0868415(DynamicOps<T> dynamicOps) {
        return dynamicOps.createLong(this.f_0683818);
    }

    public static C_9463392 m_8750841(Dynamic<?> dynamic) {
        return new C_9463392(dynamic.asNumber(0).longValue());
    }

    public static C_9463392 m_4013442(long l) {
        return new C_9463392(l);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            C_9463392 c_9463392 = (C_9463392)object;
            return this.f_0683818 == c_9463392.f_0683818;
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Long.hashCode(this.f_0683818);
    }

    @Override
    public String toString() {
        return Long.toString(this.f_0683818);
    }
}

