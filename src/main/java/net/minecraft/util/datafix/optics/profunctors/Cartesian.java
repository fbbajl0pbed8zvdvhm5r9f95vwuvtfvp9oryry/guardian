package net.minecraft.util.datafix.optics.profunctors;

import com.google.common.reflect.TypeToken;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_79245188;
import net.minecraft.unmapped.C_83067201;

public interface Cartesian<P, Mu extends Cartesian.Mu> extends Profunctor<P, Mu> {
    static <P, Proof extends Cartesian.Mu> Cartesian<P, Proof> m_31420530(C_79245188<Proof, P> c_79245188) {
        return (Cartesian<P, Proof>)c_79245188;
    }

    <A, B, C> C_33132821<P, C_16692459<A, C>, C_16692459<B, C>> m_96082902(C_33132821<P, A, B> c_33132821);

    default <A, B, C> C_33132821<P, C_16692459<C, A>, C_16692459<C, B>> m_87047176(C_33132821<P, A, B> c_33132821) {
        return this.m_65897059(this.m_96082902(c_33132821), C_16692459::m_45052852, C_16692459::m_45052852);
    }

    default FunctorProfunctor<Object, P, FunctorProfunctor.Mu<Object>> m_24253651() {
        return new FunctorProfunctor<Object, P, FunctorProfunctor.Mu<Object>>() {
            @Override
            public <A, B, F> C_33132821<P, C_79245188<F, A>, C_79245188<F, B>> m_20076849(
                C_79245188<? extends Object, F> c_79245188, C_33132821<P, A, B> c_33132821
            ) {
                return this.m_59478406(C_83067201.m_43197859(c_79245188), c_33132821);
            }

            private <A, B, F, C> C_33132821<P, C_79245188<F, A>, C_79245188<F, B>> m_59478406(C_83067201<F, C, ?> c_83067201, C_33132821<P, A, B> c_33132821) {
                return Cartesian.this.m_65897059(
                    Cartesian.this.m_96082902(c_33132821), c_79245188 -> C_16692459.m_30210734(c_83067201.m_39774221(c_79245188)), c_83067201::m_78114866
                );
            }
        };
    }

    interface Mu extends Profunctor.Mu {
        TypeToken<Cartesian.Mu> f_03517617 = new TypeToken<Cartesian.Mu>() {};
    }
}

