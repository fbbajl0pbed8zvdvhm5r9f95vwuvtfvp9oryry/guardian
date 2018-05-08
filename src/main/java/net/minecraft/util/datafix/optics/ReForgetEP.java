package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_6158535;
import net.minecraft.unmapped.C_7644056;
import net.minecraft.util.datafix.optics.profunctors.AffineP;

interface ReForgetEP<R, A, B> extends C_0991312<ReForgetEP.Mu<R>, A, B> {
    static <R, A, B> ReForgetEP<R, A, B> unbox(C_0991312<ReForgetEP.Mu<R>, A, B> c_0991312) {
        return (ReForgetEP<R, A, B>)c_0991312;
    }

    B run(C_6158535<A, C_3327223<A, R>> c_6158535);

    final class Instance<R> implements C_5938125<ReForgetEP.Instance.Mu<R>, ReForgetEP.Mu<R>>, AffineP<ReForgetEP.Mu<R>, ReForgetEP.Instance.Mu<R>> {
        @Override
        public <A, B, C, D> C_7644056<C_0991312<ReForgetEP.Mu<R>, A, B>, C_0991312<ReForgetEP.Mu<R>, C, D>> dimap(
            Function<C, A> function, Function<B, D> function2
        ) {
            return c_0991312 -> (C_0991312<ReForgetEP.Mu<R>, C, D>)Optics.reForgetEP(
                "dimap",
                c_6158535 -> {
                    C_6158535<A, C_3327223<A, R>> c_61585352 = c_6158535.m_3426998(
                        function, c_3327223 -> C_3327223.m_4516495(function.apply((C)c_3327223.m_1278000()), c_3327223.m_2074969())
                    );
                    B object = ReForgetEP.<R, A, B>unbox(c_0991312).run(c_61585352);
                    return (B)function2.apply(object);
                }
            );
        }

        @Override
        public <A, B, C> C_0991312<ReForgetEP.Mu<R>, C_6158535<A, C>, C_6158535<B, C>> left(C_0991312<ReForgetEP.Mu<R>, A, B> c_0991312) {
            ReForgetEP<R, A, B> reForgetEP = ReForgetEP.unbox(c_0991312);
            return Optics.reForgetEP(
                "left",
                c_6158535 -> c_6158535.m_5023407(
                    c_6158535x -> (C_6158535<B, C>)c_6158535x.m_4062417(object -> reForgetEP.run(C_6158535.m_2008699((A)object))),
                    c_3327223 -> c_3327223.m_1278000()
                        .m_4062417(object -> reForgetEP.run(C_6158535.m_8444405(C_3327223.m_4516495((A)object, c_3327223.m_2074969()))))
                )
            );
        }

        @Override
        public <A, B, C> C_0991312<ReForgetEP.Mu<R>, C_6158535<C, A>, C_6158535<C, B>> right(C_0991312<ReForgetEP.Mu<R>, A, B> c_0991312) {
            ReForgetEP<R, A, B> reForgetEP = ReForgetEP.unbox(c_0991312);
            return Optics.reForgetEP(
                "right",
                c_6158535 -> c_6158535.m_5023407(
                    c_6158535x -> c_6158535x.m_5724591(object -> reForgetEP.run(C_6158535.m_2008699((A)object))),
                    c_3327223 -> c_3327223.m_1278000()
                        .m_5724591(object -> reForgetEP.run(C_6158535.m_8444405(C_3327223.m_4516495((A)object, c_3327223.m_2074969()))))
                )
            );
        }

        @Override
        public <A, B, C> C_0991312<ReForgetEP.Mu<R>, C_3327223<A, C>, C_3327223<B, C>> first(C_0991312<ReForgetEP.Mu<R>, A, B> c_0991312) {
            ReForgetEP<R, A, B> reForgetEP = ReForgetEP.unbox(c_0991312);
            return Optics.reForgetEP(
                "first",
                c_6158535 -> c_6158535.m_5023407(
                    c_3327223 -> C_3327223.m_4516495(reForgetEP.run(C_6158535.m_2008699(c_3327223.m_1278000())), c_3327223.m_2074969()),
                    c_3327223 -> C_3327223.m_4516495(
                        reForgetEP.run(C_6158535.m_8444405(C_3327223.m_4516495(c_3327223.m_1278000().m_1278000(), c_3327223.m_2074969()))),
                        c_3327223.m_1278000().m_2074969()
                    )
                )
            );
        }

        @Override
        public <A, B, C> C_0991312<ReForgetEP.Mu<R>, C_3327223<C, A>, C_3327223<C, B>> second(C_0991312<ReForgetEP.Mu<R>, A, B> c_0991312) {
            ReForgetEP<R, A, B> reForgetEP = ReForgetEP.unbox(c_0991312);
            return Optics.reForgetEP(
                "second",
                c_6158535 -> c_6158535.m_5023407(
                    c_3327223 -> C_3327223.m_4516495(c_3327223.m_1278000(), reForgetEP.run(C_6158535.m_2008699(c_3327223.m_2074969()))),
                    c_3327223 -> C_3327223.m_4516495(
                        c_3327223.m_1278000().m_1278000(),
                        reForgetEP.run(C_6158535.m_8444405(C_3327223.m_4516495(c_3327223.m_1278000().m_2074969(), c_3327223.m_2074969())))
                    )
                )
            );
        }

        static final class Mu<R> implements AffineP.Mu {
        }
    }

    final class Mu<R> {
    }
}

