package net.minecraft.util.datafix.optics;

import java.util.Objects;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_6158535;

public final class InjTagged<K, A, B> implements Prism<C_3327223<K, ?>, C_3327223<K, ?>, A, B> {
    private final K key;

    public InjTagged(K object) {
        this.key = object;
    }

    public C_6158535<C_3327223<K, ?>, A> match(C_3327223<K, ?> c_3327223) {
        return Objects.equals(this.key, c_3327223.m_1278000()) ? C_6158535.m_8444405((A)c_3327223.m_2074969()) : C_6158535.m_2008699(c_3327223);
    }

    public C_3327223<K, ?> build(B object) {
        return C_3327223.m_4516495(this.key, object);
    }

    @Override
    public String toString() {
        return "inj[" + this.key + "]";
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof InjTagged && Objects.equals(((InjTagged)object).key, this.key);
    }
}

