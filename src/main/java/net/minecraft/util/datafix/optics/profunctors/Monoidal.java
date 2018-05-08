package net.minecraft.util.datafix.optics.profunctors;

import java.util.function.Supplier;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_79245188;

public interface Monoidal<P, Mu extends Monoidal.Mu> extends Profunctor<P, Mu> {
    static <P, Proof extends Monoidal.Mu> Monoidal<P, Proof> m_18652337(C_79245188<Proof, P> c_79245188) {
        return (Monoidal<P, Proof>)c_79245188;
    }

    <A, B, C, D> C_33132821<P, C_16692459<A, C>, C_16692459<B, D>> m_30115627(C_33132821<P, A, B> c_33132821, Supplier<C_33132821<P, C, D>> supplier);

    C_33132821<P, Void, Void> m_47708261();

    interface Mu extends Profunctor.Mu {
    }
}

