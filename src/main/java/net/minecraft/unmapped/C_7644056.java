package net.minecraft.unmapped;

import com.google.common.reflect.TypeToken;
import java.util.function.Function;
import javax.annotation.Nonnull;
import net.minecraft.util.datafix.optics.Optics;
import net.minecraft.util.datafix.optics.Wander;
import net.minecraft.util.datafix.optics.profunctors.TraversalP;

public interface C_7644056<A, B> extends C_5938125<Object<A>, B>, C_0991312<Object, A, B>, Function<A, B> {
    static <A, B> C_7644056<A, B> create(Function<? super A, ? extends B> function) {
        return function::apply;
    }

    static <A, B> C_7644056<A, B> unbox(C_0991312<Object, A, B> c_0991312) {
        return (C_7644056<A, B>)c_0991312;
    }

    @Nonnull
    @Override
    B apply(@Nonnull A object);

    default <C> C_7644056<C, B> compose(Function<? super C, ? extends A> function) {
        return object -> this.apply((A)function.apply(object));
    }

    enum C_5188625
        implements C_5938125<C_7644056.C_5188625.C_3130873, Object>,
        C_4345896<Object, C_7644056.C_5188625.C_3130873>,
        C_8261394<Object, C_7644056.C_5188625.C_3130873>,
        C_1323299<Object, C_7644056.C_5188625.C_3130873>,
        TraversalP<Object, C_7644056.C_5188625.C_3130873> {
        f_6622061;

        @Override
        public <A, B, C, D> C_7644056<C_0991312<Object, A, B>, C_0991312<Object, C, D>> m_9489558(Function<C, A> function, Function<B, D> function2) {
            return c_0991312 -> Optics.m_9536761(object -> {
                A object2 = function.apply((C)object);
                B object3 = Optics.<A, B>m_1666121(c_0991312).apply(object2);
                return (B)function2.apply(object3);
            });
        }

        @Override
        public <A, B, C> C_0991312<Object, C_3327223<A, C>, C_3327223<B, C>> m_6743002(C_0991312<Object, A, B> c_0991312) {
            return Optics.m_9536761(c_3327223 -> C_3327223.m_4516495(Optics.<A, B>m_1666121(c_0991312).apply(c_3327223.m_1278000()), c_3327223.m_2074969()));
        }

        @Override
        public <S, T, A, B> C_0991312<Object, S, T> m_6833635(Wander<S, T, A, B> wander, C_0991312<Object, A, B> c_0991312) {
            return Optics.m_9536761(
                object -> C_4343832.m_1011137(
                    (C_5938125<Object, B>)wander.<Object>m_8712408(
                            C_4343832.C_9813972.f_1966991, objectx -> C_4343832.m_2901792(Optics.<Object, B>m_1666121(c_0991312).apply(objectx))
                        )
                        .apply((S)object)
                )
            );
        }

        @Override
        public <A, B, C> C_0991312<Object, C_6158535<A, C>, C_6158535<B, C>> m_3253031(C_0991312<Object, A, B> c_0991312) {
            return Optics.m_9536761(c_6158535 -> c_6158535.m_4062417(Optics.m_1666121(c_0991312)));
        }

        @Override
        public <A, B, C> C_0991312<Object, C_6158535<C, A>, C_6158535<C, B>> m_7624308(C_0991312<Object, A, B> c_0991312) {
            return Optics.m_9536761(c_6158535 -> c_6158535.m_5724591(Optics.m_1666121(c_0991312)));
        }

        public static final class C_3130873 implements C_4345896.C_6178367, C_8261394.C_2478239, C_1323299.C_8071621, TraversalP.Mu {
            public static final TypeToken<C_7644056.C_5188625.C_3130873> f_5386887 = new TypeToken<C_7644056.C_5188625.C_3130873>() {};
        }
    }
}

