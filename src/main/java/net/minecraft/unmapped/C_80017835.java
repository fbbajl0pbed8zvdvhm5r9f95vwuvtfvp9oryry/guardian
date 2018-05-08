package net.minecraft.unmapped;

import java.util.function.BiFunction;
import java.util.function.Function;

public final class C_80017835<A> implements C_79245188<Object, A> {
    protected final A f_13841322;

    C_80017835(A object) {
        this.f_13841322 = object;
    }

    public static <A> A m_78900723(C_79245188<Object, A> c_79245188) {
        return ((C_80017835)c_79245188).f_13841322;
    }

    public static <A> C_80017835<A> m_07062978(A object) {
        return new C_80017835<>(object);
    }

    public enum C_27519589 implements C_43185448<Object, Object>, C_53536894<Object, Object> {
        INSTANCE;

        @Override
        public <T, R> C_79245188<Object, R> m_10360939(Function<? super T, ? extends R> function, C_79245188<Object, T> c_79245188) {
            C_80017835<T> c_80017835 = (C_80017835<T>)c_79245188;
            return new C_80017835<>(function.apply(c_80017835.f_13841322));
        }

        @Override
        public <A> C_79245188<Object, A> m_51558230(A object) {
            return C_80017835.m_07062978(object);
        }

        @Override
        public <A, R> Function<C_79245188<Object, A>, C_79245188<Object, R>> m_28138684(C_79245188<Object, Function<A, R>> c_79245188) {
            return c_792451882 -> C_80017835.m_07062978(C_80017835.<Function<A, R>>m_78900723(c_79245188).apply(C_80017835.m_78900723(c_792451882)));
        }

        @Override
        public <A, B, R> BiFunction<C_79245188<Object, A>, C_79245188<Object, B>, C_79245188<Object, R>> m_05262977(
            C_79245188<Object, BiFunction<A, B, R>> c_79245188
        ) {
            return (c_792451882, c_792451883) -> C_80017835.m_07062978(
                C_80017835.<BiFunction<A, B, R>>m_78900723(c_79245188).apply(C_80017835.m_78900723(c_792451882), C_80017835.m_78900723(c_792451883))
            );
        }
    }
}

