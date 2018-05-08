package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_6158535;
import net.minecraft.unmapped.C_7644056;
import net.minecraft.util.datafix.optics.profunctors.Cocartesian;

interface ReForgetE<R, A, B> extends C_0991312<ReForgetE.Mu<R>, A, B> {
    static <R, A, B> ReForgetE<R, A, B> unbox(C_0991312<ReForgetE.Mu<R>, A, B> c_0991312) {
        return (ReForgetE<R, A, B>)c_0991312;
    }

    B run(C_6158535<A, R> c_6158535);

    final class Instance<R> implements C_5938125<ReForgetE.Instance.Mu<R>, ReForgetE.Mu<R>>, Cocartesian<ReForgetE.Mu<R>, ReForgetE.Instance.Mu<R>> {
        @Override
        public <A, B, C, D> C_7644056<C_0991312<ReForgetE.Mu<R>, A, B>, C_0991312<ReForgetE.Mu<R>, C, D>> dimap(
            Function<C, A> function, Function<B, D> function2
        ) {
            return c_0991312 -> (C_0991312<ReForgetE.Mu<R>, C, D>)Optics.reForgetE("dimap", c_6158535 -> {
                C_6158535<A, R> c_61585352 = c_6158535.m_4062417(function);
                B object = ReForgetE.<R, A, B>unbox(c_0991312).run(c_61585352);
                return (B)function2.apply(object);
            });
        }

        @Override
        public <A, B, C> C_0991312<ReForgetE.Mu<R>, C_6158535<A, C>, C_6158535<B, C>> left(C_0991312<ReForgetE.Mu<R>, A, B> c_0991312) {
            ReForgetE<R, A, B> reForgetE = ReForgetE.unbox(c_0991312);
            return Optics.reForgetE(
                "left",
                c_6158535 -> c_6158535.m_5023407(
                    c_6158535x -> c_6158535x.m_5023407(
                        object -> (C_6158535<B, C>)C_6158535.m_2008699(reForgetE.run(C_6158535.m_2008699((A)object))), C_6158535::m_8444405
                    ),
                    object -> (C_6158535<B, C>)C_6158535.m_2008699(reForgetE.run(C_6158535.m_8444405((R)object)))
                )
            );
        }

        @Override
        public <A, B, C> C_0991312<ReForgetE.Mu<R>, C_6158535<C, A>, C_6158535<C, B>> right(C_0991312<ReForgetE.Mu<R>, A, B> c_0991312) {
            ReForgetE<R, A, B> reForgetE = ReForgetE.unbox(c_0991312);
            return Optics.reForgetE(
                "right",
                c_6158535 -> c_6158535.m_5023407(
                    c_6158535x -> c_6158535x.m_5023407(C_6158535::m_2008699, object -> C_6158535.m_8444405(reForgetE.run(C_6158535.m_2008699((A)object)))),
                    object -> C_6158535.m_8444405(reForgetE.run(C_6158535.m_8444405((R)object)))
                )
            );
        }

        static final class Mu<R> implements Cocartesian.Mu {
        }
    }

    final class Mu<R> {
    }
}

