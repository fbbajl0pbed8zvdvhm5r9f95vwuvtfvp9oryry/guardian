package net.minecraft.unmapped;

import java.util.function.BiFunction;
import java.util.function.Function;

public interface C_5045468<F, Mu> extends C_9742686<F, Mu> {
    <A> C_5938125<F, A> m_4686877(A object);

    <A, R> Function<C_5938125<F, A>, C_5938125<F, R>> m_8084757(C_5938125<F, Function<A, R>> c_5938125);

    <A, B, R> BiFunction<C_5938125<F, A>, C_5938125<F, B>, C_5938125<F, R>> m_5317961(C_5938125<F, BiFunction<A, B, R>> c_5938125);

    default <A, R> C_5938125<F, R> m_7248180(Function<A, R> function, C_5938125<F, A> c_5938125) {
        return this.m_8084757(this.m_4686877(function)).apply(c_5938125);
    }

    default <A, B, R> C_5938125<F, R> m_2312658(BiFunction<A, B, R> biFunction, C_5938125<F, A> c_5938125, C_5938125<F, B> c_59381252) {
        return this.m_5317961(this.m_4686877(biFunction)).apply(c_5938125, c_59381252);
    }
}

