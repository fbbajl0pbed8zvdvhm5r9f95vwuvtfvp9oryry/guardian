package net.minecraft.unmapped;

import java.util.Objects;
import java.util.function.Function;

public class C_16692459<F, S> implements C_79245188<Object<S>, F> {
    private final F f_68011275;
    private final S f_58746028;

    public static <F, S> C_16692459<F, S> m_30210734(C_79245188<Object<S>, F> c_79245188) {
        return (C_16692459<F, S>)c_79245188;
    }

    public C_16692459(F object, S object2) {
        this.f_68011275 = object;
        this.f_58746028 = object2;
    }

    public F m_91473050() {
        return this.f_68011275;
    }

    public S m_43755248() {
        return this.f_58746028;
    }

    public C_16692459<S, F> m_45052852() {
        return m_80240729(this.f_58746028, this.f_68011275);
    }

    @Override
    public String toString() {
        return "(" + this.f_68011275 + ", " + this.f_58746028 + ")";
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof C_16692459)) {
            return false;
        }

        C_16692459<?, ?> c_16692459 = (C_16692459<?, ?>)object;
        return Objects.equals(this.f_68011275, c_16692459.f_68011275) && Objects.equals(this.f_58746028, c_16692459.f_58746028);
    }

    @Override
    public int hashCode() {
        return com.google.common.base.Objects.hashCode(this.f_68011275, this.f_58746028);
    }

    public <F2> C_16692459<F2, S> m_27341386(Function<? super F, ? extends F2> function) {
        return (C_16692459<F2, S>)m_80240729(function.apply(this.f_68011275), this.f_58746028);
    }

    public <S2> C_16692459<F, S2> m_12029887(Function<? super S, ? extends S2> function) {
        return (C_16692459<F, S2>)m_80240729(this.f_68011275, function.apply(this.f_58746028));
    }

    public static <F, S> C_16692459<F, S> m_80240729(F object, S object2) {
        return new C_16692459<>(object, object2);
    }

    public static final class C_33740105<S2> implements C_83067201<Object<S2>, S2, Object<S2>>, C_09239106<Object<S2>, Object<S2>> {
        @Override
        public <T, R> C_79245188<Object<S2>, R> m_10360939(Function<? super T, ? extends R> function, C_79245188<Object<S2>, T> c_79245188) {
            return (C_79245188<Object<S2>, R>)C_16692459.m_30210734(c_79245188).m_27341386(function);
        }

        @Override
        public <F, A, B> C_79245188<F, C_79245188<Object<S2>, B>> m_31355264(
            C_43185448<F, ?> c_43185448, Function<A, C_79245188<F, B>> function, C_79245188<Object<S2>, A> c_79245188
        ) {
            C_16692459<A, S2> c_16692459 = C_16692459.m_30210734(c_79245188);
            return c_43185448.m_41991299(
                object -> (C_79245188<Object<S2>, B>)C_16692459.m_80240729(object, c_16692459.f_58746028), function.apply(c_16692459.f_68011275)
            );
        }

        @Override
        public <A> C_79245188<Object<S2>, A> m_39774221(C_79245188<Object<S2>, A> c_79245188) {
            return c_79245188;
        }

        @Override
        public <A> C_79245188<Object<S2>, A> m_78114866(C_79245188<Object<S2>, A> c_79245188) {
            return c_79245188;
        }
    }
}

