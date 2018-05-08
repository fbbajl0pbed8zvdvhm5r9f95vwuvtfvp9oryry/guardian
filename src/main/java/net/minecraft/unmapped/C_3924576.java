package net.minecraft.unmapped;

import java.util.function.Function;

public interface C_3924576<T, C, Mu> extends C_9742686<T, Mu>, C_5190407<T, Mu> {
    static <F, C, Mu> C_3924576<F, C, Mu> m_3729545(C_5938125<Mu, F> c_5938125) {
        return (C_3924576<F, C, Mu>)c_5938125;
    }

    <A> C_5938125<Object<C>, A> m_6993575(C_5938125<T, A> c_5938125);

    <A> C_5938125<T, A> m_6862443(C_5938125<Object<C>, A> c_5938125);

    @Override
    default <F, A, B> C_5938125<F, C_5938125<T, B>> m_9678962(C_5045468<F, ?> c_5045468, Function<A, C_5938125<F, B>> function, C_5938125<T, A> c_5938125) {
        return c_5045468.map(
            this::m_6862443, new C_6158535.C_4996989<C>().m_9678962(c_5045468, (Function<A, C_5938125<F, A>>)function, this.m_6993575(c_5938125))
        );
    }
}

