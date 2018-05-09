package net.minecraft.unmapped;

import net.minecraft.util.datafix.optics.Optic;
import net.minecraft.util.datafix.optics.profunctors.Closed;

interface C_3278513<S, T, A, B> extends C_0991312<Object<A, B>, S, T>, Optic<Object, S, T, A, B> {
    T grate(C_7644056<C_7644056<S, A>, B> c_7644056);

    @Override
    default <P> C_7644056<C_0991312<P, A, B>, C_0991312<P, S, T>> eval(C_5938125<? extends Object, P> c_5938125) {
        Closed<P, ?> closed = Closed.m_3937567(c_5938125);
        return c_0991312 -> closed.m_6966947(closed.m_7829944(c_0991312), object -> c_7644056 -> c_7644056.apply(object), this::grate);
    }
}

