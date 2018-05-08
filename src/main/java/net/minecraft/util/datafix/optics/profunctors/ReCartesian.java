package net.minecraft.util.datafix.optics.profunctors;

import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_79245188;

public interface ReCartesian<P, Mu extends ReCartesian.Mu> extends Profunctor<P, Mu> {
    static <P, Proof extends ReCartesian.Mu> ReCartesian<P, Proof> m_14873693(C_79245188<Proof, P> c_79245188) {
        return (ReCartesian<P, Proof>)c_79245188;
    }

    <A, B, C> C_33132821<P, A, B> m_98840219(C_33132821<P, C_16692459<A, C>, C_16692459<B, C>> c_33132821);

    <A, B, C> C_33132821<P, A, B> m_06013200(C_33132821<P, C_16692459<C, A>, C_16692459<C, B>> c_33132821);

    interface Mu extends Profunctor.Mu {
    }
}

