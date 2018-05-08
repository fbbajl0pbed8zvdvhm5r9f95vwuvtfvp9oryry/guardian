package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_7644056;
import net.minecraft.util.datafix.optics.profunctors.Closed;

interface Grate<S, T, A, B> extends C_0991312<Grate.Mu<A, B>, S, T>, Optic<Closed.Mu, S, T, A, B> {
    static <S, T, A, B> Grate<S, T, A, B> unbox(C_0991312<Grate.Mu<A, B>, S, T> c_0991312) {
        return (Grate<S, T, A, B>)c_0991312;
    }

    T grate(C_7644056<C_7644056<S, A>, B> c_7644056);

    @Override
    default <P> C_7644056<C_0991312<P, A, B>, C_0991312<P, S, T>> eval(C_5938125<? extends Closed.Mu, P> c_5938125) {
        Closed<P, ?> closed = Closed.unbox(c_5938125);
        return c_0991312 -> closed.dimap(closed.closed(c_0991312), object -> c_7644056 -> c_7644056.apply(object), this::grate);
    }

    final class Instance<A2, B2> implements Closed<Grate.Mu<A2, B2>, Closed.Mu> {
        @Override
        public <A, B, C, D> C_7644056<C_0991312<Grate.Mu<A2, B2>, A, B>, C_0991312<Grate.Mu<A2, B2>, C, D>> dimap(
            Function<C, A> function, Function<B, D> function2
        ) {
            return c_0991312 -> Optics.grate(
                c_7644056 -> (T)function2.apply(Grate.<S, B, A, B>unbox(c_0991312).grate(c_76440562 -> (B)c_7644056.apply(c_76440562.compose(function))))
            );
        }

        @Override
        public <A, B, X> C_0991312<Grate.Mu<A2, B2>, C_7644056<X, A>, C_7644056<X, B>> closed(C_0991312<Grate.Mu<A2, B2>, A, B> c_0991312) {
            C_7644056<C_7644056<C_7644056<C_7644056<X, A>, A>, B>, C_7644056<X, B>> c_7644056 = c_7644056x -> object -> (B)c_7644056x.apply(
                (C_7644056<C_7644056, >)c_7644056xxx -> c_7644056xxx.apply(object)
            );
            return Optics.grate(c_7644056).eval((C_5938125<? extends Closed.Mu, A>)this).apply(Grate.unbox(c_0991312));
        }
    }

    final class Mu<A, B> {
    }
}

