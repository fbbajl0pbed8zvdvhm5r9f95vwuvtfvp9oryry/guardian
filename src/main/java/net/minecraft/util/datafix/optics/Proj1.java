package net.minecraft.util.datafix.optics;

import net.minecraft.unmapped.C_3327223;

public final class Proj1<F, G, F2> implements Lens<C_3327223<F, G>, C_3327223<F2, G>, F, F2> {
    public F view(C_3327223<F, G> c_3327223) {
        return c_3327223.m_1278000();
    }

    public C_3327223<F2, G> update(F2 object, C_3327223<F, G> c_3327223) {
        return C_3327223.m_4516495(object, c_3327223.m_2074969());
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

