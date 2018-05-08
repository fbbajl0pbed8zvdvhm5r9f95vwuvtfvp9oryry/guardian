package net.minecraft.util.datafix.optics;

import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_24124181;
import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_43185448;
import net.minecraft.unmapped.C_79245188;
import net.minecraft.unmapped.C_84040674;
import net.minecraft.util.datafix.optics.profunctors.AffineP;
import net.minecraft.util.datafix.optics.profunctors.Cartesian;
import net.minecraft.util.datafix.optics.profunctors.Cocartesian;
import net.minecraft.util.datafix.optics.profunctors.GetterP;
import net.minecraft.util.datafix.optics.profunctors.Profunctor;
import net.minecraft.util.datafix.optics.profunctors.TraversalP;

public abstract class Optics {
    public static <S, T, A, B> Adapter<S, T, A, B> m_16407638(Optic<? super Profunctor.Mu, S, T, A, B> optic) {
        C_84040674<C_33132821<Adapter.Mu<A, B>, A, B>, C_33132821<Adapter.Mu<A, B>, S, T>> c_84040674 = optic.m_00377701(new Adapter.Instance());
        return Adapter.m_45945934(c_84040674.apply(m_61431314(Function.identity(), Function.identity())));
    }

    public static <S, T, A, B> Lens<S, T, A, B> m_07308856(Optic<? super Cartesian.Mu, S, T, A, B> optic) {
        C_84040674<C_33132821<Lens.Mu<A, B>, A, B>, C_33132821<Lens.Mu<A, B>, S, T>> c_84040674 = optic.m_00377701(new Lens.Instance());
        return Lens.m_18124682(c_84040674.apply(m_75664779(Function.identity(), (object, object2) -> object)));
    }

    public static <S, T, A, B> Prism<S, T, A, B> m_16646203(Optic<? super Cocartesian.Mu, S, T, A, B> optic) {
        C_84040674<C_33132821<Prism.Mu<A, B>, A, B>, C_33132821<Prism.Mu<A, B>, S, T>> c_84040674 = optic.m_00377701(new Prism.Instance());
        return Prism.m_33163203(c_84040674.apply(m_33204709(C_24124181::m_35805582, Function.identity())));
    }

    public static <S, T, A, B> Affine<S, T, A, B> m_51001989(Optic<? super AffineP.Mu, S, T, A, B> optic) {
        C_84040674<C_33132821<Affine.Mu<A, B>, A, B>, C_33132821<Affine.Mu<A, B>, S, T>> c_84040674 = optic.m_00377701(new Affine.Instance());
        return Affine.m_37142475(c_84040674.apply(m_52381840(C_24124181::m_35805582, (object, object2) -> object)));
    }

    public static <S, T, A, B> Getter<S, T, A, B> m_47492595(Optic<? super GetterP.Mu, S, T, A, B> optic) {
        C_84040674<C_33132821<Getter.Mu<A, B>, A, B>, C_33132821<Getter.Mu<A, B>, S, T>> c_84040674 = optic.m_00377701(new Getter.Instance());
        return Getter.m_15748772(c_84040674.apply(m_84803602(Function.identity())));
    }

    public static <S, T, A, B> Traversal<S, T, A, B> m_50759866(Optic<? super TraversalP.Mu, S, T, A, B> optic) {
        C_84040674<C_33132821<Traversal.Mu<A, B>, A, B>, C_33132821<Traversal.Mu<A, B>, S, T>> c_84040674 = optic.m_00377701(new Traversal.Instance());
        return Traversal.m_42438518(c_84040674.apply(new Traversal<A, B, A, B>() {
            @Override
            public <F> C_84040674<A, C_79245188<F, B>> m_23089869(C_43185448<F, ?> c_43185448, C_84040674<A, C_79245188<F, B>> c_84040674x) {
                return c_84040674x;
            }
        }));
    }

