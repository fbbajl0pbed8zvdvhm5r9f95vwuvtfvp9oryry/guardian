package net.minecraft.util.datafix.optics.profunctors;

import java.util.function.Function;
import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_79245188;

public interface GetterP<P, Mu extends GetterP.Mu> extends Bicontravariant<P, Mu>, Profunctor<P, Mu> {
    static <P, Proof extends GetterP.Mu> GetterP<P, Proof> m_43957599(C_79245188<Proof, P> c_79245188) {
        return (GetterP<P, Proof>)c_79245188;
    }

    default <A, B, C> C_33132821<P, C, A> m_14943591(C_33132821<P, C, B> c_33132821) {
        return this.m_39915557(() -> this.m_90017703(c_33132821, object -> (Void)null), Function.identity(), object -> null);
    }

    interface Mu extends Bicontravariant.Mu, Profunctor.Mu {
    }
}

