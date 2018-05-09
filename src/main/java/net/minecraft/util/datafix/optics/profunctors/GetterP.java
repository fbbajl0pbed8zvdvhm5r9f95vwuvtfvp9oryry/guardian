package net.minecraft.util.datafix.optics.profunctors;

import java.util.function.Function;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_2470221;
import net.minecraft.unmapped.C_5938125;

public interface GetterP<P, Mu> extends C_2470221<P, Mu>, Profunctor<P, Mu> {
    static <P, Proof> GetterP<P, Proof> m_7231769(C_5938125<Proof, P> c_5938125) {
        return (GetterP<P, Proof>)c_5938125;
    }

    default <A, B, C> C_0991312<P, C, A> m_5821670(C_0991312<P, C, B> c_0991312) {
        return this.m_1415171(() -> this.m_1929770(c_0991312, object -> (Void)null), Function.identity(), object -> null);
    }
}

