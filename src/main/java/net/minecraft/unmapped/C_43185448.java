package net.minecraft.unmapped;

import java.util.function.BiFunction;
import java.util.function.Function;

public interface C_43185448<F, Mu> extends C_53536894<F, Mu> {
    <A> C_79245188<F, A> m_51558230(A object);

    <A, R> Function<C_79245188<F, A>, C_79245188<F, R>> m_28138684(C_79245188<F, Function<A, R>> c_79245188);

    <A, B, R> BiFunction<C_79245188<F, A>, C_79245188<F, B>, C_79245188<F, R>> m_05262977(C_79245188<F, BiFunction<A, B, R>> c_79245188);

    default <A, R> C_79245188<F, R> m_41991299(Function<A, R> function, C_79245188<F, A> c_79245188) {
        return this.m_28138684(this.m_51558230(function)).apply(c_79245188);
    }

    default <A, B, R> C_79245188<F, R> m_22460525(BiFunction<A, B, R> biFunction, C_79245188<F, A> c_79245188, C_79245188<F, B> c_792451882) {
        return this.m_05262977(this.m_51558230(biFunction)).apply(c_79245188, c_792451882);
    }
}

