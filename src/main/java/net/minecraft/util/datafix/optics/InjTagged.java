package net.minecraft.util.datafix.optics;

import java.util.Objects;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_24124181;
import net.minecraft.unmapped.C_82747669;

public final class InjTagged<K, A, B> implements C_82747669<C_16692459<K, ?>, C_16692459<K, ?>, A, B> {
    private final K f_80023784;

    public InjTagged(K object) {
        this.f_80023784 = object;
    }

    public C_24124181<C_16692459<K, ?>, A> m_89667804(C_16692459<K, ?> c_16692459) {
        return Objects.equals(this.f_80023784, c_16692459.m_91473050()) ? C_24124181.m_35805582((A)c_16692459.m_43755248()) : C_24124181.m_30981803(c_16692459);
    }

    public C_16692459<K, ?> m_10391154(B object) {
        return C_16692459.m_80240729(this.f_80023784, object);
    }

    @Override
    public String toString() {
        return "inj[" + this.f_80023784 + "]";
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof InjTagged && Objects.equals(((InjTagged)object).f_80023784, this.f_80023784);
    }
}

