package net.minecraft.util.datafix.optics.profunctors;

import com.google.common.reflect.TypeToken;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_6158535;

public interface Cocartesian<P, Mu extends Cocartesian.Mu> extends Profunctor<P, Mu> {
    static <P, Proof extends Cocartesian.Mu> Cocartesian<P, Proof> m_5828744(C_5938125<Proof, P> c_5938125) {
        return (Cocartesian<P, Proof>)c_5938125;
    }

    <A, B, C> C_0991312<P, C_6158535<A, C>, C_6158535<B, C>> m_3253031(C_0991312<P, A, B> c_0991312);

    default <A, B, C> C_0991312<P, C_6158535<C, A>, C_6158535<C, B>> m_7624308(C_0991312<P, A, B> c_0991312) {
        return this.m_6966947(this.m_3253031(c_0991312), C_6158535::m_1197189, C_6158535::m_1197189);
    }

    interface Mu extends Profunctor.Mu {
        TypeToken<Cocartesian.Mu> f_4765986 = new TypeToken<Cocartesian.Mu>() {};
    }
}

