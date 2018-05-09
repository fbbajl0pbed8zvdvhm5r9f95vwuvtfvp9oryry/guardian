package net.minecraft.unmapped;

import net.minecraft.util.datafix.optics.Optic;
import net.minecraft.util.datafix.optics.profunctors.GetterP;

interface C_2824358<S, T, A, B> extends C_0991312<Object<A, B>, S, T>, Optic<Object, S, T, A, B> {
    A get(S object);

    @Override
    default <P> C_7644056<C_0991312<P, A, B>, C_0991312<P, S, T>> eval(C_5938125<? extends Object, P> c_5938125) {
        GetterP<P, ?> getterP = GetterP.m_7231769(c_5938125);
        return c_0991312 -> (C_0991312<P, S, T>)getterP.m_2507171(getterP.m_5821670(c_0991312), this::get);
    }
}

