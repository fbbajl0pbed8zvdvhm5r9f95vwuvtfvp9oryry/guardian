package net.minecraft.unmapped;

import java.util.function.BiFunction;
import java.util.function.Function;

public final class C_9476304<C, T> implements C_5938125<Object<C>, T> {
    private final C f_5519510;

    public static <C, T> C m_8211560(C_5938125<Object<C>, T> c_5938125) {
        return ((C_9476304)c_5938125).f_5519510;
    }

    public static <C, T> C_9476304<C, T> m_3706052(C object) {
        return new C_9476304<>(object);
    }

    C_9476304(C object) {
        this.f_5519510 = object;
    }

    public static final class C_4315509<C> implements C_5045468<Object<C>, Object<C>> {
        private final C_9826601<C> f_0686488;

        public C_4315509(C_9826601<C> c_9826601) {
            this.f_0686488 = c_9826601;
        }

        @Override
        public <T, R> C_5938125<Object<C>, R> m_7741184(Function<? super T, ? extends R> function, C_5938125<Object<C>, T> c_5938125) {
            return (C_5938125<Object<C>, R>)C_9476304.m_3706052(C_9476304.m_8211560(c_5938125));
        }

        @Override
        public <A> C_5938125<Object<C>, A> m_4686877(A object) {
            return (C_5938125<Object<C>, A>)C_9476304.m_3706052(this.f_0686488.m_5519723());
        }

        @Override
        public <A, R> Function<C_5938125<Object<C>, A>, C_5938125<Object<C>, R>> m_8084757(C_5938125<Object<C>, Function<A, R>> c_5938125) {
            return c_59381252 -> (C_5938125<Object<C>, R>)C_9476304.m_3706052(
                this.f_0686488.m_3183840(C_9476304.m_8211560(c_5938125), C_9476304.m_8211560(c_59381252))
            );
        }

        @Override
        public <A, B, R> BiFunction<C_5938125<Object<C>, A>, C_5938125<Object<C>, B>, C_5938125<Object<C>, R>> m_5317961(
            C_5938125<Object<C>, BiFunction<A, B, R>> c_5938125
        ) {
            return (c_59381252, c_59381253) -> (C_5938125<Object<C>, R>)C_9476304.m_3706052(
                this.f_0686488
                    .m_3183840(C_9476304.m_8211560(c_5938125), this.f_0686488.m_3183840(C_9476304.m_8211560(c_59381252), C_9476304.m_8211560(c_59381253)))
            );
        }
    }
}

