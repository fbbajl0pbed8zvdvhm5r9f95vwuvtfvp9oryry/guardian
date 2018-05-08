package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_6158535;
import net.minecraft.unmapped.C_7644056;
import net.minecraft.util.datafix.optics.profunctors.Cocartesian;

public interface Prism<S, T, A, B> extends C_0991312<Prism.Mu<A, B>, S, T>, Optic<Cocartesian.Mu, S, T, A, B> {
    static <S, T, A, B> Prism<S, T, A, B> unbox(C_0991312<Prism.Mu<A, B>, S, T> c_0991312) {
        return (Prism<S, T, A, B>)c_0991312;
    }

    C_6158535<T, A> match(S object);

    T build(B object);

    @Override
    default <P> C_7644056<C_0991312<P, A, B>, C_0991312<P, S, T>> eval(C_5938125<? extends Cocartesian.Mu, P> c_5938125) {
        Cocartesian<P, ? extends Cocartesian.Mu> cocartesian = Cocartesian.unbox(c_5938125);
        return c_0991312 -> cocartesian.dimap(cocartesian.right(c_0991312), this::match, c_6158535 -> c_6158535.m_5023407(Function.identity(), this::build));
    }

    final class Instance<A2, B2> implements Cocartesian<Prism.Mu<A2, B2>, Cocartesian.Mu> {
        @Override
        public <A, B, C, D> C_7644056<C_0991312<Prism.Mu<A2, B2>, A, B>, C_0991312<Prism.Mu<A2, B2>, C, D>> dimap(
            Function<C, A> function, Function<B, D> function2
        ) {
            return c_0991312 -> Optics.prism(
                object -> Prism.<S, T, A, B>unbox(c_0991312).match((S)function.apply((C)object)).m_4062417(function2),
                object -> (T)function2.apply(Prism.<S, B, A, B>unbox(c_0991312).build((B)object))
            );
        }

        @Override
        public <A, B, C> C_0991312<Prism.Mu<A2, B2>, C_6158535<A, C>, C_6158535<B, C>> left(C_0991312<Prism.Mu<A2, B2>, A, B> c_0991312) {
            Prism<A, B, A2, B2> prism = Prism.unbox(c_0991312);
            return Optics.prism(
                c_6158535 -> c_6158535.m_5023407(
                    object -> (C_6158535<C_6158535<B, C>, A>)prism.match((A)object).m_4062417(C_6158535::m_2008699),
                    object -> C_6158535.m_2008699(C_6158535.m_8444405((C)object))
                ),
                object -> C_6158535.m_2008699(prism.build((B2)object))
            );
        }

        @Override
        public <A, B, C> C_0991312<Prism.Mu<A2, B2>, C_6158535<C, A>, C_6158535<C, B>> right(C_0991312<Prism.Mu<A2, B2>, A, B> c_0991312) {
            Prism<A, B, A2, B2> prism = Prism.unbox(c_0991312);
            return Optics.prism(
                c_6158535 -> c_6158535.m_5023407(
                    object -> C_6158535.m_2008699(C_6158535.m_2008699((C)object)),
                    object -> (C_6158535<C_6158535<C, B>, A>)prism.match((A)object).m_4062417(C_6158535::m_8444405)
                ),
                object -> C_6158535.m_8444405(prism.build((B2)object))
            );
        }
    }

    final class Mu<A, B> {
    }
}

