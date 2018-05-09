package net.minecraft.unmapped;

import java.util.function.Function;
import net.minecraft.util.datafix.optics.Optic;
import net.minecraft.util.datafix.optics.profunctors.Cocartesian;

public interface C_82747669<S, T, A, B> extends C_33132821<Object<A, B>, S, T>, Optic<Cocartesian.Mu, S, T, A, B> {
    C_24124181<T, A> m_49127495(S object);

    T m_45145948(B object);

    @Override
    default <P> C_84040674<C_33132821<P, A, B>, C_33132821<P, S, T>> m_00377701(C_79245188<? extends Cocartesian.Mu, P> c_79245188) {
        Cocartesian<P, ? extends Cocartesian.Mu> cocartesian = Cocartesian.m_25526598(c_79245188);
        return c_33132821 -> cocartesian.m_65897059(
            cocartesian.m_63119268(c_33132821), this::m_49127495, c_24124181 -> c_24124181.m_85412209(Function.identity(), this::m_45145948)
        );
    }
}

