package net.minecraft.util.datafix.optics;

import net.minecraft.unmapped.C_24124181;
import net.minecraft.unmapped.C_82747669;

public final class Inj2<F, G, G2> implements C_82747669<C_24124181<F, G>, C_24124181<F, G2>, G, G2> {
    public C_24124181<C_24124181<F, G2>, G> m_73974775(C_24124181<F, G> c_24124181) {
        return c_24124181.m_85412209(object -> C_24124181.m_30981803(C_24124181.m_30981803((F)object)), C_24124181::m_35805582);
    }

    public C_24124181<F, G2> m_11198886(G2 object) {
        return C_24124181.m_35805582(object);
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

