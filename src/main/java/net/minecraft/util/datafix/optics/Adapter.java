package net.minecraft.util.datafix.optics;

import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_7644056;
import net.minecraft.util.datafix.optics.profunctors.Profunctor;

public interface Adapter<S, T, A, B> extends C_0991312<Object<A, B>, S, T>, Optic<Profunctor.Mu, S, T, A, B> {
    A m_6061955(S object);

    T m_1943482(B object);

    @Override
    default <P> C_7644056<C_0991312<P, A, B>, C_0991312<P, S, T>> eval(C_5938125<? extends Profunctor.Mu, P> c_5938125) {
        Profunctor<P, ? extends Profunctor.Mu> profunctor = Profunctor.m_1814631(c_5938125);
        return c_0991312 -> profunctor.m_6966947(c_0991312, this::m_6061955, this::m_1943482);
    }
}

