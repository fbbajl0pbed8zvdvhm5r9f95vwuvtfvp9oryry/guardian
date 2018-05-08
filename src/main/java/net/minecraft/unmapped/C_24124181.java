package net.minecraft.unmapped;

import java.util.Objects;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;

public abstract class C_24124181<L, R> implements C_79245188<Object<R>, L> {
    public static <L, R> C_24124181<L, R> m_36759376(C_79245188<Object<R>, L> c_79245188) {
        return (C_24124181<L, R>)c_79245188;
    }

    private C_24124181() {
    }

    public abstract <C, D> C_24124181<C, D> m_63801588(Function<? super L, ? extends C> function, Function<? super R, ? extends D> function2);

    public abstract <T> T m_85412209(Function<? super L, ? extends T> function, Function<? super R, ? extends T> function2);

    public abstract Optional<L> m_41650156();

    public abstract Optional<R> m_50757618();

    public <T> C_24124181<T, R> m_56666845(Function<? super L, ? extends T> function) {
        return this.m_85412209(object -> (C_24124181<T, R>)m_30981803(function.apply(object)), C_24124181::m_35805582);
    }

    public <T> C_24124181<L, T> m_38297500(Function<? super R, ? extends T> function) {
        return this.m_85412209(C_24124181::m_30981803, object -> (C_24124181<L, T>)m_35805582(function.apply(object)));
    }

    public static <L, R> C_24124181<L, R> m_30981803(L object) {
        return new C_24124181.C_77787960<>(object);
    }

    public static <L, R> C_24124181<L, R> m_35805582(R object) {
        return new C_24124181.C_69832648<>(object);
    }

    public L m_35073090() {
        return this.m_85412209(object -> (L)object, object -> {
            if (object instanceof Throwable) {
                throw new RuntimeException((Throwable)object);
            } else {
                throw new RuntimeException(object.toString());
            }
        });
    }

    public C_24124181<R, L> m_00549414() {
        return this.m_85412209(C_24124181::m_35805582, C_24124181::m_30981803);
    }

    public <L2> C_24124181<L2, R> m_72899463(Function<L, C_24124181<L2, R>> function) {
        return this.m_85412209(function, C_24124181::m_35805582);
    }

    public static final class C_17080526<R2>
        implements C_43185448<Object<R2>, Object<R2>>,
        C_04721169<Object<R2>, R2, Object<R2>>,
        C_09239106<Object<R2>, Object<R2>> {
        @Override
        public <T, R> C_79245188<Object<R2>, R> m_10360939(Function<? super T, ? extends R> function, C_79245188<Object<R2>, T> c_79245188) {
            return C_24124181.m_36759376(c_79245188).m_56666845(function);
        }

        @Override
        public <A> C_79245188<Object<R2>, A> m_51558230(A object) {
            return (C_79245188<Object<R2>, A>)C_24124181.m_30981803(object);
        }

        @Override
        public <A, R> Function<C_79245188<Object<R2>, A>, C_79245188<Object<R2>, R>> m_28138684(C_79245188<Object<R2>, Function<A, R>> c_79245188) {
            return c_792451882 -> C_24124181.<Function, R>m_36759376(c_79245188)
                .m_72899463(function -> C_24124181.<L, R>m_36759376(c_792451882).m_56666845(function));
        }

        @Override
        public <A, B, R> BiFunction<C_79245188<Object<R2>, A>, C_79245188<Object<R2>, B>, C_79245188<Object<R2>, R>> m_05262977(
            C_79245188<Object<R2>, BiFunction<A, B, R>> c_79245188
        ) {
            return (c_792451882, c_792451883) -> C_24124181.<BiFunction, R>m_36759376(c_79245188)
                .m_72899463(
                    biFunction -> C_24124181.<L, R>m_36759376(c_792451882)
                        .m_72899463(object -> C_24124181.<L, R>m_36759376(c_792451883).m_56666845(object2 -> (R)biFunction.apply(object, object2)))
                );
        }

        @Override
        public <F, A, B> C_79245188<F, C_79245188<Object<R2>, B>> m_31355264(
            C_43185448<F, ?> c_43185448, Function<A, C_79245188<F, B>> function, C_79245188<Object<R2>, A> c_79245188
        ) {
            return C_24124181.<Object, Object>m_36759376(c_79245188).m_85412209(object -> {
                C_79245188<F, B> c_79245188x = function.apply((A)object);
                return c_43185448.m_41991299(C_24124181::m_30981803, (C_79245188<F, L>)c_79245188x);
            }, object -> c_43185448.m_51558230(C_24124181.m_35805582(object)));
        }

        @Override
        public <A> C_79245188<Object<R2>, A> m_76176366(C_79245188<Object<R2>, A> c_79245188) {
            return c_79245188;
        }

        @Override
        public <A> C_79245188<Object<R2>, A> m_85843596(C_79245188<Object<R2>, A> c_79245188) {
            return c_79245188;
        }
    }

    static final class C_69832648<L, R> extends C_24124181<L, R> {
        private final R f_38456958;

        public C_69832648(R object) {
            this.f_38456958 = object;
        }

        @Override
        public <C, D> C_24124181<C, D> m_63801588(Function<? super L, ? extends C> function, Function<? super R, ? extends D> function2) {
            return (C_24124181<C, D>)(new C_24124181.C_69832648<>(function2.apply(this.f_38456958)));
        }

        @Override
        public <T> T m_85412209(Function<? super L, ? extends T> function, Function<? super R, ? extends T> function2) {
            return (T)function2.apply(this.f_38456958);
        }

        @Override
        public Optional<L> m_41650156() {
            return Optional.empty();
        }

        @Override
        public Optional<R> m_50757618() {
            return Optional.of(this.f_38456958);
        }

        @Override
        public String toString() {
            return "Right[" + this.f_38456958 + "]";
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                C_24124181.C_69832648<?, ?> c_69832648 = (C_24124181.C_69832648<?, ?>)object;
                return Objects.equals(this.f_38456958, c_69832648.f_38456958);
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_38456958);
        }
    }

    static final class C_77787960<L, R> extends C_24124181<L, R> {
        private final L f_89324128;

        public C_77787960(L object) {
            this.f_89324128 = object;
        }

        @Override
        public <C, D> C_24124181<C, D> m_63801588(Function<? super L, ? extends C> function, Function<? super R, ? extends D> function2) {
            return (C_24124181<C, D>)(new C_24124181.C_77787960<>(function.apply(this.f_89324128)));
        }

        @Override
        public <T> T m_85412209(Function<? super L, ? extends T> function, Function<? super R, ? extends T> function2) {
            return (T)function.apply(this.f_89324128);
        }

        @Override
        public Optional<L> m_41650156() {
            return Optional.of(this.f_89324128);
        }

        @Override
        public Optional<R> m_50757618() {
            return Optional.empty();
        }

        @Override
        public String toString() {
            return "Left[" + this.f_89324128 + "]";
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                C_24124181.C_77787960<?, ?> c_77787960 = (C_24124181.C_77787960<?, ?>)object;
                return Objects.equals(this.f_89324128, c_77787960.f_89324128);
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_89324128);
        }
    }
}

