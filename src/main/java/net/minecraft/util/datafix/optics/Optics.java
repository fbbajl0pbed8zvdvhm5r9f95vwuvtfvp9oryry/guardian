package net.minecraft.util.datafix.optics;

import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.unmapped.C_24124181;
import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_43185448;
import net.minecraft.unmapped.C_79245188;
import net.minecraft.unmapped.C_84040674;
import net.minecraft.util.datafix.optics.profunctors.AffineP;
import net.minecraft.util.datafix.optics.profunctors.Cartesian;
import net.minecraft.util.datafix.optics.profunctors.TraversalP;

public abstract class Optics {
    public static <S, T, A, B> Lens<S, T, A, B> m_07308856(Optic<? super Cartesian.Mu, S, T, A, B> optic) {
        C_84040674 c_84040674 = optic.m_00377701(new Lens.Instance());
        return Lens.m_18124682(
            (C_33132821<Object<A, B>, S, T>)c_84040674.apply(m_75664779((Function<Object, A>)Function.identity(), (object, object2) -> (T)object))
        );
    }

    public static <S, T, A, B> Affine<S, T, A, B> m_51001989(Optic<? super AffineP.Mu, S, T, A, B> optic) {
        C_84040674 c_84040674 = optic.m_00377701(new Affine.Instance());
        return Affine.m_37142475((C_33132821<Object<A, B>, S, T>)c_84040674.apply(m_52381840(C_24124181::m_35805582, (object, object2) -> (T)object)));
    }

    public static <S, T, A, B> Traversal<S, T, A, B> m_50759866(Optic<? super TraversalP.Mu, S, T, A, B> optic) {
        C_84040674 c_84040674 = optic.m_00377701(new Traversal.C_70384535());
        return Traversal.m_42438518((C_33132821<Object<A, B>, S, T>)c_84040674.apply(new Traversal<A, B, A, B>() {
            @Override
            public <F> C_84040674<A, C_79245188<F, B>> m_23089869(C_43185448<F, ?> c_43185448, C_84040674<A, C_79245188<F, B>> c_84040674x) {
                return c_84040674x;
            }
        }));
    }

    public static <S, T> Adapter<S, T, S, T> m_22073860() {
        return new IdAdapter<>();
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

    public static <R, A, B> Forget<R, A, B> m_40445910(Function<A, R> function) {
        return function::apply;
    }

    public static <R, A, B> ForgetOpt<R, A, B> m_53968379(Function<A, Optional<R>> function) {
        return function::apply;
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
}

