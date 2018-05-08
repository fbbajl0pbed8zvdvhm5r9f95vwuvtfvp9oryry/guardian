package net.minecraft.util.datafix.optics;

import net.minecraft.unmapped.C_16692459;

public final class Proj2<F, G, G2> implements Lens<C_16692459<F, G>, C_16692459<F, G2>, G, G2> {
    public G m_28115503(C_16692459<F, G> c_16692459) {
        return c_16692459.m_43755248();
    }

    public C_16692459<F, G2> m_62637601(G2 object, C_16692459<F, G> c_16692459) {
        return C_16692459.m_80240729(c_16692459.m_91473050(), object);
    }

    @Override
    public String toString() {
        return "π2";
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof Proj2;
    }
}

