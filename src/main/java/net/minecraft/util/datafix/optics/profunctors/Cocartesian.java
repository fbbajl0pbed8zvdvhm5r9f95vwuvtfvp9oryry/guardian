package net.minecraft.util.datafix.optics.profunctors;

import com.google.common.reflect.TypeToken;
import net.minecraft.unmapped.C_04721169;
import net.minecraft.unmapped.C_24124181;
import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_79245188;

public interface Cocartesian<P, Mu extends Cocartesian.Mu> extends Profunctor<P, Mu> {
    static <P, Proof extends Cocartesian.Mu> Cocartesian<P, Proof> m_25526598(C_79245188<Proof, P> c_79245188) {
        return (Cocartesian<P, Proof>)c_79245188;
    }

    <A, B, C> C_33132821<P, C_24124181<A, C>, C_24124181<B, C>> m_85591951(C_33132821<P, A, B> c_33132821);

    default <A, B, C> C_33132821<P, C_24124181<C, A>, C_24124181<C, B>> m_63119268(C_33132821<P, A, B> c_33132821) {
        return this.m_65897059(this.m_85591951(c_33132821), C_24124181::m_00549414, C_24124181::m_00549414);
    }

    default FunctorProfunctor<Object, P, FunctorProfunctor.Mu<Object>> m_85363867() {
        return new FunctorProfunctor<Object, P, FunctorProfunctor.Mu<Object>>() {
            @Override
            public <A, B, F> C_33132821<P, C_79245188<F, A>, C_79245188<F, B>> m_20076849(
                C_79245188<? extends Object, F> c_79245188, C_33132821<P, A, B> c_33132821
            ) {
                return this.m_31519163(C_04721169.m_93676791(c_79245188), c_33132821);
            }

            private <A, B, F, C> C_33132821<P, C_79245188<F, A>, C_79245188<F, B>> m_31519163(C_04721169<F, C, ?> c_04721169, C_33132821<P, A, B> c_33132821) {
                return Cocartesian.this.m_65897059(
                    Cocartesian.this.m_85591951(c_33132821), c_79245188 -> C_24124181.m_36759376(c_04721169.m_76176366(c_79245188)), c_04721169::m_85843596
                );
            }
        };
    }

    interface Mu extends Profunctor.Mu {
        TypeToken<Cocartesian.Mu> f_31688131 = new TypeToken<Cocartesian.Mu>() {};
    }
}

