package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_6158535;
import net.minecraft.unmapped.C_7644056;
import net.minecraft.util.datafix.optics.profunctors.Cartesian;
import net.minecraft.util.datafix.optics.profunctors.ReCocartesian;

public interface Forget<R, A, B> extends C_0991312<Forget.Mu<R>, A, B> {
    static <R, A, B> Forget<R, A, B> unbox(C_0991312<Forget.Mu<R>, A, B> c_0991312) {
        return (Forget<R, A, B>)c_0991312;
    }

    R run(A object);

    final class Instance<R>
        implements C_5938125<Forget.Instance.Mu<R>, Forget.Mu<R>>,
        Cartesian<Forget.Mu<R>, Forget.Instance.Mu<R>>,
        ReCocartesian<Forget.Mu<R>, Forget.Instance.Mu<R>> {
        @Override
        public <A, B, C, D> C_7644056<C_0991312<Forget.Mu<R>, A, B>, C_0991312<Forget.Mu<R>, C, D>> dimap(Function<C, A> function, Function<B, D> function2) {
            return c_0991312 -> (C_0991312<Forget.Mu<R>, C, D>)Optics.forget(object -> Forget.<R, A, B>unbox(c_0991312).run(function.apply((C)object)));
        }

        @Override
        public <A, B, C> C_0991312<Forget.Mu<R>, C_3327223<A, C>, C_3327223<B, C>> first(C_0991312<Forget.Mu<R>, A, B> c_0991312) {
            return Optics.forget(c_3327223 -> Forget.unbox(c_0991312).run(c_3327223.m_1278000()));
        }

        @Override
        public <A, B, C> C_0991312<Forget.Mu<R>, C_3327223<C, A>, C_3327223<C, B>> second(C_0991312<Forget.Mu<R>, A, B> c_0991312) {
            return Optics.forget(c_3327223 -> Forget.unbox(c_0991312).run(c_3327223.m_2074969()));
        }

        @Override
        public <A, B, C> C_0991312<Forget.Mu<R>, A, B> unleft(C_0991312<Forget.Mu<R>, C_6158535<A, C>, C_6158535<B, C>> c_0991312) {
            return Optics.forget(object -> Forget.unbox(c_0991312).run((C_6158535<A, C>)C_6158535.m_2008699(object)));
        }

        @Override
        public <A, B, C> C_0991312<Forget.Mu<R>, A, B> unright(C_0991312<Forget.Mu<R>, C_6158535<C, A>, C_6158535<C, B>> c_0991312) {
            return Optics.forget(object -> Forget.unbox(c_0991312).run(C_6158535.m_8444405(object)));
        }

        public static final class Mu<R> implements Cartesian.Mu, ReCocartesian.Mu {
        }
    }

    final class Mu<R> {
    }
}

