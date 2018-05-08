package net.minecraft.util.datafix.optics.profunctors;

import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_6158535;

public interface ReCocartesian<P, Mu extends ReCocartesian.Mu> extends Profunctor<P, Mu> {
    static <P, Proof extends ReCocartesian.Mu> ReCocartesian<P, Proof> unbox(C_5938125<Proof, P> c_5938125) {
        return (ReCocartesian<P, Proof>)c_5938125;
    }

    <A, B, C> C_0991312<P, A, B> unleft(C_0991312<P, C_6158535<A, C>, C_6158535<B, C>> c_0991312);

    <A, B, C> C_0991312<P, A, B> unright(C_0991312<P, C_6158535<C, A>, C_6158535<C, B>> c_0991312);

    interface Mu extends Profunctor.Mu {
    }
}

