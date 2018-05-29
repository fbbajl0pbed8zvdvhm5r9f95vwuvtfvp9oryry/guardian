package net.minecraft.unmapped;

import java.util.function.BiFunction;
import java.util.function.Function;

public final class C_35037507<C, T> implements C_79245188<Object<C>, T> {
    private final C f_49581360;

    public static <C, T> C m_28994065(C_79245188<Object<C>, T> c_79245188) {
        return ((C_35037507)c_79245188).f_49581360;
    }

    public static <C, T> C_35037507<C, T> m_32187486(C object) {
        return new C_35037507<>(object);
    }

    C_35037507(C object) {
        this.f_49581360 = object;
    }

    public static final class C_34156392<C> implements C_43185448<Object<C>, Object<C>> {
        private final C_04025569<C> f_49697431;

        public C_34156392(C_04025569<C> c_04025569) {
            this.f_49697431 = c_04025569;
        }

        @Override
        public <T, R> C_79245188<Object<C>, R> m_10360939(Function<? super T, ? extends R> function, C_79245188<Object<C>, T> c_79245188) {
            return (C_79245188<Object<C>, R>)C_35037507.m_32187486(C_35037507.m_28994065(c_79245188));
        }

        @Override
        public <A> C_79245188<Object<C>, A> m_51558230(A object) {
            return (C_79245188<Object<C>, A>)C_35037507.m_32187486(this.f_49697431.m_13638923());
        }

        @Override
        public <A, R> Function<C_79245188<Object<C>, A>, C_79245188<Object<C>, R>> m_28138684(C_79245188<Object<C>, Function<A, R>> c_79245188) {
            return c_792451882 -> (C_79245188<Object<C>, R>)C_35037507.m_32187486(
                this.f_49697431.m_52965510(C_35037507.m_28994065(c_79245188), C_35037507.m_28994065(c_792451882))
            );
        }

        @Override
        public <A, B, R> BiFunction<C_79245188<Object<C>, A>, C_79245188<Object<C>, B>, C_79245188<Object<C>, R>> m_05262977(
            C_79245188<Object<C>, BiFunction<A, B, R>> c_79245188
        ) {
            return (c_792451882, c_792451883) -> (C_79245188<Object<C>, R>)C_35037507.m_32187486(
                this.f_49697431
                    .m_52965510(
                        C_35037507.m_28994065(c_79245188), this.f_49697431.m_52965510(C_35037507.m_28994065(c_792451882), C_35037507.m_28994065(c_792451883))
                    )
            );
        }
    }
}

