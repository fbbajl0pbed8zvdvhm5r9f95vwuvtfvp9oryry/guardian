package net.minecraft.unmapped;

import net.minecraft.util.datafix.optics.Optic;
import net.minecraft.util.datafix.optics.profunctors.GetterP;

interface C_66041870<S, T, A, B> extends C_33132821<Object<A, B>, S, T>, Optic<Object, S, T, A, B> {
    A m_47428605(S object);

    @Override
    default <P> C_84040674<C_33132821<P, A, B>, C_33132821<P, S, T>> m_00377701(C_79245188<? extends Object, P> c_79245188) {
        GetterP<P, ?> getterP = GetterP.m_43957599(c_79245188);
        return c_33132821 -> (C_33132821<P, S, T>)getterP.m_11236537(getterP.m_14943591(c_33132821), this::m_47428605);
    }
}

