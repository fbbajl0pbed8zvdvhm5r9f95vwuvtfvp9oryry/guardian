package net.minecraft.util.datafix.optics.profunctors;

import com.google.common.reflect.TypeToken;
import net.minecraft.unmapped.C_09239106;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_24124181;
import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_43185448;
import net.minecraft.unmapped.C_79245188;
import net.minecraft.unmapped.C_84040674;
import net.minecraft.util.datafix.optics.Wander;

public interface TraversalP<P, Mu extends TraversalP.Mu> extends AffineP<P, Mu> {
    static <P, Proof extends TraversalP.Mu> TraversalP<P, Proof> m_33569331(C_79245188<Proof, P> c_79245188) {
        return (TraversalP<P, Proof>)c_79245188;
    }

    <S, T, A, B> C_33132821<P, S, T> m_46155858(Wander<S, T, A, B> wander, C_33132821<P, A, B> c_33132821);

    default <T, A, B> C_33132821<P, C_79245188<T, A>, C_79245188<T, B>> m_41080505(final C_09239106<T, ?> c_09239106, C_33132821<P, A, B> c_33132821) {
        return this.m_46155858(
            new Wander<C_79245188<T, A>, C_79245188<T, B>, A, B>() {
                @Override
                public <F> C_84040674<C_79245188<T, A>, C_79245188<F, C_79245188<T, B>>> m_23089869(
                    C_43185448<F, ?> c_43185448, C_84040674<A, C_79245188<F, B>> c_84040674
                ) {
                    return c_79245188 -> c_09239106.m_31355264(c_43185448, c_84040674, c_79245188);
                }
            },
            c_33132821
        );
    }

    @Override
    default <A, B, C> C_33132821<P, C_16692459<A, C>, C_16692459<B, C>> m_96082902(C_33132821<P, A, B> c_33132821) {
        return this.m_65897059(this.m_41080505(new C_16692459.C_33740105(), c_33132821), c_16692459 -> c_16692459, C_16692459::m_30210734);
    }

    @Override
    default <A, B, C> C_33132821<P, C_24124181<A, C>, C_24124181<B, C>> m_85591951(C_33132821<P, A, B> c_33132821) {
        return this.m_65897059(this.m_41080505(new C_24124181.C_17080526(), c_33132821), c_24124181 -> c_24124181, C_24124181::m_36759376);
    }

    default FunctorProfunctor<Object, P, FunctorProfunctor.Mu<Object>> m_77229959() {
        return new FunctorProfunctor<Object, P, FunctorProfunctor.Mu<Object>>() {
            @Override
            public <A, B, F> C_33132821<P, C_79245188<F, A>, C_79245188<F, B>> m_20076849(
                C_79245188<? extends Object, F> c_79245188, C_33132821<P, A, B> c_33132821
            ) {
                return TraversalP.this.m_41080505(C_09239106.m_18756520(c_79245188), c_33132821);
            }
        };
    }

    interface Mu extends AffineP.Mu {
        TypeToken<TraversalP.Mu> f_62211163 = new TypeToken<TraversalP.Mu>() {};
    }
}

