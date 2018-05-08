package net.minecraft.util.datafix.optics.profunctors;

import net.minecraft.unmapped.C_24124181;
import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_79245188;

public interface ReCocartesian<P, Mu extends ReCocartesian.Mu> extends Profunctor<P, Mu> {
    static <P, Proof extends ReCocartesian.Mu> ReCocartesian<P, Proof> m_45682650(C_79245188<Proof, P> c_79245188) {
        return (ReCocartesian<P, Proof>)c_79245188;
    }

    <A, B, C> C_33132821<P, A, B> m_57886549(C_33132821<P, C_24124181<A, C>, C_24124181<B, C>> c_33132821);

    <A, B, C> C_33132821<P, A, B> m_39983935(C_33132821<P, C_24124181<C, A>, C_24124181<C, B>> c_33132821);

    interface Mu extends Profunctor.Mu {
    }
}

