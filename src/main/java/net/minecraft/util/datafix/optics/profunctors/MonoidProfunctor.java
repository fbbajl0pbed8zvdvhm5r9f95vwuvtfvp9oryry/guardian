package net.minecraft.util.datafix.optics.profunctors;

import java.util.function.Supplier;
import net.minecraft.unmapped.C_33132821;
import net.minecraft.util.datafix.optics.Procompose;

public interface MonoidProfunctor<P, Mu extends MonoidProfunctor.Mu> extends Profunctor<P, Mu> {
    <A, B> C_33132821<P, A, B> m_43004939(C_33132821<Object, A, B> c_33132821);

    <A, B> C_33132821<P, A, B> m_80004595(C_33132821<Procompose.Mu<P, P>, A, B> c_33132821);

    default <A, B, C> C_33132821<P, A, C> m_06451943(C_33132821<P, B, C> c_33132821, Supplier<C_33132821<P, A, B>> supplier) {
        return this.m_80004595(new Procompose<>(supplier, c_33132821));
    }

    interface Mu extends Profunctor.Mu {
    }
}

