package net.minecraft.util.datafix.optics.profunctors;

import com.google.common.reflect.TypeToken;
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

    interface Mu extends Profunctor.Mu {
        TypeToken<Cocartesian.Mu> f_31688131 = new TypeToken<Cocartesian.Mu>() {};
    }
}

