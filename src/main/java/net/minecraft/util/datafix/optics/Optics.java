package net.minecraft.util.datafix.optics;

import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_5045468;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_6158535;
import net.minecraft.unmapped.C_7644056;
import net.minecraft.util.datafix.optics.profunctors.AffineP;
import net.minecraft.util.datafix.optics.profunctors.Cartesian;
import net.minecraft.util.datafix.optics.profunctors.Cocartesian;
import net.minecraft.util.datafix.optics.profunctors.GetterP;
import net.minecraft.util.datafix.optics.profunctors.Profunctor;
import net.minecraft.util.datafix.optics.profunctors.TraversalP;

public abstract class Optics {
    public static <S, T, A, B> Adapter<S, T, A, B> toAdapter(Optic<? super Profunctor.Mu, S, T, A, B> optic) {
        C_7644056<C_0991312<Adapter.Mu<A, B>, A, B>, C_0991312<Adapter.Mu<A, B>, S, T>> c_7644056 = optic.eval(new Adapter.Instance());
        return Adapter.unbox(c_7644056.apply(adapter(Function.identity(), Function.identity())));
    }

    public static <S, T, A, B> Lens<S, T, A, B> toLens(Optic<? super Cartesian.Mu, S, T, A, B> optic) {
        C_7644056<C_0991312<Lens.Mu<A, B>, A, B>, C_0991312<Lens.Mu<A, B>, S, T>> c_7644056 = optic.eval(new Lens.Instance());
        return Lens.unbox(c_7644056.apply(lens(Function.identity(), (object, object2) -> object)));
    }

    public static <S, T, A, B> Prism<S, T, A, B> toPrism(Optic<? super Cocartesian.Mu, S, T, A, B> optic) {
        C_7644056<C_0991312<Prism.Mu<A, B>, A, B>, C_0991312<Prism.Mu<A, B>, S, T>> c_7644056 = optic.eval(new Prism.Instance());
        return Prism.unbox(c_7644056.apply(prism(C_6158535::m_8444405, Function.identity())));
    }

    public static <S, T, A, B> Affine<S, T, A, B> toAffine(Optic<? super AffineP.Mu, S, T, A, B> optic) {
        C_7644056<C_0991312<Affine.Mu<A, B>, A, B>, C_0991312<Affine.Mu<A, B>, S, T>> c_7644056 = optic.eval(new Affine.Instance());
        return Affine.unbox(c_7644056.apply(affine(C_6158535::m_8444405, (object, object2) -> object)));
    }

    public static <S, T, A, B> Getter<S, T, A, B> toGetter(Optic<? super GetterP.Mu, S, T, A, B> optic) {
        C_7644056<C_0991312<Getter.Mu<A, B>, A, B>, C_0991312<Getter.Mu<A, B>, S, T>> c_7644056 = optic.eval(new Getter.Instance());
        return Getter.unbox(c_7644056.apply(getter(Function.identity())));
    }

    public static <S, T, A, B> Traversal<S, T, A, B> toTraversal(Optic<? super TraversalP.Mu, S, T, A, B> optic) {
        C_7644056<C_0991312<Traversal.Mu<A, B>, A, B>, C_0991312<Traversal.Mu<A, B>, S, T>> c_7644056 = optic.eval(new Traversal.Instance());
        return Traversal.unbox(c_7644056.apply(new Traversal<A, B, A, B>() {
            @Override
            public <F> C_7644056<A, C_5938125<F, B>> wander(C_5045468<F, ?> c_5045468, C_7644056<A, C_5938125<F, B>> c_7644056x) {
                return c_7644056x;
            }
        }));
    }

    static <S, T, A, B, F> Lens<S, T, C_3327223<F, A>, B> merge(Lens<S, ?, F, ?> lens, Lens<S, T, A, B> lens2) {
        return lens(object -> C_3327223.m_4516495(lens.view(object), lens2.view(object)), lens2::update);
    }

    public static <S, T> Adapter<S, T, S, T> m_5077650() {
        return new IdAdapter<>();
    }

    public static <S, T, A, B> Adapter<S, T, A, B> adapter(final Function<S, A> function, final Function<B, T> function2) {
        return new Adapter<S, T, A, B>() {
            @Override
            public A from(S object) {
                return function.apply(object);
            }

            @Override
            public T m_1943482(B object) {
                return function2.apply(object);
            }
        };
    }

    public static <S, T, A, B> Lens<S, T, A, B> lens(final Function<S, A> function, final BiFunction<B, S, T> biFunction) {
        return new Lens<S, T, A, B>() {
            @Override
            public A view(S object) {
                return function.apply(object);
            }

            @Override
            public T update(B object, S object2) {
                return biFunction.apply(object, object2);
            }
        };
    }

    public static <S, T, A, B> Prism<S, T, A, B> prism(final Function<S, C_6158535<T, A>> function, final Function<B, T> function2) {
        return new Prism<S, T, A, B>() {
            @Override
            public C_6158535<T, A> match(S object) {
                return function.apply(object);
            }

            @Override
            public T build(B object) {
                return function2.apply(object);
            }
        };
    }

    public static <S, T, A, B> Affine<S, T, A, B> affine(final Function<S, C_6158535<T, A>> function, final BiFunction<B, S, T> biFunction) {
        return new Affine<S, T, A, B>() {
            @Override
            public C_6158535<T, A> preview(S object) {
                return function.apply(object);
            }

            @Override
            public T set(B object, S object2) {
                return biFunction.apply(object, object2);
            }
        };
    }

    public static <S, T, A, B> Getter<S, T, A, B> getter(Function<S, A> function) {
        return function::apply;
    }

