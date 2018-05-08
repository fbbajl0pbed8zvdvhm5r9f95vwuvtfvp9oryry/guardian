package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import java.util.Objects;
import java.util.function.IntFunction;
import net.minecraft.util.datafix.optics.Optics;
import net.minecraft.util.datafix.optics.profunctors.AffineP;
import net.minecraft.util.datafix.optics.profunctors.Profunctor;

public final class C_87730211 implements C_00455740 {
    private final C_50967849<?> f_96161284;

    public C_87730211(C_50967849<?> c_50967849) {
        this.f_96161284 = c_50967849;
    }

    @Override
    public int m_85556432() {
        return 0;
    }

    @Override
    public C_97844159 m_32019652(C_97844159 c_97844159) {
        return new C_97844159() {
            @Override
            public C_50967849<?> m_44626138(int i) {
                return C_87730211.this.f_96161284;
            }
        };
    }

    @Override
    public <A, B> C_73660072<A, B> m_03443722(C_73660072<A, B> c_73660072, C_50967849<A> c_50967849, C_50967849<B> c_509678492) {
        if (Objects.equals(this.f_96161284, c_50967849)) {
            return C_97844159.m_46992819(i -> new C_90959896<>(ImmutableSet.of(Profunctor.Mu.f_93862416), Optics.m_22073860()));
        }

        C_77493202<?, ?, A, B> c_77493202 = this.m_57097035(this.f_96161284, c_50967849, c_509678492);
        return C_97844159.m_46992819(i -> new C_90959896<>(c_77493202.m_68525226(), c_77493202.m_36577497()));
    }

    private <T, A, B> C_77493202<T, T, A, B> m_57097035(C_50967849<T> c_50967849, C_50967849<A> c_509678492, C_50967849<B> c_509678493) {
        return new C_77493202<>(
            AffineP.Mu.f_94789734, c_50967849, c_50967849, c_509678492, c_509678493, Optics.m_52381840(C_24124181::m_30981803, (object, object2) -> object2)
        );
    }

    @Override
    public IntFunction<C_14068168<?, ?>> m_75474130(C_97844159 c_97844159, IntFunction<C_14068168<?, ?>> intFunction) {
        return i -> C_14068168.m_19849292(this.f_96161284);
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof C_87730211 && Objects.equals(this.f_96161284, ((C_87730211)object).f_96161284);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_96161284);
    }

    @Override
    public String toString() {
        return "Const[" + this.f_96161284 + "]";
    }

    public abstract static class C_70949897<A> extends C_50967849<A> {
        @Override
        public boolean m_26727293(Object object, boolean bl) {
            return this == object;
        }

        @Override
        public C_00455740 m_13396519() {
            return C_17592268.m_55339833(this);
        }
    }
}

