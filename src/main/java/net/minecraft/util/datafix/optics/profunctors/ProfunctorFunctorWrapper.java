package net.minecraft.util.datafix.optics.profunctors;

import java.util.function.Function;
import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_53536894;
import net.minecraft.unmapped.C_79245188;
import net.minecraft.unmapped.C_84040674;

public class ProfunctorFunctorWrapper<P, F, G, A, B> implements C_33132821<ProfunctorFunctorWrapper.Mu<P, F, G>, A, B> {
    private final C_33132821<P, C_79245188<F, A>, C_79245188<G, B>> f_11508373;

    public static <P, F, G, A, B> ProfunctorFunctorWrapper<P, F, G, A, B> m_66978511(C_33132821<ProfunctorFunctorWrapper.Mu<P, F, G>, A, B> c_33132821) {
        return (ProfunctorFunctorWrapper<P, F, G, A, B>)c_33132821;
    }

    public ProfunctorFunctorWrapper(C_33132821<P, C_79245188<F, A>, C_79245188<G, B>> c_33132821) {
        this.f_11508373 = c_33132821;
    }

    public C_33132821<P, C_79245188<F, A>, C_79245188<G, B>> m_80923803() {
        return this.f_11508373;
    }

    public static final class Instance<P, F, G>
        implements C_79245188<ProfunctorFunctorWrapper.Instance.Mu, ProfunctorFunctorWrapper.Mu<P, F, G>>,
        Profunctor<ProfunctorFunctorWrapper.Mu<P, F, G>, ProfunctorFunctorWrapper.Instance.Mu> {
        private final Profunctor<P, ? extends Profunctor.Mu> f_29765150;
        private final C_53536894<F, ?> f_26755058;
        private final C_53536894<G, ?> f_63671958;

        public Instance(C_79245188<? extends Profunctor.Mu, P> c_79245188, C_53536894<F, ?> c_53536894, C_53536894<G, ?> c_535368942) {
            this.f_29765150 = Profunctor.m_39627321(c_79245188);
            this.f_26755058 = c_53536894;
            this.f_63671958 = c_535368942;
        }

        @Override
        public <A, B, C, D> C_84040674<C_33132821<ProfunctorFunctorWrapper.Mu<P, F, G>, A, B>, C_33132821<ProfunctorFunctorWrapper.Mu<P, F, G>, C, D>> m_55557483(
            Function<C, A> function, Function<B, D> function2
        ) {
            return c_33132821 -> {
                C_33132821<P, C_79245188<F, A>, C_79245188<G, B>> c_331328212 = ProfunctorFunctorWrapper.m_66978511(c_33132821).m_80923803();
                C_33132821<P, C_79245188<F, C>, C_79245188<G, D>> c_331328213 = this.f_29765150
                    .m_65897059(
                        c_331328212,
                        c_79245188 -> this.f_26755058.m_10360939(function, c_79245188),
                        c_79245188 -> this.f_63671958.m_10360939(function2, c_79245188)
                    );
                return new ProfunctorFunctorWrapper<>(c_331328213);
            };
        }

        public static final class Mu implements Profunctor.Mu {
        }
    }

    public static final class Mu<P, F, G> {
    }
}

