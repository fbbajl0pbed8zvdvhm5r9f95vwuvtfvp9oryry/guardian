package net.minecraft.util.datafix.optics.profunctors;

import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_9742686;

public interface Mapping<P, Mu extends Mapping.Mu> extends TraversalP<P, Mu> {
    static <P, Proof extends Mapping.Mu> Mapping<P, Proof> unbox(C_5938125<Proof, P> c_5938125) {
        return (Mapping<P, Proof>)c_5938125;
    }

    <A, B, F> C_0991312<P, C_5938125<F, A>, C_5938125<F, B>> mapping(C_9742686<F, ?> c_9742686, C_0991312<P, A, B> c_0991312);

    interface Mu extends TraversalP.Mu {
    }
}

