package net.minecraft.util.datafix.optics.profunctors;

import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_5938125;

public interface ReCartesian<P, Mu extends ReCartesian.Mu> extends Profunctor<P, Mu> {
    static <P, Proof extends ReCartesian.Mu> ReCartesian<P, Proof> unbox(C_5938125<Proof, P> c_5938125) {
        return (ReCartesian<P, Proof>)c_5938125;
    }

    <A, B, C> C_0991312<P, A, B> unfirst(C_0991312<P, C_3327223<A, C>, C_3327223<B, C>> c_0991312);

    <A, B, C> C_0991312<P, A, B> unsecond(C_0991312<P, C_3327223<C, A>, C_3327223<C, B>> c_0991312);

    interface Mu extends Profunctor.Mu {
    }
}

