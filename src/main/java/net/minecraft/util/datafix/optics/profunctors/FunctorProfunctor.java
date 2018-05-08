package net.minecraft.util.datafix.optics.profunctors;

import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_69684735;
import net.minecraft.unmapped.C_79245188;

public interface FunctorProfunctor<T, P, Mu extends FunctorProfunctor.Mu<T>> extends C_69684735<P, Mu> {
    static <T, P, Mu extends FunctorProfunctor.Mu<T>> FunctorProfunctor<T, P, Mu> m_86467475(C_79245188<Mu, P> c_79245188) {
        return (FunctorProfunctor<T, P, Mu>)c_79245188;
    }

    <A, B, F> C_33132821<P, C_79245188<F, A>, C_79245188<F, B>> m_20076849(C_79245188<? extends T, F> c_79245188, C_33132821<P, A, B> c_33132821);

    interface Mu<T> {
    }
}

