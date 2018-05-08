package net.minecraft.util.datafix.optics.profunctors;

import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_53536894;
import net.minecraft.unmapped.C_79245188;

public interface Mapping<P, Mu extends Mapping.Mu> extends TraversalP<P, Mu> {
    static <P, Proof extends Mapping.Mu> Mapping<P, Proof> m_89268650(C_79245188<Proof, P> c_79245188) {
        return (Mapping<P, Proof>)c_79245188;
    }

    <A, B, F> C_33132821<P, C_79245188<F, A>, C_79245188<F, B>> m_42771802(C_53536894<F, ?> c_53536894, C_33132821<P, A, B> c_33132821);

    interface Mu extends TraversalP.Mu {
    }
}

