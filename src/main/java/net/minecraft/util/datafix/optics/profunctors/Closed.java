package net.minecraft.util.datafix.optics.profunctors;

import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_7644056;

public interface Closed<P, Mu> extends Profunctor<P, Mu> {
    static <P, Proof> Closed<P, Proof> m_3937567(C_5938125<Proof, P> c_5938125) {
        return (Closed<P, Proof>)c_5938125;
    }

    <A, B, X> C_0991312<P, C_7644056<X, A>, C_7644056<X, B>> m_7829944(C_0991312<P, A, B> c_0991312);
}

