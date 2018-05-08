package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_7644056;
import net.minecraft.util.datafix.optics.profunctors.Profunctor;

public interface Adapter<S, T, A, B> extends C_0991312<Adapter.Mu<A, B>, S, T>, Optic<Profunctor.Mu, S, T, A, B> {
    static <S, T, A, B> Adapter<S, T, A, B> unbox(C_0991312<Adapter.Mu<A, B>, S, T> c_0991312) {
        return (Adapter<S, T, A, B>)c_0991312;
    }

    A from(S object);

    T m_1943482(B object);

    @Override
    default <P> C_7644056<C_0991312<P, A, B>, C_0991312<P, S, T>> eval(C_5938125<? extends Profunctor.Mu, P> c_5938125) {
        Profunctor<P, ? extends Profunctor.Mu> profunctor = Profunctor.unbox(c_5938125);
        return c_0991312 -> profunctor.dimap(c_0991312, this::from, this::m_1943482);
    }

    final class Instance<A2, B2> implements Profunctor<Adapter.Mu<A2, B2>, Profunctor.Mu> {
        @Override
        public <A, B, C, D> C_7644056<C_0991312<Adapter.Mu<A2, B2>, A, B>, C_0991312<Adapter.Mu<A2, B2>, C, D>> dimap(
            Function<C, A> function, Function<B, D> function2
        ) {
            return c_0991312 -> Optics.adapter(
                object -> Adapter.<S, T, A, B>unbox(c_0991312).from((S)function.apply((C)object)),
                object -> (T)function2.apply(Adapter.<S, B, A, B>unbox(c_0991312).m_1943482((B)object))
            );
        }
    }

    final class Mu<A, B> {
    }
}

