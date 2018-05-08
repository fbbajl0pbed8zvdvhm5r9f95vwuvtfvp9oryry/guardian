package net.minecraft.util.datafix.optics.profunctors;

import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_4637193;
import net.minecraft.unmapped.C_5938125;

public interface FunctorProfunctor<T, P, Mu extends FunctorProfunctor.Mu<T>> extends C_4637193<P, Mu> {
    static <T, P, Mu extends FunctorProfunctor.Mu<T>> FunctorProfunctor<T, P, Mu> unbox(C_5938125<Mu, P> c_5938125) {
        return (FunctorProfunctor<T, P, Mu>)c_5938125;
    }

    <A, B, F> C_0991312<P, C_5938125<F, A>, C_5938125<F, B>> distribute(C_5938125<? extends T, F> c_5938125, C_0991312<P, A, B> c_0991312);

    interface Mu<T> {
    }
}

