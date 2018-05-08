package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_7644056;
import net.minecraft.util.datafix.optics.profunctors.Cartesian;

public interface Lens<S, T, A, B> extends C_0991312<Lens.Mu<A, B>, S, T>, Optic<Cartesian.Mu, S, T, A, B> {
    static <S, T, A, B> Lens<S, T, A, B> unbox(C_0991312<Lens.Mu<A, B>, S, T> c_0991312) {
        return (Lens<S, T, A, B>)c_0991312;
    }

    static <S, T, A, B> Lens<S, T, A, B> unbox2(C_0991312<Lens.Mu2<S, T>, B, A> c_0991312) {
        return ((Lens.Box)c_0991312).lens;
    }

    static <S, T, A, B> C_0991312<Lens.Mu2<S, T>, B, A> box(Lens<S, T, A, B> lens) {
        return new Lens.Box<>(lens);
    }

    A view(S object);

    T update(B object, S object2);

    @Override
    default <P> C_7644056<C_0991312<P, A, B>, C_0991312<P, S, T>> eval(C_5938125<? extends Cartesian.Mu, P> c_5938125) {
        Cartesian<P, ? extends Cartesian.Mu> cartesian = Cartesian.unbox(c_5938125);
        return c_0991312 -> cartesian.dimap(
            cartesian.first(c_0991312),
            object -> C_3327223.m_4516495(this.view(object), object),
            c_3327223 -> this.update((B)c_3327223.m_1278000(), (S)c_3327223.m_2074969())
        );
    }

    final class Box<S, T, A, B> implements C_0991312<Lens.Mu2<S, T>, B, A> {
        private final Lens<S, T, A, B> lens;

        public Box(Lens<S, T, A, B> lens) {
            this.lens = lens;
        }
    }

    final class Instance<A2, B2> implements Cartesian<Lens.Mu<A2, B2>, Cartesian.Mu> {
        @Override
        public <A, B, C, D> C_7644056<C_0991312<Lens.Mu<A2, B2>, A, B>, C_0991312<Lens.Mu<A2, B2>, C, D>> dimap(
            Function<C, A> function, Function<B, D> function2
        ) {
            return c_0991312 -> Optics.lens(
                object -> Lens.<S, T, A, B>unbox(c_0991312).view((S)function.apply((C)object)),
                (object, object2) -> (T)function2.apply(Lens.<S, B, A, B>unbox(c_0991312).update((B)object, (S)function.apply((C)object2)))
            );
        }

        @Override
        public <A, B, C> C_0991312<Lens.Mu<A2, B2>, C_3327223<A, C>, C_3327223<B, C>> first(C_0991312<Lens.Mu<A2, B2>, A, B> c_0991312) {
            return Optics.lens(
                c_3327223 -> (A)Lens.unbox(c_0991312).view(c_3327223.m_1278000()),
                (object, c_3327223) -> C_3327223.m_4516495(Lens.unbox(c_0991312).update((B2)object, c_3327223.m_1278000()), c_3327223.m_2074969())
            );
        }

        @Override
        public <A, B, C> C_0991312<Lens.Mu<A2, B2>, C_3327223<C, A>, C_3327223<C, B>> second(C_0991312<Lens.Mu<A2, B2>, A, B> c_0991312) {
            return Optics.lens(
                c_3327223 -> (A)Lens.unbox(c_0991312).view(c_3327223.m_2074969()),
                (object, c_3327223) -> C_3327223.m_4516495(c_3327223.m_1278000(), Lens.unbox(c_0991312).update((B2)object, c_3327223.m_2074969()))
            );
        }
    }

    final class Mu<A, B> {
    }

    final class Mu2<S, T> {
    }
}