    static <S, T, A, B, F> Lens<S, T, C_16692459<F, A>, B> m_52955431(Lens<S, ?, F, ?> lens, Lens<S, T, A, B> lens2) {
        return m_75664779(object -> C_16692459.m_80240729(lens.m_82123335(object), lens2.m_82123335(object)), lens2::m_94391484);
    }

    public static <S, T> Adapter<S, T, S, T> m_22073860() {
        return new IdAdapter<>();
    }

    public static <S, T, A, B> Adapter<S, T, A, B> m_61431314(final Function<S, A> function, final Function<B, T> function2) {
        return new Adapter<S, T, A, B>() {
            @Override
            public A m_62128369(S object) {
                return function.apply(object);
            }

            @Override
            public T m_50320975(B object) {
                return function2.apply(object);
            }
        };
    }

    public static <S, T, A, B> Lens<S, T, A, B> m_75664779(final Function<S, A> function, final BiFunction<B, S, T> biFunction) {
        return new Lens<S, T, A, B>() {
            @Override
            public A m_82123335(S object) {
                return function.apply(object);
            }

            @Override
            public T m_94391484(B object, S object2) {
                return biFunction.apply(object, object2);
            }
        };
    }

    public static <S, T, A, B> Prism<S, T, A, B> m_33204709(final Function<S, C_24124181<T, A>> function, final Function<B, T> function2) {
        return new Prism<S, T, A, B>() {
            @Override
            public C_24124181<T, A> m_49127495(S object) {
                return function.apply(object);
            }

            @Override
            public T m_45145948(B object) {
                return function2.apply(object);
            }
        };
    }

    public static <S, T, A, B> Affine<S, T, A, B> m_52381840(final Function<S, C_24124181<T, A>> function, final BiFunction<B, S, T> biFunction) {
        return new Affine<S, T, A, B>() {
            @Override
            public C_24124181<T, A> m_95169670(S object) {
                return function.apply(object);
            }

            @Override
            public T m_14711103(B object, S object2) {
                return biFunction.apply(object, object2);
            }
        };
    }

    public static <S, T, A, B> Getter<S, T, A, B> m_84803602(Function<S, A> function) {
        return function::apply;
    }

    public static <R, A, B> Forget<R, A, B> m_40445910(Function<A, R> function) {
        return function::apply;
    }

    public static <R, A, B> ForgetOpt<R, A, B> m_49439305(Function<A, Optional<R>> function) {
        return function::apply;
    }

    public static <R, A, B> ForgetE<R, A, B> m_53968379(Function<A, C_24124181<B, R>> function) {
        return function::apply;
    }

    public static <R, A, B> ReForget<R, A, B> m_06003517(Function<R, B> function) {
        return function::apply;
    }

    public static <S, T, A, B> Grate<S, T, A, B> m_13237954(C_84040674<C_84040674<C_84040674<S, A>, B>, T> c_84040674) {
        return c_84040674::apply;
    }

    public static <R, A, B> ReForgetEP<R, A, B> m_41455508(final String string, final Function<C_24124181<A, C_16692459<A, R>>, B> function) {
        return new ReForgetEP<R, A, B>() {
            @Override
            public B m_91530248(C_24124181<A, C_16692459<A, R>> c_24124181) {
                return function.apply(c_24124181);
            }

            @Override
            public String toString() {
                return "ReForgetEP_" + string;
            }
        };
    }

    public static <R, A, B> ReForgetE<R, A, B> m_48783019(final String string, final Function<C_24124181<A, R>, B> function) {
        return new ReForgetE<R, A, B>() {
            @Override
            public B m_47361034(C_24124181<A, R> c_24124181) {
                return function.apply(c_24124181);
            }

            @Override
            public String toString() {
                return "ReForgetE_" + string;
            }
        };
    }

    public static <R, A, B> ReForgetP<R, A, B> m_21328732(final String string, final BiFunction<A, R, B> biFunction) {
        return new ReForgetP<R, A, B>() {
            @Override
            public B m_12152099(A object, R object2) {
                return biFunction.apply(object, object2);
            }

            @Override
            public String toString() {
                return "ReForgetP_" + string;
            }
        };
    }

