package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_79245188;
import net.minecraft.unmapped.C_84040674;
import net.minecraft.util.datafix.optics.profunctors.Closed;

interface Grate<S, T, A, B> extends C_33132821<Grate.Mu<A, B>, S, T>, Optic<Closed.Mu, S, T, A, B> {
    static <S, T, A, B> Grate<S, T, A, B> m_39549843(C_33132821<Grate.Mu<A, B>, S, T> c_33132821) {
        return (Grate<S, T, A, B>)c_33132821;
    }

    T m_68829328(C_84040674<C_84040674<S, A>, B> c_84040674);

    @Override
    default <P> C_84040674<C_33132821<P, A, B>, C_33132821<P, S, T>> m_00377701(C_79245188<? extends Closed.Mu, P> c_79245188) {
        Closed<P, ?> closed = Closed.m_23198526(c_79245188);
        return c_33132821 -> closed.m_65897059(closed.m_13202833(c_33132821), object -> c_84040674 -> c_84040674.apply(object), this::m_68829328);
    }

    final class Instance<A2, B2> implements Closed<Grate.Mu<A2, B2>, Closed.Mu> {
        @Override
        public <A, B, C, D> C_84040674<C_33132821<Grate.Mu<A2, B2>, A, B>, C_33132821<Grate.Mu<A2, B2>, C, D>> m_55557483(
            Function<C, A> function, Function<B, D> function2
        ) {
            return c_33132821 -> Optics.m_13237954(
                c_84040674 -> (T)function2.apply(
                    Grate.<S, B, A, B>m_39549843(c_33132821).m_68829328(c_840406742 -> (B)c_84040674.apply(c_840406742.compose(function)))
                )
            );
        }

        @Override
        public <A, B, X> C_33132821<Grate.Mu<A2, B2>, C_84040674<X, A>, C_84040674<X, B>> m_13202833(C_33132821<Grate.Mu<A2, B2>, A, B> c_33132821) {
            C_84040674<C_84040674<C_84040674<C_84040674<X, A>, A>, B>, C_84040674<X, B>> c_84040674 = c_84040674x -> object -> (B)c_84040674x.apply(
                (C_84040674<C_84040674, >)c_84040674xxx -> c_84040674xxx.apply(object)
            );
            return Optics.m_13237954(c_84040674).m_00377701((C_79245188<? extends Closed.Mu, A>)this).apply(Grate.m_39549843(c_33132821));
        }
    }

    final class Mu<A, B> {
    }
}

