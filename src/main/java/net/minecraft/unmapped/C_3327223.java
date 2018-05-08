package net.minecraft.unmapped;

import java.util.Objects;
import java.util.function.Function;

public class C_3327223<F, S> implements C_5938125<Object<S>, F> {
    private final F f_6951496;
    private final S f_1466329;

    public static <F, S> C_3327223<F, S> m_1722972(C_5938125<Object<S>, F> c_5938125) {
        return (C_3327223<F, S>)c_5938125;
    }

    public C_3327223(F object, S object2) {
        this.f_6951496 = object;
        this.f_1466329 = object2;
    }

    public F m_1278000() {
        return this.f_6951496;
    }

    public S m_2074969() {
        return this.f_1466329;
    }

    public C_3327223<S, F> m_6942445() {
        return m_4516495(this.f_1466329, this.f_6951496);
    }

    @Override
    public String toString() {
        return "(" + this.f_6951496 + ", " + this.f_1466329 + ")";
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof C_3327223)) {
            return false;
        }

        C_3327223<?, ?> c_3327223 = (C_3327223<?, ?>)object;
        return Objects.equals(this.f_6951496, c_3327223.f_6951496) && Objects.equals(this.f_1466329, c_3327223.f_1466329);
    }

    @Override
    public int hashCode() {
        return com.google.common.base.Objects.hashCode(this.f_6951496, this.f_1466329);
    }

    public <F2> C_3327223<F2, S> m_6189214(Function<? super F, ? extends F2> function) {
        return (C_3327223<F2, S>)m_4516495(function.apply(this.f_6951496), this.f_1466329);
    }

    public <S2> C_3327223<F, S2> m_2027688(Function<? super S, ? extends S2> function) {
        return (C_3327223<F, S2>)m_4516495(this.f_6951496, function.apply(this.f_1466329));
    }

    public static <F, S> C_3327223<F, S> m_4516495(F object, S object2) {
        return new C_3327223<>(object, object2);
    }

    public static final class C_9653301<S2> implements C_6110476<Object<S2>, S2, Object<S2>>, C_5190407<Object<S2>, Object<S2>> {
        @Override
        public <T, R> C_5938125<Object<S2>, R> map(Function<? super T, ? extends R> function, C_5938125<Object<S2>, T> c_5938125) {
            return (C_5938125<Object<S2>, R>)C_3327223.m_1722972(c_5938125).m_6189214(function);
        }

        @Override
        public <F, A, B> C_5938125<F, C_5938125<Object<S2>, B>> m_9678962(
            C_5045468<F, ?> c_5045468, Function<A, C_5938125<F, B>> function, C_5938125<Object<S2>, A> c_5938125
        ) {
            C_3327223<A, S2> c_3327223 = C_3327223.m_1722972(c_5938125);
            return c_5045468.m_7248180(
                object -> (C_5938125<Object<S2>, B>)C_3327223.m_4516495(object, c_3327223.f_1466329), function.apply(c_3327223.f_6951496)
            );
        }

        @Override
        public <A> C_5938125<Object<S2>, A> m_4131799(C_5938125<Object<S2>, A> c_5938125) {
            return c_5938125;
        }

        @Override
        public <A> C_5938125<Object<S2>, A> m_3317346(C_5938125<Object<S2>, A> c_5938125) {
            return c_5938125;
        }
    }
}

