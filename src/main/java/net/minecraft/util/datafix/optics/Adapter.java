package net.minecraft.util.datafix.optics;

import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_79245188;
import net.minecraft.unmapped.C_84040674;
import net.minecraft.util.datafix.optics.profunctors.Profunctor;

public interface Adapter<S, T, A, B> extends C_33132821<Object<A, B>, S, T>, Optic<Profunctor.Mu, S, T, A, B> {
    A m_62128369(S object);

    T m_50320975(B object);

    @Override
    default <P> C_84040674<C_33132821<P, A, B>, C_33132821<P, S, T>> m_00377701(C_79245188<? extends Profunctor.Mu, P> c_79245188) {
        Profunctor<P, ? extends Profunctor.Mu> profunctor = Profunctor.m_39627321(c_79245188);
        return c_33132821 -> profunctor.m_65897059(c_33132821, this::m_62128369, this::m_50320975);
    }
}

