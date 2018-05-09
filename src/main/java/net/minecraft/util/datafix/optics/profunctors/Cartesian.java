package net.minecraft.util.datafix.optics.profunctors;

import com.google.common.reflect.TypeToken;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_79245188;

public interface Cartesian<P, Mu extends Cartesian.Mu> extends Profunctor<P, Mu> {
    static <P, Proof extends Cartesian.Mu> Cartesian<P, Proof> m_31420530(C_79245188<Proof, P> c_79245188) {
        return (Cartesian<P, Proof>)c_79245188;
    }

    <A, B, C> C_33132821<P, C_16692459<A, C>, C_16692459<B, C>> m_96082902(C_33132821<P, A, B> c_33132821);

    interface Mu extends Profunctor.Mu {
        TypeToken<Cartesian.Mu> f_03517617 = new TypeToken<Cartesian.Mu>() {};
    }
}

