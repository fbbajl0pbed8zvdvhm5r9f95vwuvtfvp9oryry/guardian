package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_24124181;
import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_79245188;
import net.minecraft.unmapped.C_84040674;
import net.minecraft.util.datafix.optics.profunctors.AffineP;
import net.minecraft.util.datafix.optics.profunctors.Cartesian;
import net.minecraft.util.datafix.optics.profunctors.Cocartesian;

public interface Affine<S, T, A, B> extends C_33132821<Affine.Mu<A, B>, S, T>, Optic<AffineP.Mu, S, T, A, B> {
    static <S, T, A, B> Affine<S, T, A, B> m_37142475(C_33132821<Affine.Mu<A, B>, S, T> c_33132821) {
        return (Affine<S, T, A, B>)c_33132821;
    }

    C_24124181<T, A> m_95169670(S object);

    T m_14711103(B object, S object2);

    @Override
    default <P> C_84040674<C_33132821<P, A, B>, C_33132821<P, S, T>> m_00377701(C_79245188<? extends AffineP.Mu, P> c_79245188) {
        Cartesian<P, ? extends AffineP.Mu> cartesian = Cartesian.m_31420530(c_79245188);
        Cocartesian<P, ? extends AffineP.Mu> cocartesian = Cocartesian.m_25526598(c_79245188);
        return c_33132821 -> cartesian.m_65897059(
            cocartesian.m_85591951(
                cartesian.m_90017703(cartesian.m_96082902(c_33132821), c_16692459 -> (B)this.m_14711103((B)c_16692459.m_91473050(), (S)c_16692459.m_43755248()))
            ),
            object -> this.m_95169670(object).m_85412209(C_24124181::m_35805582, object2 -> C_24124181.m_30981803(C_16692459.m_80240729(object2, object))),
            c_24124181 -> c_24124181.m_85412209(Function.identity(), Function.identity())
        );
    }

    final class Instance<A2, B2> implements AffineP<Affine.Mu<A2, B2>, AffineP.Mu> {
        @Override
        public <A, B, C, D> C_84040674<C_33132821<Affine.Mu<A2, B2>, A, B>, C_33132821<Affine.Mu<A2, B2>, C, D>> m_55557483(
            Function<C, A> function, Function<B, D> function2
        ) {
            return c_33132821 -> Optics.m_52381840(
                object -> Affine.<S, T, A, B>m_37142475(c_33132821).m_95169670((S)function.apply((C)object)).m_56666845(function2),
                (object, object2) -> (T)function2.apply(Affine.<S, B, A, B>m_37142475(c_33132821).m_14711103((B)object, (S)function.apply((C)object2)))
            );
        }

        @Override
        public <A, B, C> C_33132821<Affine.Mu<A2, B2>, C_16692459<A, C>, C_16692459<B, C>> m_96082902(C_33132821<Affine.Mu<A2, B2>, A, B> c_33132821) {
            Affine<A, B, A2, B2> affine = Affine.m_37142475(c_33132821);
            return Optics.m_52381840(
                c_16692459 -> affine.m_95169670(c_16692459.m_91473050())
                    .m_63801588(object -> (C_16692459<B, C>)C_16692459.m_80240729((B)object, c_16692459.m_43755248()), Function.identity()),
                (object, c_16692459) -> C_16692459.m_80240729(affine.m_14711103((B2)object, c_16692459.m_91473050()), c_16692459.m_43755248())
            );
        }

        @Override
        public <A, B, C> C_33132821<Affine.Mu<A2, B2>, C_16692459<C, A>, C_16692459<C, B>> m_87047176(C_33132821<Affine.Mu<A2, B2>, A, B> c_33132821) {
            Affine<A, B, A2, B2> affine = Affine.m_37142475(c_33132821);
            return Optics.m_52381840(
                c_16692459 -> affine.m_95169670(c_16692459.m_43755248())
                    .m_63801588(object -> (C_16692459<C, B>)C_16692459.m_80240729((C)c_16692459.m_91473050(), object), Function.identity()),
                (object, c_16692459) -> C_16692459.m_80240729(c_16692459.m_91473050(), affine.m_14711103((B2)object, c_16692459.m_43755248()))
            );
        }

        @Override
        public <A, B, C> C_33132821<Affine.Mu<A2, B2>, C_24124181<A, C>, C_24124181<B, C>> m_85591951(C_33132821<Affine.Mu<A2, B2>, A, B> c_33132821) {
            Affine<A, B, A2, B2> affine = Affine.m_37142475(c_33132821);
            return Optics.m_52381840(
                c_24124181 -> c_24124181.m_85412209(
                    object -> (C_24124181<C_24124181<B, C>, A>)affine.m_95169670((A)object).m_56666845(C_24124181::m_30981803),
                    object -> C_24124181.m_30981803(C_24124181.m_35805582((C)object))
                ),
                (object, c_24124181) -> c_24124181.m_85412209(
                    object2 -> C_24124181.m_30981803(affine.m_14711103((B2)object, (A)object2)), C_24124181::m_35805582
                )
            );
        }

        @Override
        public <A, B, C> C_33132821<Affine.Mu<A2, B2>, C_24124181<C, A>, C_24124181<C, B>> m_63119268(C_33132821<Affine.Mu<A2, B2>, A, B> c_33132821) {
            Affine<A, B, A2, B2> affine = Affine.m_37142475(c_33132821);
            return Optics.m_52381840(
                c_24124181 -> c_24124181.m_85412209(
                    object -> C_24124181.m_30981803(C_24124181.m_30981803((C)object)),
                    object -> (C_24124181<C_24124181<C, B>, A>)affine.m_95169670((A)object).m_56666845(C_24124181::m_35805582)
                ),
                (object, c_24124181) -> c_24124181.m_85412209(
                    C_24124181::m_30981803, object2 -> C_24124181.m_35805582(affine.m_14711103((B2)object, (A)object2))
                )
            );
        }
    }

    final class Mu<A, B> {
    }
}

