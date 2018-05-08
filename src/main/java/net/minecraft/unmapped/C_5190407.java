package net.minecraft.unmapped;

import java.util.function.Function;

public interface C_5190407<T, Mu> extends C_9742686<T, Mu> {
    static <F, Mu> C_5190407<F, Mu> m_4359630(C_5938125<Mu, F> c_5938125) {
        return (C_5190407<F, Mu>)c_5938125;
    }

    <F, A, B> C_5938125<F, C_5938125<T, B>> m_9678962(C_5045468<F, ?> c_5045468, Function<A, C_5938125<F, B>> function, C_5938125<T, A> c_5938125);
}

