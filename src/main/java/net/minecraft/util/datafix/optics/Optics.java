package net.minecraft.util.datafix.optics;

import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_5045468;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_6158535;
import net.minecraft.unmapped.C_7644056;
import net.minecraft.util.datafix.optics.profunctors.AffineP;
import net.minecraft.util.datafix.optics.profunctors.Cartesian;
import net.minecraft.util.datafix.optics.profunctors.TraversalP;

public abstract class Optics {
    public static <S, T, A, B> Lens<S, T, A, B> m_0439067(Optic<? super Cartesian.Mu, S, T, A, B> optic) {
        C_7644056 c_7644056 = optic.eval(new Lens.Instance());
        return Lens.m_2806176(
            (C_0991312<Object<A, B>, S, T>)c_7644056.apply(m_4737621((Function<Object, A>)Function.identity(), (object, object2) -> (T)object))
        );
    }

    public static <S, T, A, B> Affine<S, T, A, B> m_0231014(Optic<? super AffineP.Mu, S, T, A, B> optic) {
        C_7644056 c_7644056 = optic.eval(new Affine.Instance());
        return Affine.m_6957375((C_0991312<Object<A, B>, S, T>)c_7644056.apply(m_9017431(C_6158535::m_8444405, (object, object2) -> (T)object)));
    }

    public static <S, T, A, B> Traversal<S, T, A, B> m_2863695(Optic<? super TraversalP.Mu, S, T, A, B> optic) {
        C_7644056 c_7644056 = optic.eval(new Traversal.C_0011545());
        return Traversal.m_9632767((C_0991312<Object<A, B>, S, T>)c_7644056.apply(new Traversal<A, B, A, B>() {
            @Override
            public <F> C_7644056<A, C_5938125<F, B>> m_8712408(C_5045468<F, ?> c_5045468, C_7644056<A, C_5938125<F, B>> c_7644056x) {
                return c_7644056x;
            }
        }));
    }

    public static <S, T> Adapter<S, T, S, T> m_5077650() {
        return new IdAdapter<>();
    }

    public static <S, T, A, B> Lens<S, T, A, B> m_4737621(final Function<S, A> function, final BiFunction<B, S, T> biFunction) {
        return new Lens<S, T, A, B>() {
            @Override
            public A m_3439948(S object) {
                return function.apply(object);
            }

            @Override
            public T m_0157002(B object, S object2) {
                return biFunction.apply(object, object2);
            }
        };
    }

    public static <S, T, A, B> Affine<S, T, A, B> m_9017431(final Function<S, C_6158535<T, A>> function, final BiFunction<B, S, T> biFunction) {
        return new Affine<S, T, A, B>() {
            @Override
            public C_6158535<T, A> m_7668423(S object) {
                return function.apply(object);
            }

            @Override
            public T m_6192083(B object, S object2) {
                return biFunction.apply(object, object2);
            }
        };
    }

    public static <R, A, B> Forget<R, A, B> m_0831297(Function<A, R> function) {
        return function::apply;
    }

    public static <R, A, B> ForgetOpt<R, A, B> m_9935521(Function<A, Optional<R>> function) {
        return function::apply;
    }

    public static <R, A, B> ReForgetC<R, A, B> m_9691286(final String string, final C_6158535<Function<R, B>, BiFunction<A, R, B>> c_6158535) {
        return new ReForgetC<R, A, B>() {
            @Override
            public C_6158535<Function<R, B>, BiFunction<A, R, B>> m_0793905() {
                return c_6158535;
            }

            @Override
            public String toString() {
                return "ReForgetC_" + string;
            }
        };
    }

    public static <A, B> C_7644056<A, B> m_1666121(C_0991312<Object, A, B> c_0991312) {
        return C_7644056.unbox(c_0991312);
    }

    public static <A, B> C_7644056<A, B> m_9536761(Function<A, B> function) {
        return C_7644056.create(function);
    }

    public static <F, G, F2> Proj1<F, G, F2> m_9153489() {
        return new Proj1<>();
    }

    public static <F, G, G2> Proj2<F, G, G2> m_8615093() {
        return new Proj2<>();
    }

    public static <F, G, F2> Inj1<F, G, F2> m_9839867() {
        return new Inj1<>();
    }

    public static <F, G, G2> Inj2<F, G, G2> m_8856405() {
        return new Inj2<>();
    }
}

