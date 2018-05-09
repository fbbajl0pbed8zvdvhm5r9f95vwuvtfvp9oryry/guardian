package net.minecraft.util.datafix.optics;

import net.minecraft.unmapped.C_2046839;
import net.minecraft.unmapped.C_6158535;

public final class Inj1<F, G, F2> implements C_2046839<C_6158535<F, G>, C_6158535<F2, G>, F, F2> {
    public C_6158535<C_6158535<F2, G>, F> m_3210407(C_6158535<F, G> c_6158535) {
        return c_6158535.m_5023407(C_6158535::m_8444405, object -> C_6158535.m_2008699(C_6158535.m_8444405((G)object)));
    }

    public C_6158535<F2, G> m_8354018(F2 object) {
        return C_6158535.m_2008699(object);
    }

    @Override
    public String toString() {
        return "inj1";
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof Inj1;
    }
}

