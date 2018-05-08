package net.minecraft.util.datafix.optics.profunctors;

import com.google.common.reflect.TypeToken;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_6110476;

public interface Cartesian<P, Mu extends Cartesian.Mu> extends Profunctor<P, Mu> {
    static <P, Proof extends Cartesian.Mu> Cartesian<P, Proof> unbox(C_5938125<Proof, P> c_5938125) {
        return (Cartesian<P, Proof>)c_5938125;
    }

    <A, B, C> C_0991312<P, C_3327223<A, C>, C_3327223<B, C>> first(C_0991312<P, A, B> c_0991312);

    default <A, B, C> C_0991312<P, C_3327223<C, A>, C_3327223<C, B>> second(C_0991312<P, A, B> c_0991312) {
        return this.dimap(this.first(c_0991312), C_3327223::m_6942445, C_3327223::m_6942445);
    }

    default FunctorProfunctor<Object, P, FunctorProfunctor.Mu<Object>> toFP2() {
        return new FunctorProfunctor<Object, P, FunctorProfunctor.Mu<Object>>() {
            @Override
            public <A, B, F> C_0991312<P, C_5938125<F, A>, C_5938125<F, B>> distribute(C_5938125<? extends Object, F> c_5938125, C_0991312<P, A, B> c_0991312) {
                return this.cap(C_6110476.m_1599921(c_5938125), c_0991312);
            }

            private <A, B, F, C> C_0991312<P, C_5938125<F, A>, C_5938125<F, B>> cap(C_6110476<F, C, ?> c_6110476, C_0991312<P, A, B> c_0991312) {
                return Cartesian.this.dimap(
                    Cartesian.this.first(c_0991312), c_5938125 -> C_3327223.m_1722972(c_6110476.m_4131799(c_5938125)), c_6110476::m_3317346
                );
            }
        };
    }

    interface Mu extends Profunctor.Mu {
        TypeToken<Cartesian.Mu> TYPE_TOKEN = new TypeToken<Cartesian.Mu>() {};
    }
}

