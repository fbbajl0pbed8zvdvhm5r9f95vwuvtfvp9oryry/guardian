package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_6158535;
import net.minecraft.unmapped.C_7644056;
import net.minecraft.util.datafix.optics.profunctors.Cocartesian;
import net.minecraft.util.datafix.optics.profunctors.ReCartesian;

interface ReForget<R, A, B> extends C_0991312<ReForget.Mu<R>, A, B> {
    static <R, A, B> ReForget<R, A, B> unbox(C_0991312<ReForget.Mu<R>, A, B> c_0991312) {
        return (ReForget<R, A, B>)c_0991312;
    }

    B run(R object);

    final class Instance<R>
        implements C_5938125<ReForget.Instance.Mu<R>, ReForget.Mu<R>>,
        Cocartesian<ReForget.Mu<R>, ReForget.Instance.Mu<R>>,
        ReCartesian<ReForget.Mu<R>, ReForget.Instance.Mu<R>> {
        @Override
        public <A, B, C, D> C_7644056<C_0991312<ReForget.Mu<R>, A, B>, C_0991312<ReForget.Mu<R>, C, D>> dimap(Function<C, A> function, Function<B, D> function2) {
            return c_0991312 -> (C_0991312<ReForget.Mu<R>, C, D>)Optics.reForget(object -> (B)function2.apply(ReForget.unbox(c_0991312).run(object)));
        }

        @Override
        public <A, B, C> C_0991312<ReForget.Mu<R>, A, B> unfirst(C_0991312<ReForget.Mu<R>, C_3327223<A, C>, C_3327223<B, C>> c_0991312) {
            return Optics.reForget(object -> ReForget.unbox(c_0991312).run(object).m_1278000());
        }

        @Override
        public <A, B, C> C_0991312<ReForget.Mu<R>, A, B> unsecond(C_0991312<ReForget.Mu<R>, C_3327223<C, A>, C_3327223<C, B>> c_0991312) {
            return Optics.reForget(object -> ReForget.unbox(c_0991312).run(object).m_2074969());
        }

        @Override
        public <A, B, C> C_0991312<ReForget.Mu<R>, C_6158535<A, C>, C_6158535<B, C>> left(C_0991312<ReForget.Mu<R>, A, B> c_0991312) {
            return Optics.reForget(object -> (C_6158535<B, C>)C_6158535.m_2008699(ReForget.unbox(c_0991312).run(object)));
        }

        @Override
        public <A, B, C> C_0991312<ReForget.Mu<R>, C_6158535<C, A>, C_6158535<C, B>> right(C_0991312<ReForget.Mu<R>, A, B> c_0991312) {
            return Optics.reForget(object -> C_6158535.m_8444405(ReForget.unbox(c_0991312).run(object)));
        }

        static final class Mu<R> implements Cocartesian.Mu, ReCartesian.Mu {
        }
    }

    final class Mu<R> {
    }
}

