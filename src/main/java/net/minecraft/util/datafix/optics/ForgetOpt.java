package net.minecraft.util.datafix.optics;

import java.util.Optional;
import java.util.function.Function;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_6158535;
import net.minecraft.unmapped.C_7644056;
import net.minecraft.util.datafix.optics.profunctors.AffineP;

public interface ForgetOpt<R, A, B> extends C_0991312<ForgetOpt.Mu<R>, A, B> {
    static <R, A, B> ForgetOpt<R, A, B> unbox(C_0991312<ForgetOpt.Mu<R>, A, B> c_0991312) {
        return (ForgetOpt<R, A, B>)c_0991312;
    }

    Optional<R> run(A object);

    final class Instance<R> implements C_5938125<ForgetOpt.Instance.Mu<R>, ForgetOpt.Mu<R>>, AffineP<ForgetOpt.Mu<R>, ForgetOpt.Instance.Mu<R>> {
        @Override
        public <A, B, C, D> C_7644056<C_0991312<ForgetOpt.Mu<R>, A, B>, C_0991312<ForgetOpt.Mu<R>, C, D>> dimap(
            Function<C, A> function, Function<B, D> function2
        ) {
            return c_0991312 -> (C_0991312<ForgetOpt.Mu<R>, C, D>)Optics.forgetOpt(object -> ForgetOpt.<R, A, B>unbox(c_0991312).run(function.apply((C)object)));
        }

        @Override
        public <A, B, C> C_0991312<ForgetOpt.Mu<R>, C_3327223<A, C>, C_3327223<B, C>> first(C_0991312<ForgetOpt.Mu<R>, A, B> c_0991312) {
            return Optics.forgetOpt(c_3327223 -> ForgetOpt.unbox(c_0991312).run(c_3327223.m_1278000()));
        }

        @Override
        public <A, B, C> C_0991312<ForgetOpt.Mu<R>, C_3327223<C, A>, C_3327223<C, B>> second(C_0991312<ForgetOpt.Mu<R>, A, B> c_0991312) {
            return Optics.forgetOpt(c_3327223 -> ForgetOpt.unbox(c_0991312).run(c_3327223.m_2074969()));
        }

        @Override
        public <A, B, C> C_0991312<ForgetOpt.Mu<R>, C_6158535<A, C>, C_6158535<B, C>> left(C_0991312<ForgetOpt.Mu<R>, A, B> c_0991312) {
            return Optics.forgetOpt(c_6158535 -> c_6158535.m_7921583().flatMap(ForgetOpt.unbox(c_0991312)::run));
        }

        @Override
        public <A, B, C> C_0991312<ForgetOpt.Mu<R>, C_6158535<C, A>, C_6158535<C, B>> right(C_0991312<ForgetOpt.Mu<R>, A, B> c_0991312) {
            return Optics.forgetOpt(c_6158535 -> c_6158535.m_4358563().flatMap(ForgetOpt.unbox(c_0991312)::run));
        }

        public static final class Mu<R> implements AffineP.Mu {
        }
    }

    final class Mu<R> {
    }
}

