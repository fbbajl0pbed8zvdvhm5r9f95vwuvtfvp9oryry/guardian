package net.minecraft.util.datafix.optics.profunctors;

import com.google.common.reflect.TypeToken;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_5045468;
import net.minecraft.unmapped.C_5190407;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_6158535;
import net.minecraft.unmapped.C_7644056;
import net.minecraft.util.datafix.optics.Wander;

public interface TraversalP<P, Mu extends TraversalP.Mu> extends AffineP<P, Mu> {
    static <P, Proof extends TraversalP.Mu> TraversalP<P, Proof> m_3168009(C_5938125<Proof, P> c_5938125) {
        return (TraversalP<P, Proof>)c_5938125;
    }

    <S, T, A, B> C_0991312<P, S, T> m_6833635(Wander<S, T, A, B> wander, C_0991312<P, A, B> c_0991312);

    default <T, A, B> C_0991312<P, C_5938125<T, A>, C_5938125<T, B>> m_0090696(final C_5190407<T, ?> c_5190407, C_0991312<P, A, B> c_0991312) {
        return this.m_6833635(new Wander<C_5938125<T, A>, C_5938125<T, B>, A, B>() {
            @Override
            public <F> C_7644056<C_5938125<T, A>, C_5938125<F, C_5938125<T, B>>> m_8712408(C_5045468<F, ?> c_5045468, C_7644056<A, C_5938125<F, B>> c_7644056) {
                return c_5938125 -> c_5190407.m_9678962(c_5045468, c_7644056, c_5938125);
            }
        }, c_0991312);
    }

    @Override
    default <A, B, C> C_0991312<P, C_3327223<A, C>, C_3327223<B, C>> m_6743002(C_0991312<P, A, B> c_0991312) {
        return this.m_6966947(this.m_0090696(new C_3327223.C_9653301(), c_0991312), c_3327223 -> c_3327223, C_3327223::m_1722972);
    }

    @Override
    default <A, B, C> C_0991312<P, C_6158535<A, C>, C_6158535<B, C>> m_3253031(C_0991312<P, A, B> c_0991312) {
        return this.m_6966947(this.m_0090696(new C_6158535.C_4996989(), c_0991312), c_6158535 -> c_6158535, C_6158535::m_1375336);
    }

    interface Mu extends AffineP.Mu {
        TypeToken<TraversalP.Mu> f_4082553 = new TypeToken<TraversalP.Mu>() {};
    }
}

