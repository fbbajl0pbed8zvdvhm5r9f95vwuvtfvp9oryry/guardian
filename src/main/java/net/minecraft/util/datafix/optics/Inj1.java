package net.minecraft.util.datafix.optics;

import net.minecraft.unmapped.C_24124181;
import net.minecraft.unmapped.C_82747669;

public final class Inj1<F, G, F2> implements C_82747669<C_24124181<F, G>, C_24124181<F2, G>, F, F2> {
    public C_24124181<C_24124181<F2, G>, F> m_79952081(C_24124181<F, G> c_24124181) {
        return c_24124181.m_85412209(C_24124181::m_35805582, object -> C_24124181.m_30981803(C_24124181.m_35805582((G)object)));
    }

    public C_24124181<F2, G> m_09238856(F2 object) {
        return C_24124181.m_30981803(object);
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

