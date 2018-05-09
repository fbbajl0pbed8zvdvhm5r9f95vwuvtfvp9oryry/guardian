package net.minecraft.unmapped;

import net.minecraft.util.datafix.optics.Optic;
import net.minecraft.util.datafix.optics.profunctors.Closed;

interface C_72014329<S, T, A, B> extends C_33132821<Object<A, B>, S, T>, Optic<Object, S, T, A, B> {
    T m_09511935(C_84040674<C_84040674<S, A>, B> c_84040674);

    @Override
    default <P> C_84040674<C_33132821<P, A, B>, C_33132821<P, S, T>> m_00377701(C_79245188<? extends Object, P> c_79245188) {
        Closed<P, ?> closed = Closed.m_23198526(c_79245188);
        return c_33132821 -> closed.m_65897059(closed.m_13202833(c_33132821), object -> c_84040674 -> c_84040674.apply(object), this::m_09511935);
    }
}

