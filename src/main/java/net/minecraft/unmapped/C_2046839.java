package net.minecraft.unmapped;

import java.util.function.Function;
import net.minecraft.util.datafix.optics.Optic;
import net.minecraft.util.datafix.optics.profunctors.Cocartesian;

public interface C_2046839<S, T, A, B> extends C_0991312<Object<A, B>, S, T>, Optic<Cocartesian.Mu, S, T, A, B> {
    C_6158535<T, A> m_3210407(S object);

    T m_8354018(B object);

    @Override
    default <P> C_7644056<C_0991312<P, A, B>, C_0991312<P, S, T>> eval(C_5938125<? extends Cocartesian.Mu, P> c_5938125) {
        Cocartesian<P, ? extends Cocartesian.Mu> cocartesian = Cocartesian.m_5828744(c_5938125);
        return c_0991312 -> cocartesian.m_6966947(
            cocartesian.m_7624308(c_0991312), this::m_3210407, c_6158535 -> c_6158535.m_5023407(Function.identity(), this::m_8354018)
        );
    }
}

