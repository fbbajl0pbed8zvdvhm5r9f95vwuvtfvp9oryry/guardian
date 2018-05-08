package net.minecraft.unmapped;

import java.util.function.Function;

public interface C_83067201<T, C, Mu> extends C_53536894<T, Mu>, C_09239106<T, Mu> {
    static <F, C, Mu> C_83067201<F, C, Mu> m_43197859(C_79245188<Mu, F> c_79245188) {
        return (C_83067201<F, C, Mu>)c_79245188;
    }

    <A> C_79245188<Object<C>, A> m_39774221(C_79245188<T, A> c_79245188);

    <A> C_79245188<T, A> m_78114866(C_79245188<Object<C>, A> c_79245188);

    @Override
    default <F, A, B> C_79245188<F, C_79245188<T, B>> m_31355264(
        C_43185448<F, ?> c_43185448, Function<A, C_79245188<F, B>> function, C_79245188<T, A> c_79245188
    ) {
        return c_43185448.m_10360939(
            this::m_78114866, new C_16692459.C_33740105<C>().m_31355264(c_43185448, (Function<A, C_79245188<F, A>>)function, this.m_39774221(c_79245188))
        );
    }
}