    public static <R, A, B> ReForgetC<R, A, B> m_61247991(final String string, final C_24124181<Function<R, B>, BiFunction<A, R, B>> c_24124181) {
        return new ReForgetC<R, A, B>() {
            @Override
            public C_24124181<Function<R, B>, BiFunction<A, R, B>> m_74564700() {
                return c_24124181;
            }

            @Override
            public String toString() {
                return "ReForgetC_" + string;
            }
        };
    }

    public static <I, J, X> PStore<I, J, X> m_01222742(final Function<J, X> function, final Supplier<I> supplier) {
        return new PStore<I, J, X>() {
            @Override
            public X m_16999129(J object) {
                return function.apply(object);
            }

            @Override
            public I m_00734487() {
                return supplier.get();
            }
        };
    }

    public static <A, B> C_84040674<A, B> m_12628033(C_33132821<Object, A, B> c_33132821) {
        return C_84040674.m_76958862(c_33132821);
    }

    public static <A, B> C_84040674<A, B> m_57778263(Function<A, B> function) {
        return C_84040674.m_98028980(function);
    }

    public static <F, G, F2> Proj1<F, G, F2> m_41329149() {
        return new Proj1<>();
    }

    public static <F, G, G2> Proj2<F, G, G2> m_86062014() {
        return new Proj2<>();
    }

    public static <F, G, F2> Inj1<F, G, F2> m_67855281() {
        return new Inj1<>();
    }

    public static <F, G, G2> Inj2<F, G, G2> m_98406416() {
        return new Inj2<>();
    }

    public static <F, G, F2, G2, A, B> Lens<C_24124181<F, G>, C_24124181<F2, G2>, A, B> m_94596260(Lens<F, F2, A, B> lens, Lens<G, G2, A, B> lens2) {
        return m_75664779(
            c_24124181 -> c_24124181.m_85412209(lens::m_82123335, lens2::m_82123335),
            (object, c_24124181) -> c_24124181.m_63801588(object2 -> lens.m_94391484((B)object, (F)object2), object2 -> lens2.m_94391484((B)object, (G)object2))
        );
    }

    public static <F, G, F2, G2, A, B> Affine<C_24124181<F, G>, C_24124181<F2, G2>, A, B> m_64120303(Affine<F, F2, A, B> affine, Affine<G, G2, A, B> affine2) {
        return m_52381840(
            c_24124181 -> c_24124181.m_85412209(
                object -> affine.m_95169670((F)object).m_56666845(C_24124181::m_30981803),
                object -> affine2.m_95169670((G)object).m_56666845(C_24124181::m_35805582)
            ),
            (object, c_24124181) -> c_24124181.m_63801588(
                object2 -> affine.m_14711103((B)object, (F)object2), object2 -> affine2.m_14711103((B)object, (G)object2)
            )
        );
    }

    public static <F, G, F2, G2, A, B> Traversal<C_24124181<F, G>, C_24124181<F2, G2>, A, B> m_19844829(
        final Traversal<F, F2, A, B> traversal, final Traversal<G, G2, A, B> traversal2
    ) {
        return new Traversal<C_24124181<F, G>, C_24124181<F2, G2>, A, B>() {
            @Override
            public <FT> C_84040674<C_24124181<F, G>, C_79245188<FT, C_24124181<F2, G2>>> m_23089869(
                C_43185448<FT, ?> c_43185448, C_84040674<A, C_79245188<FT, B>> c_84040674
            ) {
                return c_24124181 -> c_24124181.m_85412209(
                    object -> c_43185448.m_41991299(C_24124181::m_30981803, traversal.m_23089869(c_43185448, c_84040674).apply((F)object)),
                    object -> c_43185448.m_41991299(C_24124181::m_35805582, traversal2.m_23089869(c_43185448, c_84040674).apply((G)object))
                );
            }
        };
    }
}

