package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_84040674;
import net.minecraft.util.datafix.optics.profunctors.Profunctor;

public final class Procompose<F, G, A, B, C> implements C_33132821<Procompose.Mu<F, G>, A, B> {
    private final Supplier<C_33132821<F, A, C>> f_75377176;
    private final C_33132821<G, C, B> f_65075807;

    public Procompose(Supplier<C_33132821<F, A, C>> supplier, C_33132821<G, C, B> c_33132821) {
        this.f_75377176 = supplier;
        this.f_65075807 = c_33132821;
    }

    public static <F, G, A, B> Procompose<F, G, A, B, ?> m_43697859(C_33132821<Procompose.Mu<F, G>, A, B> c_33132821) {
        return (Procompose<F, G, A, B, ?>)c_33132821;
    }

    public Supplier<C_33132821<F, A, C>> m_66892540() {
        return this.f_75377176;
    }

    public C_33132821<G, C, B> m_65976882() {
        return this.f_65075807;
    }

    public static final class Mu<F, G> {
    }

    static final class ProfunctorInstance<F, G> implements Profunctor<Procompose.Mu<F, G>, Profunctor.Mu> {
        private final Profunctor<F, Profunctor.Mu> f_62449028;
        private final Profunctor<G, Profunctor.Mu> f_63161105;

        ProfunctorInstance(Profunctor<F, Profunctor.Mu> profunctor, Profunctor<G, Profunctor.Mu> profunctor2) {
            this.f_62449028 = profunctor;
            this.f_63161105 = profunctor2;
        }

        @Override
        public <A, B, C, D> C_84040674<C_33132821<Procompose.Mu<F, G>, A, B>, C_33132821<Procompose.Mu<F, G>, C, D>> m_55557483(
            Function<C, A> function, Function<B, D> function2
        ) {
            return c_33132821 -> this.m_75999198(Procompose.m_43697859(c_33132821), function, function2);
        }

        private <A, B, C, D, E> C_33132821<Procompose.Mu<F, G>, C, D> m_75999198(
            Procompose<F, G, A, B, E> procompose, Function<C, A> function, Function<B, D> function2
        ) {
            return new Procompose<>(
                () -> this.f_62449028.m_55557483(function, Function.identity()).apply((C_33132821<F, A, D>)procompose.f_75377176.get()),
                this.f_63161105.m_55557483(Function.identity(), function2).apply((C_33132821<G, D, B>)procompose.f_65075807)
            );
        }
    }
}

