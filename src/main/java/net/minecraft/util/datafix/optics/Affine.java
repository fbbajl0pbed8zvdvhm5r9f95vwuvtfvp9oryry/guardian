package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_6158535;
import net.minecraft.unmapped.C_7644056;
import net.minecraft.util.datafix.optics.profunctors.AffineP;
import net.minecraft.util.datafix.optics.profunctors.Cartesian;
import net.minecraft.util.datafix.optics.profunctors.Cocartesian;

public interface Affine<S, T, A, B> extends C_0991312<Object<A, B>, S, T>, Optic<AffineP.Mu, S, T, A, B> {
    static <S, T, A, B> Affine<S, T, A, B> m_6957375(C_0991312<Object<A, B>, S, T> c_0991312) {
        return (Affine<S, T, A, B>)c_0991312;
    }

    C_6158535<T, A> m_7668423(S object);

    T m_6192083(B object, S object2);

    @Override
    default <P> C_7644056<C_0991312<P, A, B>, C_0991312<P, S, T>> eval(C_5938125<? extends AffineP.Mu, P> c_5938125) {
        Cartesian<P, ? extends AffineP.Mu> cartesian = Cartesian.m_5667844(c_5938125);
        Cocartesian<P, ? extends AffineP.Mu> cocartesian = Cocartesian.m_5828744(c_5938125);
        return c_0991312 -> cartesian.m_6966947(
            cocartesian.m_3253031(
                cartesian.m_1929770(cartesian.m_6743002(c_0991312), c_3327223 -> (B)this.m_6192083((B)c_3327223.m_1278000(), (S)c_3327223.m_2074969()))
            ),
            object -> this.m_7668423(object).m_5023407(C_6158535::m_8444405, object2 -> C_6158535.m_2008699(C_3327223.m_4516495(object2, object))),
            c_6158535 -> c_6158535.m_5023407(Function.identity(), Function.identity())
        );
    }

    final class Instance<A2, B2> implements AffineP<Object<A2, B2>, AffineP.Mu> {
        @Override
        public <A, B, C, D> C_7644056<C_0991312<Object<A2, B2>, A, B>, C_0991312<Object<A2, B2>, C, D>> m_9489558(
            Function<C, A> function, Function<B, D> function2
        ) {
            return c_0991312 -> Optics.m_9017431(
                object -> Affine.<S, T, A, B>m_6957375(c_0991312).m_7668423((S)function.apply((C)object)).m_4062417(function2),
                (object, object2) -> (T)function2.apply(Affine.<S, B, A, B>m_6957375(c_0991312).m_6192083((B)object, (S)function.apply((C)object2)))
            );
        }

        @Override
        public <A, B, C> C_0991312<Object<A2, B2>, C_3327223<A, C>, C_3327223<B, C>> m_6743002(C_0991312<Object<A2, B2>, A, B> c_0991312) {
            Affine<A, B, A2, B2> affine = (Affine<A, B, A2, B2>)Affine.m_6957375(c_0991312);
            return Optics.m_9017431(
                c_3327223 -> affine.m_7668423(c_3327223.m_1278000())
                    .m_3426998(object -> (C_3327223<B, C>)C_3327223.m_4516495((B)object, c_3327223.m_2074969()), Function.identity()),
                (object, c_3327223) -> C_3327223.m_4516495(affine.m_6192083((B2)object, c_3327223.m_1278000()), c_3327223.m_2074969())
            );
        }

        @Override
        public <A, B, C> C_0991312<Object<A2, B2>, C_6158535<A, C>, C_6158535<B, C>> m_3253031(C_0991312<Object<A2, B2>, A, B> c_0991312) {
            Affine<A, B, A2, B2> affine = (Affine<A, B, A2, B2>)Affine.m_6957375(c_0991312);
            return Optics.m_9017431(
                c_6158535 -> c_6158535.m_5023407(
                    object -> (C_6158535<C_6158535<B, C>, A>)affine.m_7668423((A)object).m_4062417(C_6158535::m_2008699),
                    object -> C_6158535.m_2008699(C_6158535.m_8444405((C)object))
                ),
                (object, c_6158535) -> c_6158535.m_5023407(object2 -> C_6158535.m_2008699(affine.m_6192083((B2)object, (A)object2)), C_6158535::m_8444405)
            );
        }

        @Override
        public <A, B, C> C_0991312<Object<A2, B2>, C_6158535<C, A>, C_6158535<C, B>> m_7624308(C_0991312<Object<A2, B2>, A, B> c_0991312) {
            Affine<A, B, A2, B2> affine = (Affine<A, B, A2, B2>)Affine.m_6957375(c_0991312);
            return Optics.m_9017431(
                c_6158535 -> c_6158535.m_5023407(
                    object -> C_6158535.m_2008699(C_6158535.m_2008699((C)object)),
                    object -> (C_6158535<C_6158535<C, B>, A>)affine.m_7668423((A)object).m_4062417(C_6158535::m_8444405)
                ),
                (object, c_6158535) -> c_6158535.m_5023407(C_6158535::m_2008699, object2 -> C_6158535.m_8444405(affine.m_6192083((B2)object, (A)object2)))
            );
        }
    }
}

