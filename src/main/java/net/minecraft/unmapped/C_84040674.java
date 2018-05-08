package net.minecraft.unmapped;

import com.google.common.reflect.TypeToken;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nonnull;
import net.minecraft.util.datafix.optics.Optics;
import net.minecraft.util.datafix.optics.Procompose;
import net.minecraft.util.datafix.optics.Wander;
import net.minecraft.util.datafix.optics.profunctors.Mapping;
import net.minecraft.util.datafix.optics.profunctors.MonoidProfunctor;
import net.minecraft.util.datafix.optics.profunctors.Monoidal;
import net.minecraft.util.datafix.optics.profunctors.TraversalP;

public interface C_84040674<A, B> extends C_79245188<Object<A>, B>, C_33132821<Object, A, B>, Function<A, B> {
    static <A, B> C_84040674<A, B> m_98028980(Function<? super A, ? extends B> function) {
        return function::apply;
    }

    static <A, B> C_84040674<A, B> m_76958862(C_33132821<Object, A, B> c_33132821) {
        return (C_84040674<A, B>)c_33132821;
    }

    @Nonnull
    @Override
    B apply(@Nonnull A object);

    default <C> C_84040674<C, B> compose(Function<? super C, ? extends A> function) {
        return object -> this.apply((A)function.apply(object));
    }

    enum C_02564549
        implements C_79245188<C_84040674.C_02564549.C_08227661, Object>,
        Mapping<Object, C_84040674.C_02564549.C_08227661>,
        MonoidProfunctor<Object, C_84040674.C_02564549.C_08227661>,
        Monoidal<Object, C_84040674.C_02564549.C_08227661>,
        TraversalP<Object, C_84040674.C_02564549.C_08227661> {
        INSTANCE;

        @Override
        public <A, B, C, D> C_84040674<C_33132821<Object, A, B>, C_33132821<Object, C, D>> m_55557483(Function<C, A> function, Function<B, D> function2) {
            return c_33132821 -> Optics.m_57778263(object -> {
                A object2 = function.apply((C)object);
                B object3 = Optics.<A, B>m_12628033(c_33132821).apply(object2);
                return (B)function2.apply(object3);
            });
        }

        @Override
        public <A, B, C> C_33132821<Object, C_16692459<A, C>, C_16692459<B, C>> m_96082902(C_33132821<Object, A, B> c_33132821) {
            return Optics.m_57778263(
                c_16692459 -> C_16692459.m_80240729(Optics.<A, B>m_12628033(c_33132821).apply(c_16692459.m_91473050()), c_16692459.m_43755248())
            );
        }

        @Override
        public <A, B, C> C_33132821<Object, C_16692459<C, A>, C_16692459<C, B>> m_87047176(C_33132821<Object, A, B> c_33132821) {
            return Optics.m_57778263(
                c_16692459 -> C_16692459.m_80240729(c_16692459.m_91473050(), Optics.<A, B>m_12628033(c_33132821).apply(c_16692459.m_43755248()))
            );
        }

        @Override
        public <S, T, A, B> C_33132821<Object, S, T> m_46155858(Wander<S, T, A, B> wander, C_33132821<Object, A, B> c_33132821) {
            return Optics.m_57778263(
                object -> C_80017835.m_78900723(
                    (C_79245188<Object, B>)wander.<Object>m_23089869(
                            C_80017835.C_27519589.INSTANCE, objectx -> C_80017835.m_07062978(Optics.<Object, B>m_12628033(c_33132821).apply(objectx))
                        )
                        .apply((S)object)
                )
            );
        }

        @Override
        public <A, B, C> C_33132821<Object, C_24124181<A, C>, C_24124181<B, C>> m_85591951(C_33132821<Object, A, B> c_33132821) {
            return Optics.m_57778263(c_24124181 -> c_24124181.m_56666845(Optics.m_12628033(c_33132821)));
        }

        @Override
        public <A, B, C> C_33132821<Object, C_24124181<C, A>, C_24124181<C, B>> m_63119268(C_33132821<Object, A, B> c_33132821) {
            return Optics.m_57778263(c_24124181 -> c_24124181.m_38297500(Optics.m_12628033(c_33132821)));
        }

        @Override
        public <A, B, C, D> C_33132821<Object, C_16692459<A, C>, C_16692459<B, D>> m_30115627(
            C_33132821<Object, A, B> c_33132821, Supplier<C_33132821<Object, C, D>> supplier
        ) {
            return Optics.m_57778263(
                c_16692459 -> C_16692459.m_80240729(
                    Optics.<A, B>m_12628033(c_33132821).apply(c_16692459.m_91473050()),
                    (D)Optics.m_12628033((C_33132821<Object, A, B>)supplier.get()).apply(c_16692459.m_43755248())
                )
            );
        }

        @Override
        public C_33132821<Object, Void, Void> m_47708261() {
            return Optics.m_57778263(Function.identity());
        }

        @Override
        public <A, B> C_33132821<Object, A, B> m_43004939(C_33132821<Object, A, B> c_33132821) {
            return c_33132821;
        }

        @Override
        public <A, B> C_33132821<Object, A, B> m_80004595(C_33132821<Procompose.Mu<Object, Object>, A, B> c_33132821) {
            Procompose procompose = Procompose.m_43697859(c_33132821);
            return this.m_97209924(procompose);
        }

        private <A, B, C> C_33132821<Object, A, B> m_97209924(Procompose<Object, Object, A, B, C> procompose) {
            return Optics.m_57778263(
                Optics.<A, B>m_12628033(procompose.m_65976882())
                    .compose(Optics.m_12628033((C_33132821<Object, ? super A, ? extends A>)procompose.m_66892540().get()))
            );
        }

        @Override
        public <A, B, F> C_33132821<Object, C_79245188<F, A>, C_79245188<F, B>> m_42771802(C_53536894<F, ?> c_53536894, C_33132821<Object, A, B> c_33132821) {
            return Optics.m_57778263(c_79245188 -> c_53536894.m_10360939(Optics.m_12628033(c_33132821), c_79245188));
        }

        public static final class C_08227661 implements Mapping.Mu, MonoidProfunctor.Mu, Monoidal.Mu, TraversalP.Mu {
            public static final TypeToken<C_84040674.C_02564549.C_08227661> f_27992379 = new TypeToken<C_84040674.C_02564549.C_08227661>() {};
        }
    }
}