    public static <R, A, B> Forget<R, A, B> forget(Function<A, R> function) {
        return function::apply;
    }

    public static <R, A, B> ForgetOpt<R, A, B> forgetOpt(Function<A, Optional<R>> function) {
        return function::apply;
    }

    public static <R, A, B> ForgetE<R, A, B> forgetE(Function<A, C_6158535<B, R>> function) {
        return function::apply;
    }

    public static <R, A, B> ReForget<R, A, B> reForget(Function<R, B> function) {
        return function::apply;
    }

    public static <S, T, A, B> Grate<S, T, A, B> grate(C_7644056<C_7644056<C_7644056<S, A>, B>, T> c_7644056) {
        return c_7644056::apply;
    }

    public static <R, A, B> ReForgetEP<R, A, B> reForgetEP(final String string, final Function<C_6158535<A, C_3327223<A, R>>, B> function) {
        return new ReForgetEP<R, A, B>() {
            @Override
            public B run(C_6158535<A, C_3327223<A, R>> c_6158535) {
                return function.apply(c_6158535);
            }

            @Override
            public String toString() {
                return "ReForgetEP_" + string;
            }
        };
    }

    public static <R, A, B> ReForgetE<R, A, B> reForgetE(final String string, final Function<C_6158535<A, R>, B> function) {
        return new ReForgetE<R, A, B>() {
            @Override
            public B run(C_6158535<A, R> c_6158535) {
                return function.apply(c_6158535);
            }

            @Override
            public String toString() {
                return "ReForgetE_" + string;
            }
        };
    }

    public static <R, A, B> ReForgetP<R, A, B> reForgetP(final String string, final BiFunction<A, R, B> biFunction) {
        return new ReForgetP<R, A, B>() {
            @Override
            public B run(A object, R object2) {
                return biFunction.apply(object, object2);
            }

            @Override
            public String toString() {
                return "ReForgetP_" + string;
            }
        };
    }

    public static <R, A, B> ReForgetC<R, A, B> reForgetC(final String string, final C_6158535<Function<R, B>, BiFunction<A, R, B>> c_6158535) {
        return new ReForgetC<R, A, B>() {
            @Override
            public C_6158535<Function<R, B>, BiFunction<A, R, B>> impl() {
                return c_6158535;
            }

            @Override
            public String toString() {
                return "ReForgetC_" + string;
            }
        };
    }

    public static <I, J, X> PStore<I, J, X> pStore(final Function<J, X> function, final Supplier<I> supplier) {
        return new PStore<I, J, X>() {
            @Override
            public X peek(J object) {
                return function.apply(object);
            }

            @Override
            public I pos() {
                return supplier.get();
            }
        };
    }

    public static <A, B> C_7644056<A, B> getFunc(C_0991312<Object, A, B> c_0991312) {
        return C_7644056.unbox(c_0991312);
    }

    public static <A, B> C_7644056<A, B> func(Function<A, B> function) {
        return C_7644056.create(function);
    }

    public static <F, G, F2> Proj1<F, G, F2> proj1() {
        return new Proj1<>();
    }

    public static <F, G, G2> Proj2<F, G, G2> proj2() {
        return new Proj2<>();
    }

    public static <F, G, F2> Inj1<F, G, F2> inj1() {
        return new Inj1<>();
    }

    public static <F, G, G2> Inj2<F, G, G2> inj2() {
        return new Inj2<>();
    }

    public static <F, G, F2, G2, A, B> Lens<C_6158535<F, G>, C_6158535<F2, G2>, A, B> eitherLens(Lens<F, F2, A, B> lens, Lens<G, G2, A, B> lens2) {
        return lens(
            c_6158535 -> c_6158535.m_5023407(lens::view, lens2::view),
            (object, c_6158535) -> c_6158535.m_3426998(object2 -> lens.update((B)object, (F)object2), object2 -> lens2.update((B)object, (G)object2))
        );
    }

    public static <F, G, F2, G2, A, B> Affine<C_6158535<F, G>, C_6158535<F2, G2>, A, B> eitherAffine(Affine<F, F2, A, B> affine, Affine<G, G2, A, B> affine2) {
        return affine(
            c_6158535 -> c_6158535.m_5023407(
                object -> affine.preview((F)object).m_4062417(C_6158535::m_2008699), object -> affine2.preview((G)object).m_4062417(C_6158535::m_8444405)
            ),
            (object, c_6158535) -> c_6158535.m_3426998(object2 -> affine.set((B)object, (F)object2), object2 -> affine2.set((B)object, (G)object2))
        );
    }

    public static <F, G, F2, G2, A, B> Traversal<C_6158535<F, G>, C_6158535<F2, G2>, A, B> eitherTraversal(
        final Traversal<F, F2, A, B> traversal, final Traversal<G, G2, A, B> traversal2
    ) {
        return new Traversal<C_6158535<F, G>, C_6158535<F2, G2>, A, B>() {
            @Override
            public <FT> C_7644056<C_6158535<F, G>, C_5938125<FT, C_6158535<F2, G2>>> wander(
                C_5045468<FT, ?> c_5045468, C_7644056<A, C_5938125<FT, B>> c_7644056
            ) {
                return c_6158535 -> c_6158535.m_5023407(
                    object -> c_5045468.m_7248180(C_6158535::m_2008699, traversal.wander(c_5045468, c_7644056).apply((F)object)),
                    object -> c_5045468.m_7248180(C_6158535::m_8444405, traversal2.wander(c_5045468, c_7644056).apply((G)object))
                );
            }
        };
    }
}

