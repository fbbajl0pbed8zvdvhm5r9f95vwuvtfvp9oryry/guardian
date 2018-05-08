package net.minecraft.unmapped;

import java.util.function.Function;

public interface C_09239106<T, Mu> extends C_53536894<T, Mu> {
    static <F, Mu> C_09239106<F, Mu> m_18756520(C_79245188<Mu, F> c_79245188) {
        return (C_09239106<F, Mu>)c_79245188;
    }

    <F, A, B> C_79245188<F, C_79245188<T, B>> m_31355264(C_43185448<F, ?> c_43185448, Function<A, C_79245188<F, B>> function, C_79245188<T, A> c_79245188);
}

