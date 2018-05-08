package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_5045468;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_7644056;
import net.minecraft.util.datafix.optics.profunctors.TraversalP;

public interface Traversal<S, T, A, B> extends C_0991312<Traversal.Mu<A, B>, S, T>, Optic<TraversalP.Mu, S, T, A, B>, Wander<S, T, A, B> {
    static <S, T, A, B> Traversal<S, T, A, B> unbox(C_0991312<Traversal.Mu<A, B>, S, T> c_0991312) {
        return (Traversal<S, T, A, B>)c_0991312;
    }

    @Override
    default <P> C_7644056<C_0991312<P, A, B>, C_0991312<P, S, T>> eval(C_5938125<? extends TraversalP.Mu, P> c_5938125) {
        TraversalP<P, ? extends TraversalP.Mu> traversalP = TraversalP.unbox(c_5938125);
        return c_0991312 -> traversalP.wander(this, c_0991312);
    }

    final class Instance<A2, B2> implements TraversalP<Traversal.Mu<A2, B2>, TraversalP.Mu> {
        @Override
        public <A, B, C, D> C_7644056<C_0991312<Traversal.Mu<A2, B2>, A, B>, C_0991312<Traversal.Mu<A2, B2>, C, D>> dimap(
            Function<C, A> function, Function<B, D> function2
        ) {
            return c_0991312 -> new Traversal<C, D, A2, B2>() {
                @Override
                public <F> C_7644056<C, C_5938125<F, D>> wander(C_5045468<F, ?> c_5045468, C_7644056<A2, C_5938125<F, B2>> c_7644056) {
                    return object -> c_5045468.map(
                        function2, Traversal.<S, B, A, B>unbox(c_0991312).<F>wander(c_5045468, c_7644056).apply((S)function.apply(object))
                    );
                }
            };
        }

        @Override
        public <S, T, A, B> C_0991312<Traversal.Mu<A2, B2>, S, T> wander(final Wander<S, T, A, B> wander, final C_0991312<Traversal.Mu<A2, B2>, A, B> c_0991312) {
            return new Traversal<S, T, A2, B2>() {
                @Override
                public <F> C_7644056<S, C_5938125<F, T>> wander(C_5045468<F, ?> c_5045468, C_7644056<A2, C_5938125<F, B2>> c_7644056) {
                    return wander.wander(c_5045468, Traversal.unbox(c_0991312).wander(c_5045468, c_7644056));
                }
            };
        }
    }

    final class Mu<A, B> {
    }
}

