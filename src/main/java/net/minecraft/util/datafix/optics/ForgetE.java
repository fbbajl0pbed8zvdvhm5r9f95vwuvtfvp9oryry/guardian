package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_6158535;
import net.minecraft.unmapped.C_7644056;
import net.minecraft.util.datafix.optics.profunctors.AffineP;

interface ForgetE<R, A, B> extends C_0991312<ForgetE.Mu<R>, A, B> {
    static <R, A, B> ForgetE<R, A, B> unbox(C_0991312<ForgetE.Mu<R>, A, B> c_0991312) {
        return (ForgetE<R, A, B>)c_0991312;
    }

    C_6158535<B, R> run(A object);

    final class Instance<R> implements C_5938125<ForgetE.Instance.Mu<R>, ForgetE.Mu<R>>, AffineP<ForgetE.Mu<R>, ForgetE.Instance.Mu<R>> {
        @Override
        public <A, B, C, D> C_7644056<C_0991312<ForgetE.Mu<R>, A, B>, C_0991312<ForgetE.Mu<R>, C, D>> dimap(Function<C, A> function, Function<B, D> function2) {
            return c_0991312 -> (C_0991312<ForgetE.Mu<R>, C, D>)Optics.forgetE(
                object -> ForgetE.<R, A, B>unbox(c_0991312).run(function.apply((C)object)).m_4062417(function2)
            );
        }

        @Override
        public <A, B, C> C_0991312<ForgetE.Mu<R>, C_3327223<A, C>, C_3327223<B, C>> first(C_0991312<ForgetE.Mu<R>, A, B> c_0991312) {
            return Optics.forgetE(
                c_3327223 -> ForgetE.unbox(c_0991312).run(c_3327223.m_1278000()).m_4062417(object -> C_3327223.m_4516495((B)object, (C)c_3327223.m_2074969()))
            );
        }

        @Override
        public <A, B, C> C_0991312<ForgetE.Mu<R>, C_3327223<C, A>, C_3327223<C, B>> second(C_0991312<ForgetE.Mu<R>, A, B> c_0991312) {
            return Optics.forgetE(
                c_3327223 -> ForgetE.unbox(c_0991312).run(c_3327223.m_2074969()).m_4062417(object -> C_3327223.m_4516495((C)c_3327223.m_1278000(), (B)object))
            );
        }

        @Override
        public <A, B, C> C_0991312<ForgetE.Mu<R>, C_6158535<A, C>, C_6158535<B, C>> left(C_0991312<ForgetE.Mu<R>, A, B> c_0991312) {
            return Optics.forgetE(
                c_6158535 -> c_6158535.m_5023407(
                    object -> ForgetE.unbox(c_0991312).run((A)object).m_4062417(C_6158535::m_2008699),
                    object -> C_6158535.m_2008699((C_6158535<B, C>)C_6158535.m_8444405(object))
                )
            );
        }

        @Override
        public <A, B, C> C_0991312<ForgetE.Mu<R>, C_6158535<C, A>, C_6158535<C, B>> right(C_0991312<ForgetE.Mu<R>, A, B> c_0991312) {
            return Optics.forgetE(
                c_6158535 -> c_6158535.m_5023407(
                    object -> C_6158535.m_2008699((C_6158535<C, B>)C_6158535.m_2008699((C)object)),
                    object -> ForgetE.unbox(c_0991312).run((A)object).m_4062417(C_6158535::m_8444405)
                )
            );
        }

        static final class Mu<R> implements AffineP.Mu {
        }
    }

    final class Mu<R> {
    }
}

