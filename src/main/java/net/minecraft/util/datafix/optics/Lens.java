package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_7644056;
import net.minecraft.util.datafix.optics.profunctors.Cartesian;

public interface Lens<S, T, A, B> extends C_0991312<Object<A, B>, S, T>, Optic<Cartesian.Mu, S, T, A, B> {
    static <S, T, A, B> Lens<S, T, A, B> m_2806176(C_0991312<Object<A, B>, S, T> c_0991312) {
        return (Lens<S, T, A, B>)c_0991312;
    }

    A m_3439948(S object);

    T m_0157002(B object, S object2);

    @Override
    default <P> C_7644056<C_0991312<P, A, B>, C_0991312<P, S, T>> eval(C_5938125<? extends Cartesian.Mu, P> c_5938125) {
        Cartesian<P, ? extends Cartesian.Mu> cartesian = Cartesian.m_5667844(c_5938125);
        return c_0991312 -> cartesian.m_6966947(
            cartesian.m_6743002(c_0991312),
            object -> C_3327223.m_4516495(this.m_3439948(object), object),
            c_3327223 -> this.m_0157002((B)c_3327223.m_1278000(), (S)c_3327223.m_2074969())
        );
    }

    final class Instance<A2, B2> implements Cartesian<Object<A2, B2>, Cartesian.Mu> {
        @Override
        public <A, B, C, D> C_7644056<C_0991312<Object<A2, B2>, A, B>, C_0991312<Object<A2, B2>, C, D>> m_9489558(
            Function<C, A> function, Function<B, D> function2
        ) {
            return c_0991312 -> Optics.m_4737621(
                object -> Lens.<S, T, A, B>m_2806176(c_0991312).m_3439948((S)function.apply((C)object)),
                (object, object2) -> (T)function2.apply(Lens.<S, B, A, B>m_2806176(c_0991312).m_0157002((B)object, (S)function.apply((C)object2)))
            );
        }

        @Override
        public <A, B, C> C_0991312<Object<A2, B2>, C_3327223<A, C>, C_3327223<B, C>> m_6743002(C_0991312<Object<A2, B2>, A, B> c_0991312) {
            return Optics.m_4737621(
                c_3327223 -> Lens.<S, T, A, B>m_2806176(c_0991312).m_3439948((S)c_3327223.m_1278000()),
                (object, c_3327223) -> C_3327223.m_4516495(
                    Lens.<S, B, A, B>m_2806176(c_0991312).m_0157002((B)object, (S)c_3327223.m_1278000()), c_3327223.m_2074969()
                )
            );
        }
    }
}

