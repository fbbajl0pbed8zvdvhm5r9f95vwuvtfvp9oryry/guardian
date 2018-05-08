package net.minecraft.util.datafix.optics;

import net.minecraft.unmapped.C_3327223;

public final class Proj2<F, G, G2> implements Lens<C_3327223<F, G>, C_3327223<F, G2>, G, G2> {
    public G view(C_3327223<F, G> c_3327223) {
        return c_3327223.m_2074969();
    }

    public C_3327223<F, G2> update(G2 object, C_3327223<F, G> c_3327223) {
        return C_3327223.m_4516495(c_3327223.m_1278000(), object);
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

