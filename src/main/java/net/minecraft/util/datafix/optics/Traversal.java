package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_5045468;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_7644056;
import net.minecraft.util.datafix.optics.profunctors.TraversalP;

public interface Traversal<S, T, A, B> extends C_0991312<Object<A, B>, S, T>, Optic<TraversalP.Mu, S, T, A, B>, Wander<S, T, A, B> {
    static <S, T, A, B> Traversal<S, T, A, B> m_9632767(C_0991312<Object<A, B>, S, T> c_0991312) {
        return (Traversal<S, T, A, B>)c_0991312;
    }

    @Override
    default <P> C_7644056<C_0991312<P, A, B>, C_0991312<P, S, T>> eval(C_5938125<? extends TraversalP.Mu, P> c_5938125) {
        TraversalP<P, ? extends TraversalP.Mu> traversalP = TraversalP.m_3168009(c_5938125);
        return c_0991312 -> traversalP.m_6833635(this, c_0991312);
    }

    final class C_0011545<A2, B2> implements TraversalP<Object<A2, B2>, TraversalP.Mu> {
        @Override
        public <A, B, C, D> C_7644056<C_0991312<Object<A2, B2>, A, B>, C_0991312<Object<A2, B2>, C, D>> m_9489558(
            Function<C, A> function, Function<B, D> function2
        ) {
            return c_0991312 -> new Traversal<C, D, A2, B2>() {
                @Override
                public <F> C_7644056<C, C_5938125<F, D>> m_8712408(C_5045468<F, ?> c_5045468, C_7644056<A2, C_5938125<F, B2>> c_7644056) {
                    return object -> c_5045468.m_7741184(
                        function2, Traversal.<S, B, A, B>m_9632767(c_0991312).<F>m_8712408(c_5045468, c_7644056).apply((S)function.apply(object))
                    );
                }
            };
        }

        @Override
        public <S, T, A, B> C_0991312<Object<A2, B2>, S, T> m_6833635(final Wander<S, T, A, B> wander, final C_0991312<Object<A2, B2>, A, B> c_0991312) {
            return new Traversal<S, T, A2, B2>() {
                @Override
                public <F> C_7644056<S, C_5938125<F, T>> m_8712408(C_5045468<F, ?> c_5045468, C_7644056<A2, C_5938125<F, B2>> c_7644056) {
                    return wander.m_8712408(
                        c_5045468, Traversal.<A, B, A, B>m_9632767(c_0991312).m_8712408(c_5045468, (C_7644056<A, C_5938125<F, B>>)c_7644056)
                    );
                }
            };
        }
    }
}

