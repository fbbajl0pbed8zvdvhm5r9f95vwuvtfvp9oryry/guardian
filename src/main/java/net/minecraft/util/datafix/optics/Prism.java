package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import net.minecraft.unmapped.C_24124181;
import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_79245188;
import net.minecraft.unmapped.C_84040674;
import net.minecraft.util.datafix.optics.profunctors.Cocartesian;

public interface Prism<S, T, A, B> extends C_33132821<Prism.Mu<A, B>, S, T>, Optic<Cocartesian.Mu, S, T, A, B> {
    static <S, T, A, B> Prism<S, T, A, B> m_33163203(C_33132821<Prism.Mu<A, B>, S, T> c_33132821) {
        return (Prism<S, T, A, B>)c_33132821;
    }

    C_24124181<T, A> m_49127495(S object);

    T m_45145948(B object);

    @Override
    default <P> C_84040674<C_33132821<P, A, B>, C_33132821<P, S, T>> m_00377701(C_79245188<? extends Cocartesian.Mu, P> c_79245188) {
        Cocartesian<P, ? extends Cocartesian.Mu> cocartesian = Cocartesian.m_25526598(c_79245188);
        return c_33132821 -> cocartesian.m_65897059(
            cocartesian.m_63119268(c_33132821), this::m_49127495, c_24124181 -> c_24124181.m_85412209(Function.identity(), this::m_45145948)
        );
    }

    final class Instance<A2, B2> implements Cocartesian<Prism.Mu<A2, B2>, Cocartesian.Mu> {
        @Override
        public <A, B, C, D> C_84040674<C_33132821<Prism.Mu<A2, B2>, A, B>, C_33132821<Prism.Mu<A2, B2>, C, D>> m_55557483(
            Function<C, A> function, Function<B, D> function2
        ) {
            return c_33132821 -> Optics.m_33204709(
                object -> Prism.<S, T, A, B>m_33163203(c_33132821).m_49127495((S)function.apply((C)object)).m_56666845(function2),
                object -> (T)function2.apply(Prism.<S, B, A, B>m_33163203(c_33132821).m_45145948((B)object))
            );
        }

        @Override
        public <A, B, C> C_33132821<Prism.Mu<A2, B2>, C_24124181<A, C>, C_24124181<B, C>> m_85591951(C_33132821<Prism.Mu<A2, B2>, A, B> c_33132821) {
            Prism<A, B, A2, B2> prism = Prism.m_33163203(c_33132821);
            return Optics.m_33204709(
                c_24124181 -> c_24124181.m_85412209(
                    object -> (C_24124181<C_24124181<B, C>, A>)prism.m_49127495((A)object).m_56666845(C_24124181::m_30981803),
                    object -> C_24124181.m_30981803(C_24124181.m_35805582((C)object))
                ),
                object -> C_24124181.m_30981803(prism.m_45145948((B2)object))
            );
        }

        @Override
        public <A, B, C> C_33132821<Prism.Mu<A2, B2>, C_24124181<C, A>, C_24124181<C, B>> m_63119268(C_33132821<Prism.Mu<A2, B2>, A, B> c_33132821) {
            Prism<A, B, A2, B2> prism = Prism.m_33163203(c_33132821);
            return Optics.m_33204709(
                c_24124181 -> c_24124181.m_85412209(
                    object -> C_24124181.m_30981803(C_24124181.m_30981803((C)object)),
                    object -> (C_24124181<C_24124181<C, B>, A>)prism.m_49127495((A)object).m_56666845(C_24124181::m_35805582)
                ),
                object -> C_24124181.m_35805582(prism.m_45145948((B2)object))
            );
        }
    }

    final class Mu<A, B> {
    }
}

