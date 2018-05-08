package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_43185448;
import net.minecraft.unmapped.C_79245188;
import net.minecraft.unmapped.C_84040674;
import net.minecraft.util.datafix.optics.profunctors.TraversalP;

public interface Traversal<S, T, A, B> extends C_33132821<Traversal.Mu<A, B>, S, T>, Optic<TraversalP.Mu, S, T, A, B>, Wander<S, T, A, B> {
    static <S, T, A, B> Traversal<S, T, A, B> m_42438518(C_33132821<Traversal.Mu<A, B>, S, T> c_33132821) {
        return (Traversal<S, T, A, B>)c_33132821;
    }

    @Override
    default <P> C_84040674<C_33132821<P, A, B>, C_33132821<P, S, T>> m_00377701(C_79245188<? extends TraversalP.Mu, P> c_79245188) {
        TraversalP<P, ? extends TraversalP.Mu> traversalP = TraversalP.m_33569331(c_79245188);
        return c_33132821 -> traversalP.m_46155858(this, c_33132821);
    }

    final class Instance<A2, B2> implements TraversalP<Traversal.Mu<A2, B2>, TraversalP.Mu> {
        @Override
        public <A, B, C, D> C_84040674<C_33132821<Traversal.Mu<A2, B2>, A, B>, C_33132821<Traversal.Mu<A2, B2>, C, D>> m_55557483(
            Function<C, A> function, Function<B, D> function2
        ) {
            return c_33132821 -> new Traversal<C, D, A2, B2>() {
                @Override
                public <F> C_84040674<C, C_79245188<F, D>> m_23089869(C_43185448<F, ?> c_43185448, C_84040674<A2, C_79245188<F, B2>> c_84040674) {
                    return object -> c_43185448.m_10360939(
                        function2, Traversal.<S, B, A, B>m_42438518(c_33132821).<F>m_23089869(c_43185448, c_84040674).apply((S)function.apply(object))
                    );
                }
            };
        }

        @Override
        public <S, T, A, B> C_33132821<Traversal.Mu<A2, B2>, S, T> m_46155858(
            final Wander<S, T, A, B> wander, final C_33132821<Traversal.Mu<A2, B2>, A, B> c_33132821
        ) {
            return new Traversal<S, T, A2, B2>() {
                @Override
                public <F> C_84040674<S, C_79245188<F, T>> m_23089869(C_43185448<F, ?> c_43185448, C_84040674<A2, C_79245188<F, B2>> c_84040674) {
                    return wander.m_23089869(c_43185448, Traversal.m_42438518(c_33132821).m_23089869(c_43185448, c_84040674));
                }
            };
        }
    }

    final class Mu<A, B> {
    }
}

