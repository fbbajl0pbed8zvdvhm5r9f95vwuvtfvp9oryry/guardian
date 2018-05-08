package net.minecraft.util.datafix.optics;

import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_6158535;
import net.minecraft.unmapped.C_7644056;
import net.minecraft.util.datafix.optics.profunctors.AffineP;

public interface ReForgetC<R, A, B> extends C_0991312<ReForgetC.Mu<R>, A, B> {
    static <R, A, B> ReForgetC<R, A, B> unbox(C_0991312<ReForgetC.Mu<R>, A, B> c_0991312) {
        return (ReForgetC<R, A, B>)c_0991312;
    }

    C_6158535<Function<R, B>, BiFunction<A, R, B>> impl();

    default B run(A object, R object2) {
        return this.impl().m_5023407(function -> function.apply(object2), biFunction -> biFunction.apply(object, object2));
    }

    final class Instance<R> implements C_5938125<ReForgetC.Instance.Mu<R>, ReForgetC.Mu<R>>, AffineP<ReForgetC.Mu<R>, ReForgetC.Instance.Mu<R>> {
        @Override
        public <A, B, C, D> C_7644056<C_0991312<ReForgetC.Mu<R>, A, B>, C_0991312<ReForgetC.Mu<R>, C, D>> dimap(
            Function<C, A> function, Function<B, D> function2
        ) {
            return c_0991312 -> (C_0991312<ReForgetC.Mu<R>, C, D>)Optics.reForgetC(
                "dimap",
                ReForgetC.unbox(c_0991312)
                    .impl()
                    .m_5023407(
                        function2xx -> C_6158535.m_2008699(object -> (B)function2.apply((B)function2xx.apply(object))),
                        biFunction -> C_6158535.m_8444405((object, object2) -> (B)function2.apply((B)biFunction.apply(function.apply((C)object), object2)))
                    )
            );
        }

        @Override
        public <A, B, C> C_0991312<ReForgetC.Mu<R>, C_3327223<A, C>, C_3327223<B, C>> first(C_0991312<ReForgetC.Mu<R>, A, B> c_0991312) {
            return Optics.reForgetC(
                "first",
                ReForgetC.unbox(c_0991312)
                    .impl()
                    .m_5023407(
                        function -> C_6158535.m_8444405((c_3327223, object) -> C_3327223.m_4516495(function.apply(object), c_3327223.m_2074969())),
                        biFunction -> C_6158535.m_8444405(
                            (c_3327223, object) -> C_3327223.m_4516495(biFunction.apply(c_3327223.m_1278000(), object), c_3327223.m_2074969())
                        )
                    )
            );
        }

        @Override
        public <A, B, C> C_0991312<ReForgetC.Mu<R>, C_3327223<C, A>, C_3327223<C, B>> second(C_0991312<ReForgetC.Mu<R>, A, B> c_0991312) {
            return Optics.reForgetC(
                "second",
                ReForgetC.unbox(c_0991312)
                    .impl()
                    .m_5023407(
                        function -> C_6158535.m_8444405((c_3327223, object) -> C_3327223.m_4516495(c_3327223.m_1278000(), function.apply(object))),
                        biFunction -> C_6158535.m_8444405(
                            (c_3327223, object) -> C_3327223.m_4516495(c_3327223.m_1278000(), biFunction.apply(c_3327223.m_2074969(), object))
                        )
                    )
            );
        }

        @Override
        public <A, B, C> C_0991312<ReForgetC.Mu<R>, C_6158535<A, C>, C_6158535<B, C>> left(C_0991312<ReForgetC.Mu<R>, A, B> c_0991312) {
            return Optics.reForgetC(
                "left",
                ReForgetC.unbox(c_0991312)
                    .impl()
                    .m_5023407(
                        function -> C_6158535.m_2008699(object -> (C_6158535<B, C>)C_6158535.m_2008699(function.apply(object))),
                        biFunction -> C_6158535.m_8444405((c_6158535, object) -> c_6158535.m_4062417(object2 -> biFunction.apply((A)object2, (R)object)))
                    )
            );
        }

        @Override
        public <A, B, C> C_0991312<ReForgetC.Mu<R>, C_6158535<C, A>, C_6158535<C, B>> right(C_0991312<ReForgetC.Mu<R>, A, B> c_0991312) {
            return Optics.reForgetC(
                "right",
                ReForgetC.unbox(c_0991312)
                    .impl()
                    .m_5023407(
                        function -> C_6158535.m_2008699(object -> C_6158535.m_8444405(function.apply(object))),
                        biFunction -> C_6158535.m_8444405((c_6158535, object) -> c_6158535.m_5724591(object2 -> biFunction.apply((A)object2, (R)object)))
                    )
            );
        }

        public static final class Mu<R> implements AffineP.Mu {
        }
    }

    final class Mu<R> {
    }
}

