package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_7644056;
import net.minecraft.util.datafix.optics.profunctors.Profunctor;

public final class Procompose<F, G, A, B, C> implements C_0991312<Procompose.Mu<F, G>, A, B> {
    private final Supplier<C_0991312<F, A, C>> first;
    private final C_0991312<G, C, B> second;

    public Procompose(Supplier<C_0991312<F, A, C>> supplier, C_0991312<G, C, B> c_0991312) {
        this.first = supplier;
        this.second = c_0991312;
    }

    public static <F, G, A, B> Procompose<F, G, A, B, ?> unbox(C_0991312<Procompose.Mu<F, G>, A, B> c_0991312) {
        return (Procompose<F, G, A, B, ?>)c_0991312;
    }

    public Supplier<C_0991312<F, A, C>> first() {
        return this.first;
    }

    public C_0991312<G, C, B> second() {
        return this.second;
    }

    public static final class Mu<F, G> {
    }

    static final class ProfunctorInstance<F, G> implements Profunctor<Procompose.Mu<F, G>, Profunctor.Mu> {
        private final Profunctor<F, Profunctor.Mu> f_9481391;
        private final Profunctor<G, Profunctor.Mu> f_5231949;

        ProfunctorInstance(Profunctor<F, Profunctor.Mu> profunctor, Profunctor<G, Profunctor.Mu> profunctor2) {
            this.f_9481391 = profunctor;
            this.f_5231949 = profunctor2;
        }

        @Override
        public <A, B, C, D> C_7644056<C_0991312<Procompose.Mu<F, G>, A, B>, C_0991312<Procompose.Mu<F, G>, C, D>> dimap(
            Function<C, A> function, Function<B, D> function2
        ) {
            return c_0991312 -> this.cap(Procompose.unbox(c_0991312), function, function2);
        }

        private <A, B, C, D, E> C_0991312<Procompose.Mu<F, G>, C, D> cap(
            Procompose<F, G, A, B, E> procompose, Function<C, A> function, Function<B, D> function2
        ) {
            return new Procompose<>(
                () -> this.f_9481391.dimap(function, Function.identity()).apply((C_0991312<F, A, D>)procompose.first.get()),
                this.f_5231949.dimap(Function.identity(), function2).apply((C_0991312<G, D, B>)procompose.second)
            );
        }
    }
}

