package net.minecraft.unmapped;

import java.util.function.Function;

public interface C_6110476<T, C, Mu> extends C_9742686<T, Mu>, C_5190407<T, Mu> {
    <A> C_5938125<Object<C>, A> m_4131799(C_5938125<T, A> c_5938125);

    <A> C_5938125<T, A> m_3317346(C_5938125<Object<C>, A> c_5938125);

    @Override
    default <F, A, B> C_5938125<F, C_5938125<T, B>> m_9678962(C_5045468<F, ?> c_5045468, Function<A, C_5938125<F, B>> function, C_5938125<T, A> c_5938125) {
        return c_5045468.m_7741184(
            this::m_3317346, new C_3327223.C_9653301<C>().m_9678962(c_5045468, (Function<A, C_5938125<F, A>>)function, this.m_4131799(c_5938125))
        );
    }
}

