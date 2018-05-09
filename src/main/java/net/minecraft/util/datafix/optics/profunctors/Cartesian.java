package net.minecraft.util.datafix.optics.profunctors;

import com.google.common.reflect.TypeToken;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_5938125;

public interface Cartesian<P, Mu extends Cartesian.Mu> extends Profunctor<P, Mu> {
    static <P, Proof extends Cartesian.Mu> Cartesian<P, Proof> m_5667844(C_5938125<Proof, P> c_5938125) {
        return (Cartesian<P, Proof>)c_5938125;
    }

    <A, B, C> C_0991312<P, C_3327223<A, C>, C_3327223<B, C>> m_6743002(C_0991312<P, A, B> c_0991312);

    interface Mu extends Profunctor.Mu {
        TypeToken<Cartesian.Mu> f_6357125 = new TypeToken<Cartesian.Mu>() {};
    }
}

