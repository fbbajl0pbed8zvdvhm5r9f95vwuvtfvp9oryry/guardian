package net.minecraft.util.datafix.optics;

import net.minecraft.unmapped.C_2046839;
import net.minecraft.unmapped.C_6158535;

public final class Inj2<F, G, G2> implements C_2046839<C_6158535<F, G>, C_6158535<F, G2>, G, G2> {
    public C_6158535<C_6158535<F, G2>, G> m_3210407(C_6158535<F, G> c_6158535) {
        return c_6158535.m_5023407(object -> C_6158535.m_2008699(C_6158535.m_2008699((F)object)), C_6158535::m_8444405);
    }

    public C_6158535<F, G2> m_8354018(G2 object) {
        return C_6158535.m_8444405(object);
    }

    @Override
    public String toString() {
        return "inj2";
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof Inj2;
    }
}

