package net.minecraft.util.datafix.optics.profunctors;

import com.google.common.reflect.TypeToken;
import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_79245188;
import net.minecraft.unmapped.C_84040674;

public interface Closed<P, Mu extends Closed.Mu> extends Profunctor<P, Mu> {
    static <P, Proof extends Closed.Mu> Closed<P, Proof> m_23198526(C_79245188<Proof, P> c_79245188) {
        return (Closed<P, Proof>)c_79245188;
    }

    <A, B, X> C_33132821<P, C_84040674<X, A>, C_84040674<X, B>> m_13202833(C_33132821<P, A, B> c_33132821);

    interface Mu extends Profunctor.Mu {
        TypeToken<Closed.Mu> f_34500632 = new TypeToken<Closed.Mu>() {};
    }
}

