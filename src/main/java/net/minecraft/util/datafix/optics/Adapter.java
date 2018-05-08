package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_79245188;
import net.minecraft.unmapped.C_84040674;
import net.minecraft.util.datafix.optics.profunctors.Profunctor;

public interface Adapter<S, T, A, B> extends C_33132821<Adapter.Mu<A, B>, S, T>, Optic<Profunctor.Mu, S, T, A, B> {
    static <S, T, A, B> Adapter<S, T, A, B> m_45945934(C_33132821<Adapter.Mu<A, B>, S, T> c_33132821) {
        return (Adapter<S, T, A, B>)c_33132821;
    }

    A m_62128369(S object);

    T m_50320975(B object);

    @Override
    default <P> C_84040674<C_33132821<P, A, B>, C_33132821<P, S, T>> m_00377701(C_79245188<? extends Profunctor.Mu, P> c_79245188) {
        Profunctor<P, ? extends Profunctor.Mu> profunctor = Profunctor.m_39627321(c_79245188);
        return c_33132821 -> profunctor.m_65897059(c_33132821, this::m_62128369, this::m_50320975);
    }

    final class Instance<A2, B2> implements Profunctor<Adapter.Mu<A2, B2>, Profunctor.Mu> {
        @Override
        public <A, B, C, D> C_84040674<C_33132821<Adapter.Mu<A2, B2>, A, B>, C_33132821<Adapter.Mu<A2, B2>, C, D>> m_55557483(
            Function<C, A> function, Function<B, D> function2
        ) {
            return c_33132821 -> Optics.m_61431314(
                object -> Adapter.<S, T, A, B>m_45945934(c_33132821).m_62128369((S)function.apply((C)object)),
                object -> (T)function2.apply(Adapter.<S, B, A, B>m_45945934(c_33132821).m_50320975((B)object))
            );
        }
    }

    final class Mu<A, B> {
    }
}

