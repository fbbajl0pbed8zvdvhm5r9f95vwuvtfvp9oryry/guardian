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

public interface Affine<S, T, A, B> extends C_0991312<Affine.Mu<A, B>, S, T>, Optic<AffineP.Mu, S, T, A, B> {
    static <S, T, A, B> Affine<S, T, A, B> unbox(C_0991312<Affine.Mu<A, B>, S, T> c_0991312) {
        return (Affine<S, T, A, B>)c_0991312;
    }

    C_6158535<T, A> preview(S object);

    T set(B object, S object2);

    @Override
    default <P> C_7644056<C_0991312<P, A, B>, C_0991312<P, S, T>> eval(C_5938125<? extends AffineP.Mu, P> c_5938125) {
        Cartesian<P, ? extends AffineP.Mu> cartesian = Cartesian.unbox(c_5938125);
        Cocartesian<P, ? extends AffineP.Mu> cocartesian = Cocartesian.unbox(c_5938125);
        return c_0991312 -> cartesian.dimap(
            cocartesian.left(cartesian.rmap(cartesian.first(c_0991312), c_3327223 -> (B)this.set((B)c_3327223.m_1278000(), (S)c_3327223.m_2074969()))),
            object -> this.preview(object).m_5023407(C_6158535::m_8444405, object2 -> C_6158535.m_2008699(C_3327223.m_4516495(object2, object))),
            c_6158535 -> c_6158535.m_5023407(Function.identity(), Function.identity())
        );
    }

    final class Instance<A2, B2> implements AffineP<Affine.Mu<A2, B2>, AffineP.Mu> {
        @Override
        public <A, B, C, D> C_7644056<C_0991312<Affine.Mu<A2, B2>, A, B>, C_0991312<Affine.Mu<A2, B2>, C, D>> dimap(
            Function<C, A> function, Function<B, D> function2
        ) {
            return c_0991312 -> Optics.affine(
                object -> Affine.<S, T, A, B>unbox(c_0991312).preview((S)function.apply((C)object)).m_4062417(function2),
                (object, object2) -> (T)function2.apply(Affine.<S, B, A, B>unbox(c_0991312).set((B)object, (S)function.apply((C)object2)))
            );
        }

        @Override
        public <A, B, C> C_0991312<Affine.Mu<A2, B2>, C_3327223<A, C>, C_3327223<B, C>> first(C_0991312<Affine.Mu<A2, B2>, A, B> c_0991312) {
            Affine<A, B, A2, B2> affine = Affine.unbox(c_0991312);
            return Optics.affine(
                c_3327223 -> affine.preview(c_3327223.m_1278000())
                    .m_3426998(object -> (C_3327223<B, C>)C_3327223.m_4516495((B)object, c_3327223.m_2074969()), Function.identity()),
                (object, c_3327223) -> C_3327223.m_4516495(affine.set((B2)object, c_3327223.m_1278000()), c_3327223.m_2074969())
            );
        }

        @Override
        public <A, B, C> C_0991312<Affine.Mu<A2, B2>, C_3327223<C, A>, C_3327223<C, B>> second(C_0991312<Affine.Mu<A2, B2>, A, B> c_0991312) {
            Affine<A, B, A2, B2> affine = Affine.unbox(c_0991312);
            return Optics.affine(
                c_3327223 -> affine.preview(c_3327223.m_2074969())
                    .m_3426998(object -> (C_3327223<C, B>)C_3327223.m_4516495((C)c_3327223.m_1278000(), object), Function.identity()),
                (object, c_3327223) -> C_3327223.m_4516495(c_3327223.m_1278000(), affine.set((B2)object, c_3327223.m_2074969()))
            );
        }

        @Override
        public <A, B, C> C_0991312<Affine.Mu<A2, B2>, C_6158535<A, C>, C_6158535<B, C>> left(C_0991312<Affine.Mu<A2, B2>, A, B> c_0991312) {
            Affine<A, B, A2, B2> affine = Affine.unbox(c_0991312);
            return Optics.affine(
                c_6158535 -> c_6158535.m_5023407(
                    object -> (C_6158535<C_6158535<B, C>, A>)affine.preview((A)object).m_4062417(C_6158535::m_2008699),
                    object -> C_6158535.m_2008699(C_6158535.m_8444405((C)object))
                ),
                (object, c_6158535) -> c_6158535.m_5023407(object2 -> C_6158535.m_2008699(affine.set((B2)object, (A)object2)), C_6158535::m_8444405)
            );
        }

        @Override
        public <A, B, C> C_0991312<Affine.Mu<A2, B2>, C_6158535<C, A>, C_6158535<C, B>> right(C_0991312<Affine.Mu<A2, B2>, A, B> c_0991312) {
            Affine<A, B, A2, B2> affine = Affine.unbox(c_0991312);
            return Optics.affine(
                c_6158535 -> c_6158535.m_5023407(
                    object -> C_6158535.m_2008699(C_6158535.m_2008699((C)object)),
                    object -> (C_6158535<C_6158535<C, B>, A>)affine.preview((A)object).m_4062417(C_6158535::m_8444405)
                ),
                (object, c_6158535) -> c_6158535.m_5023407(C_6158535::m_2008699, object2 -> C_6158535.m_8444405(affine.set((B2)object, (A)object2)))
            );
        }
    }

    final class Mu<A, B> {
    }
}

