package net.minecraft.unmapped;

import java.util.Objects;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;

public abstract class C_6158535<L, R> implements C_5938125<Object<R>, L> {
    public static <L, R> C_6158535<L, R> m_1375336(C_5938125<Object<R>, L> c_5938125) {
        return (C_6158535<L, R>)c_5938125;
    }

    private C_6158535() {
    }

    public abstract <C, D> C_6158535<C, D> m_3426998(Function<? super L, ? extends C> function, Function<? super R, ? extends D> function2);

    public abstract <T> T m_5023407(Function<? super L, ? extends T> function, Function<? super R, ? extends T> function2);

    public abstract Optional<L> m_7921583();

    public abstract Optional<R> m_4358563();

    public <T> C_6158535<T, R> m_4062417(Function<? super L, ? extends T> function) {
        return this.m_5023407(object -> (C_6158535<T, R>)m_2008699(function.apply(object)), C_6158535::m_8444405);
    }

    public <T> C_6158535<L, T> m_5724591(Function<? super R, ? extends T> function) {
        return this.m_5023407(C_6158535::m_2008699, object -> (C_6158535<L, T>)m_8444405(function.apply(object)));
    }

    public static <L, R> C_6158535<L, R> m_2008699(L object) {
        return new C_6158535.C_5133536<>(object);
    }

    public static <L, R> C_6158535<L, R> m_8444405(R object) {
        return new C_6158535.C_8656635<>(object);
    }

    public L m_6870341() {
        return this.m_5023407(object -> (L)object, object -> {
            if (object instanceof Throwable) {
                throw new RuntimeException((Throwable)object);
            } else {
                throw new RuntimeException(object.toString());
            }
        });
    }

    public C_6158535<R, L> m_1197189() {
        return this.m_5023407(C_6158535::m_8444405, C_6158535::m_2008699);
    }

    public <L2> C_6158535<L2, R> m_3215832(Function<L, C_6158535<L2, R>> function) {
        return this.m_5023407(function, C_6158535::m_8444405);
    }

    public static final class C_4996989<R2>
        implements C_5045468<Object<R2>, Object<R2>>,
        C_3924576<Object<R2>, R2, Object<R2>>,
        C_5190407<Object<R2>, Object<R2>> {
        @Override
        public <T, R> C_5938125<Object<R2>, R> m_7741184(Function<? super T, ? extends R> function, C_5938125<Object<R2>, T> c_5938125) {
            return C_6158535.m_1375336(c_5938125).m_4062417(function);
        }

        @Override
        public <A> C_5938125<Object<R2>, A> m_4686877(A object) {
            return (C_5938125<Object<R2>, A>)C_6158535.m_2008699(object);
        }

        @Override
        public <A, R> Function<C_5938125<Object<R2>, A>, C_5938125<Object<R2>, R>> m_8084757(C_5938125<Object<R2>, Function<A, R>> c_5938125) {
            return c_59381252 -> C_6158535.<Function, R>m_1375336(c_5938125).m_3215832(function -> C_6158535.<L, R>m_1375336(c_59381252).m_4062417(function));
        }

        @Override
        public <A, B, R> BiFunction<C_5938125<Object<R2>, A>, C_5938125<Object<R2>, B>, C_5938125<Object<R2>, R>> m_5317961(
            C_5938125<Object<R2>, BiFunction<A, B, R>> c_5938125
        ) {
            return (c_59381252, c_59381253) -> C_6158535.<BiFunction, R>m_1375336(c_5938125)
                .m_3215832(
                    biFunction -> C_6158535.<L, R>m_1375336(c_59381252)
                        .m_3215832(object -> C_6158535.<L, R>m_1375336(c_59381253).m_4062417(object2 -> (R)biFunction.apply(object, object2)))
                );
        }

        @Override
        public <F, A, B> C_5938125<F, C_5938125<Object<R2>, B>> m_9678962(
            C_5045468<F, ?> c_5045468, Function<A, C_5938125<F, B>> function, C_5938125<Object<R2>, A> c_5938125
        ) {
            return C_6158535.<Object, Object>m_1375336(c_5938125).m_5023407(object -> {
                C_5938125<F, B> c_5938125x = function.apply((A)object);
                return c_5045468.m_7248180(C_6158535::m_2008699, (C_5938125<F, L>)c_5938125x);
            }, object -> c_5045468.m_4686877(C_6158535.m_8444405(object)));
        }

        @Override
        public <A> C_5938125<Object<R2>, A> m_6993575(C_5938125<Object<R2>, A> c_5938125) {
            return c_5938125;
        }

        @Override
        public <A> C_5938125<Object<R2>, A> m_6862443(C_5938125<Object<R2>, A> c_5938125) {
            return c_5938125;
        }
    }

    static final class C_5133536<L, R> extends C_6158535<L, R> {
        private final L f_1411701;

        public C_5133536(L object) {
            this.f_1411701 = object;
        }

        @Override
        public <C, D> C_6158535<C, D> m_3426998(Function<? super L, ? extends C> function, Function<? super R, ? extends D> function2) {
            return (C_6158535<C, D>)(new C_6158535.C_5133536<>(function.apply(this.f_1411701)));
        }

        @Override
        public <T> T m_5023407(Function<? super L, ? extends T> function, Function<? super R, ? extends T> function2) {
            return (T)function.apply(this.f_1411701);
        }

        @Override
        public Optional<L> m_7921583() {
            return Optional.of(this.f_1411701);
        }

        @Override
        public Optional<R> m_4358563() {
            return Optional.empty();
        }

        @Override
        public String toString() {
            return "Left[" + this.f_1411701 + "]";
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                C_6158535.C_5133536<?, ?> c_5133536 = (C_6158535.C_5133536<?, ?>)object;
                return Objects.equals(this.f_1411701, c_5133536.f_1411701);
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_1411701);
        }
    }

    static final class C_8656635<L, R> extends C_6158535<L, R> {
        private final R f_4830889;

        public C_8656635(R object) {
            this.f_4830889 = object;
        }

        @Override
        public <C, D> C_6158535<C, D> m_3426998(Function<? super L, ? extends C> function, Function<? super R, ? extends D> function2) {
            return (C_6158535<C, D>)(new C_6158535.C_8656635<>(function2.apply(this.f_4830889)));
        }

        @Override
        public <T> T m_5023407(Function<? super L, ? extends T> function, Function<? super R, ? extends T> function2) {
            return (T)function2.apply(this.f_4830889);
        }

        @Override
        public Optional<L> m_7921583() {
            return Optional.empty();
        }

        @Override
        public Optional<R> m_4358563() {
            return Optional.of(this.f_4830889);
        }

        @Override
        public String toString() {
            return "Right[" + this.f_4830889 + "]";
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                C_6158535.C_8656635<?, ?> c_8656635 = (C_6158535.C_8656635<?, ?>)object;
                return Objects.equals(this.f_4830889, c_8656635.f_4830889);
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_4830889);
        }
    }
}

