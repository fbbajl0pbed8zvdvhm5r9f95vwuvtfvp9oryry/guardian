package net.minecraft.unmapped;

import java.util.function.BiFunction;
import java.util.function.Function;

public final class C_4343832<A> implements C_5938125<Object, A> {
    protected final A f_1633062;

    C_4343832(A object) {
        this.f_1633062 = object;
    }

    public static <A> A m_1011137(C_5938125<Object, A> c_5938125) {
        return ((C_4343832)c_5938125).f_1633062;
    }

    public static <A> C_4343832<A> m_2901792(A object) {
        return new C_4343832<>(object);
    }

    public enum C_9813972 implements C_5045468<Object, Object>, C_9742686<Object, Object> {
        f_1966991;

        @Override
        public <T, R> C_5938125<Object, R> m_7741184(Function<? super T, ? extends R> function, C_5938125<Object, T> c_5938125) {
            C_4343832<T> c_4343832 = (C_4343832<T>)c_5938125;
            return new C_4343832<>(function.apply(c_4343832.f_1633062));
        }

        @Override
        public <A> C_5938125<Object, A> m_4686877(A object) {
            return C_4343832.m_2901792(object);
        }

        @Override
        public <A, R> Function<C_5938125<Object, A>, C_5938125<Object, R>> m_8084757(C_5938125<Object, Function<A, R>> c_5938125) {
            return c_59381252 -> C_4343832.m_2901792(C_4343832.<Function<A, R>>m_1011137(c_5938125).apply(C_4343832.m_1011137(c_59381252)));
        }

        @Override
        public <A, B, R> BiFunction<C_5938125<Object, A>, C_5938125<Object, B>, C_5938125<Object, R>> m_5317961(
            C_5938125<Object, BiFunction<A, B, R>> c_5938125
        ) {
            return (c_59381252, c_59381253) -> C_4343832.m_2901792(
                C_4343832.<BiFunction<A, B, R>>m_1011137(c_5938125).apply(C_4343832.m_1011137(c_59381252), C_4343832.m_1011137(c_59381253))
            );
        }
    }
}

