package net.minecraft.util.datafix.optics;

import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_6158535;
import net.minecraft.unmapped.C_7644056;
import net.minecraft.util.datafix.optics.profunctors.AffineP;

public interface ReForgetC<R, A, B> extends C_0991312<Object<R>, A, B> {
    static <R, A, B> ReForgetC<R, A, B> m_4471705(C_0991312<Object<R>, A, B> c_0991312) {
        return (ReForgetC<R, A, B>)c_0991312;
    }

    C_6158535<Function<R, B>, BiFunction<A, R, B>> m_0793905();

    default B m_4371984(A object, R object2) {
        return this.m_0793905().m_5023407(function -> function.apply(object2), biFunction -> biFunction.apply(object, object2));
    }

    final class Instance<R> implements C_5938125<ReForgetC.Instance.C_1350021<R>, Object<R>>, AffineP<Object<R>, ReForgetC.Instance.C_1350021<R>> {
        @Override
        public <A, B, C, D> C_7644056<C_0991312<Object<R>, A, B>, C_0991312<Object<R>, C, D>> m_9489558(Function<C, A> function, Function<B, D> function2) {
            return c_0991312 -> (C_0991312<Object<R>, C, D>)Optics.m_9691286(
                "dimap",
                ReForgetC.m_4471705(c_0991312)
                    .m_0793905()
                    .m_5023407(
                        function2xx -> C_6158535.m_2008699(object -> (B)function2.apply((B)function2xx.apply(object))),
                        biFunction -> C_6158535.m_8444405((object, object2) -> (B)function2.apply((B)biFunction.apply(function.apply((C)object), object2)))
                    )
            );
        }

        @Override
        public <A, B, C> C_0991312<Object<R>, C_3327223<A, C>, C_3327223<B, C>> m_6743002(C_0991312<Object<R>, A, B> c_0991312) {
            return Optics.m_9691286(
                "first",
                ReForgetC.m_4471705(c_0991312)
                    .m_0793905()
                    .m_5023407(
                        function -> C_6158535.m_8444405((c_3327223, object) -> C_3327223.m_4516495((B)function.apply(object), c_3327223.m_2074969())),
                        biFunction -> C_6158535.m_8444405(
                            (c_3327223, object) -> C_3327223.m_4516495((B)biFunction.apply(c_3327223.m_1278000(), object), c_3327223.m_2074969())
                        )
                    )
            );
        }

        @Override
        public <A, B, C> C_0991312<Object<R>, C_6158535<A, C>, C_6158535<B, C>> m_3253031(C_0991312<Object<R>, A, B> c_0991312) {
            return Optics.m_9691286(
                "left",
                ReForgetC.m_4471705(c_0991312)
                    .m_0793905()
                    .m_5023407(
                        function -> C_6158535.m_2008699(object -> (C_6158535<B, C>)C_6158535.m_2008699((B)function.apply(object))),
                        biFunction -> C_6158535.m_8444405((c_6158535, object) -> c_6158535.m_4062417(object2 -> (B)biFunction.apply(object2, object)))
                    )
            );
        }

        @Override
        public <A, B, C> C_0991312<Object<R>, C_6158535<C, A>, C_6158535<C, B>> m_7624308(C_0991312<Object<R>, A, B> c_0991312) {
            return Optics.m_9691286(
                "right",
                ReForgetC.m_4471705(c_0991312)
                    .m_0793905()
                    .m_5023407(
                        function -> C_6158535.m_2008699(object -> (C_6158535<C, B>)C_6158535.m_8444405(function.apply(object))),
                        biFunction -> C_6158535.m_8444405((c_6158535, object) -> c_6158535.m_5724591(object2 -> (B)biFunction.apply(object2, object)))
                    )
            );
        }

        public static final class C_1350021<R> implements AffineP.Mu {
        }
    }
}

