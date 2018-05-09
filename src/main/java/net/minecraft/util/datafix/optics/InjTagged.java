package net.minecraft.util.datafix.optics;

import java.util.Objects;
import net.minecraft.unmapped.C_2046839;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_6158535;

public final class InjTagged<K, A, B> implements C_2046839<C_3327223<K, ?>, C_3327223<K, ?>, A, B> {
    private final K f_9774715;

    public InjTagged(K object) {
        this.f_9774715 = object;
    }

    public C_6158535<C_3327223<K, ?>, A> m_3210407(C_3327223<K, ?> c_3327223) {
        return Objects.equals(this.f_9774715, c_3327223.m_1278000()) ? C_6158535.m_8444405((A)c_3327223.m_2074969()) : C_6158535.m_2008699(c_3327223);
    }

    public C_3327223<K, ?> m_8354018(B object) {
        return C_3327223.m_4516495(this.f_9774715, object);
    }

    @Override
    public String toString() {
        return "inj[" + this.f_9774715 + "]";
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof InjTagged && Objects.equals(((InjTagged)object).f_9774715, this.f_9774715);
    }
}

