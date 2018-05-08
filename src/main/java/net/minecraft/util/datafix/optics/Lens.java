package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_79245188;
import net.minecraft.unmapped.C_84040674;
import net.minecraft.util.datafix.optics.profunctors.Cartesian;

public interface Lens<S, T, A, B> extends C_33132821<Lens.Mu<A, B>, S, T>, Optic<Cartesian.Mu, S, T, A, B> {
    static <S, T, A, B> Lens<S, T, A, B> m_18124682(C_33132821<Lens.Mu<A, B>, S, T> c_33132821) {
        return (Lens<S, T, A, B>)c_33132821;
    }

    static <S, T, A, B> Lens<S, T, A, B> m_87623399(C_33132821<Lens.Mu2<S, T>, B, A> c_33132821) {
        return ((Lens.Box)c_33132821).f_72615889;
    }

    static <S, T, A, B> C_33132821<Lens.Mu2<S, T>, B, A> m_14400152(Lens<S, T, A, B> lens) {
        return new Lens.Box<>(lens);
    }

    A m_82123335(S object);

    T m_94391484(B object, S object2);

    @Override
    default <P> C_84040674<C_33132821<P, A, B>, C_33132821<P, S, T>> m_00377701(C_79245188<? extends Cartesian.Mu, P> c_79245188) {
        Cartesian<P, ? extends Cartesian.Mu> cartesian = Cartesian.m_31420530(c_79245188);
        return c_33132821 -> cartesian.m_65897059(
            cartesian.m_96082902(c_33132821),
            object -> C_16692459.m_80240729(this.m_82123335(object), object),
            c_16692459 -> this.m_94391484((B)c_16692459.m_91473050(), (S)c_16692459.m_43755248())
        );
    }

    final class Box<S, T, A, B> implements C_33132821<Lens.Mu2<S, T>, B, A> {
        private final Lens<S, T, A, B> f_72615889;

        public Box(Lens<S, T, A, B> lens) {
            this.f_72615889 = lens;
        }
    }

    final class Instance<A2, B2> implements Cartesian<Lens.Mu<A2, B2>, Cartesian.Mu> {
        @Override
        public <A, B, C, D> C_84040674<C_33132821<Lens.Mu<A2, B2>, A, B>, C_33132821<Lens.Mu<A2, B2>, C, D>> m_55557483(
            Function<C, A> function, Function<B, D> function2
        ) {
            return c_33132821 -> Optics.m_75664779(
                object -> Lens.<S, T, A, B>m_18124682(c_33132821).m_82123335((S)function.apply((C)object)),
                (object, object2) -> (T)function2.apply(Lens.<S, B, A, B>m_18124682(c_33132821).m_94391484((B)object, (S)function.apply((C)object2)))
            );
        }

        @Override
        public <A, B, C> C_33132821<Lens.Mu<A2, B2>, C_16692459<A, C>, C_16692459<B, C>> m_96082902(C_33132821<Lens.Mu<A2, B2>, A, B> c_33132821) {
            return Optics.m_75664779(
                c_16692459 -> (A)Lens.m_18124682(c_33132821).m_82123335(c_16692459.m_91473050()),
                (object, c_16692459) -> C_16692459.m_80240729(
                    Lens.m_18124682(c_33132821).m_94391484((B2)object, c_16692459.m_91473050()), c_16692459.m_43755248()
                )
            );
        }

        @Override
        public <A, B, C> C_33132821<Lens.Mu<A2, B2>, C_16692459<C, A>, C_16692459<C, B>> m_87047176(C_33132821<Lens.Mu<A2, B2>, A, B> c_33132821) {
            return Optics.m_75664779(
                c_16692459 -> (A)Lens.m_18124682(c_33132821).m_82123335(c_16692459.m_43755248()),
                (object, c_16692459) -> C_16692459.m_80240729(
                    c_16692459.m_91473050(), Lens.m_18124682(c_33132821).m_94391484((B2)object, c_16692459.m_43755248())
                )
            );
        }
    }

    final class Mu<A, B> {
    }

    final class Mu2<S, T> {
    }
}

