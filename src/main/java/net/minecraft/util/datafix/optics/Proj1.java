package net.minecraft.util.datafix.optics;

import net.minecraft.unmapped.C_16692459;

public final class Proj1<F, G, F2> implements Lens<C_16692459<F, G>, C_16692459<F2, G>, F, F2> {
    public F m_21186816(C_16692459<F, G> c_16692459) {
        return c_16692459.m_91473050();
    }

    public C_16692459<F2, G> m_22205365(F2 object, C_16692459<F, G> c_16692459) {
        return C_16692459.m_80240729(object, c_16692459.m_43755248());
    }

    @Override
    public String toString() {
        return "π1";
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof Proj1;
    }
}

