package net.minecraft.util.datafix.optics.profunctors;

import java.util.function.Function;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_7644056;
import net.minecraft.unmapped.C_9742686;

public class ProfunctorFunctorWrapper<P, F, G, A, B> implements C_0991312<ProfunctorFunctorWrapper.Mu<P, F, G>, A, B> {
    private final C_0991312<P, C_5938125<F, A>, C_5938125<G, B>> value;

    public static <P, F, G, A, B> ProfunctorFunctorWrapper<P, F, G, A, B> unbox(C_0991312<ProfunctorFunctorWrapper.Mu<P, F, G>, A, B> c_0991312) {
        return (ProfunctorFunctorWrapper<P, F, G, A, B>)c_0991312;
    }

    public ProfunctorFunctorWrapper(C_0991312<P, C_5938125<F, A>, C_5938125<G, B>> c_0991312) {
        this.value = c_0991312;
    }

    public C_0991312<P, C_5938125<F, A>, C_5938125<G, B>> value() {
        return this.value;
    }

    public static final class Instance<P, F, G>
        implements C_5938125<ProfunctorFunctorWrapper.Instance.Mu, ProfunctorFunctorWrapper.Mu<P, F, G>>,
        Profunctor<ProfunctorFunctorWrapper.Mu<P, F, G>, ProfunctorFunctorWrapper.Instance.Mu> {
        private final Profunctor<P, ? extends Profunctor.Mu> profunctor;
        private final C_9742686<F, ?> fFunctor;
        private final C_9742686<G, ?> gFunctor;

        public Instance(C_5938125<? extends Profunctor.Mu, P> c_5938125, C_9742686<F, ?> c_9742686, C_9742686<G, ?> c_97426862) {
            this.profunctor = Profunctor.unbox(c_5938125);
            this.fFunctor = c_9742686;
            this.gFunctor = c_97426862;
        }

        @Override
        public <A, B, C, D> C_7644056<C_0991312<ProfunctorFunctorWrapper.Mu<P, F, G>, A, B>, C_0991312<ProfunctorFunctorWrapper.Mu<P, F, G>, C, D>> dimap(
            Function<C, A> function, Function<B, D> function2
        ) {
            return c_0991312 -> {
                C_0991312<P, C_5938125<F, A>, C_5938125<G, B>> c_09913122 = ProfunctorFunctorWrapper.unbox(c_0991312).value();
                C_0991312<P, C_5938125<F, C>, C_5938125<G, D>> c_09913123 = this.profunctor
                    .dimap(c_09913122, c_5938125 -> this.fFunctor.map(function, c_5938125), c_5938125 -> this.gFunctor.map(function2, c_5938125));
                return new ProfunctorFunctorWrapper<>(c_09913123);
            };
        }

        public static final class Mu implements Profunctor.Mu {
        }
    }

    public static final class Mu<P, F, G> {
    }
}

