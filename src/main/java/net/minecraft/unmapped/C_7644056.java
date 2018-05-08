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

public interface C_7644056<A, B> extends C_5938125<Object<A>, B>, C_0991312<Object, A, B>, Function<A, B> {
    static <A, B> C_7644056<A, B> create(Function<? super A, ? extends B> function) {
        return function::apply;
    }

    static <A, B> C_7644056<A, B> unbox(C_0991312<Object, A, B> c_0991312) {
        return (C_7644056<A, B>)c_0991312;
    }

    @Nonnull
    @Override
    B apply(@Nonnull A object);

    default <C> C_7644056<C, B> compose(Function<? super C, ? extends A> function) {
        return object -> this.apply((A)function.apply(object));
    }

    enum C_5188625
        implements C_5938125<C_7644056.C_5188625.C_3130873, Object>,
        Mapping<Object, C_7644056.C_5188625.C_3130873>,
        MonoidProfunctor<Object, C_7644056.C_5188625.C_3130873>,
        Monoidal<Object, C_7644056.C_5188625.C_3130873>,
        TraversalP<Object, C_7644056.C_5188625.C_3130873> {
        f_6622061;

        @Override
        public <A, B, C, D> C_7644056<C_0991312<Object, A, B>, C_0991312<Object, C, D>> dimap(Function<C, A> function, Function<B, D> function2) {
            return c_0991312 -> Optics.func(object -> {
                A object2 = function.apply((C)object);
                B object3 = Optics.<A, B>getFunc(c_0991312).apply(object2);
                return (B)function2.apply(object3);
            });
        }

        @Override
        public <A, B, C> C_0991312<Object, C_3327223<A, C>, C_3327223<B, C>> first(C_0991312<Object, A, B> c_0991312) {
            return Optics.func(c_3327223 -> C_3327223.m_4516495(Optics.<A, B>getFunc(c_0991312).apply(c_3327223.m_1278000()), c_3327223.m_2074969()));
        }

        @Override
        public <A, B, C> C_0991312<Object, C_3327223<C, A>, C_3327223<C, B>> second(C_0991312<Object, A, B> c_0991312) {
            return Optics.func(c_3327223 -> C_3327223.m_4516495(c_3327223.m_1278000(), Optics.<A, B>getFunc(c_0991312).apply(c_3327223.m_2074969())));
        }

        @Override
        public <S, T, A, B> C_0991312<Object, S, T> wander(Wander<S, T, A, B> wander, C_0991312<Object, A, B> c_0991312) {
            return Optics.func(
                object -> C_4343832.m_1011137(
                    (C_5938125<Object, B>)wander.<Object>wander(
                            C_4343832.C_9813972.f_1966991, objectx -> C_4343832.m_2901792(Optics.<Object, B>getFunc(c_0991312).apply(objectx))
                        )
                        .apply((S)object)
                )
            );
        }

        @Override
        public <A, B, C> C_0991312<Object, C_6158535<A, C>, C_6158535<B, C>> left(C_0991312<Object, A, B> c_0991312) {
            return Optics.func(c_6158535 -> c_6158535.m_4062417(Optics.getFunc(c_0991312)));
        }

        @Override
        public <A, B, C> C_0991312<Object, C_6158535<C, A>, C_6158535<C, B>> right(C_0991312<Object, A, B> c_0991312) {
            return Optics.func(c_6158535 -> c_6158535.m_5724591(Optics.getFunc(c_0991312)));
        }

        @Override
        public <A, B, C, D> C_0991312<Object, C_3327223<A, C>, C_3327223<B, D>> par(
            C_0991312<Object, A, B> c_0991312, Supplier<C_0991312<Object, C, D>> supplier
        ) {
            return Optics.func(
                c_3327223 -> C_3327223.m_4516495(
                    Optics.<A, B>getFunc(c_0991312).apply(c_3327223.m_1278000()),
                    (D)Optics.getFunc((C_0991312<Object, A, B>)supplier.get()).apply(c_3327223.m_2074969())
                )
            );
        }

        @Override
        public C_0991312<Object, Void, Void> empty() {
            return Optics.func(Function.identity());
        }

        @Override
        public <A, B> C_0991312<Object, A, B> zero(C_0991312<Object, A, B> c_0991312) {
            return c_0991312;
        }

        @Override
        public <A, B> C_0991312<Object, A, B> plus(C_0991312<Procompose.Mu<Object, Object>, A, B> c_0991312) {
            Procompose procompose = Procompose.unbox(c_0991312);
            return this.m_0455105(procompose);
        }

        private <A, B, C> C_0991312<Object, A, B> m_0455105(Procompose<Object, Object, A, B, C> procompose) {
            return Optics.func(
                Optics.<A, B>getFunc(procompose.second()).compose(Optics.getFunc((C_0991312<Object, ? super A, ? extends A>)procompose.first().get()))
            );
        }

        @Override
        public <A, B, F> C_0991312<Object, C_5938125<F, A>, C_5938125<F, B>> mapping(C_9742686<F, ?> c_9742686, C_0991312<Object, A, B> c_0991312) {
            return Optics.func(c_5938125 -> c_9742686.map(Optics.getFunc(c_0991312), c_5938125));
        }

        public static final class C_3130873 implements Mapping.Mu, MonoidProfunctor.Mu, Monoidal.Mu, TraversalP.Mu {
            public static final TypeToken<C_7644056.C_5188625.C_3130873> f_5386887 = new TypeToken<C_7644056.C_5188625.C_3130873>() {};
        }
    }
}

