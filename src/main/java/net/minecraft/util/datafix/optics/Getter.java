package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_7644056;
import net.minecraft.util.datafix.optics.profunctors.GetterP;

interface Getter<S, T, A, B> extends C_0991312<Getter.Mu<A, B>, S, T>, Optic<GetterP.Mu, S, T, A, B> {
    static <S, T, A, B> Getter<S, T, A, B> unbox(C_0991312<Getter.Mu<A, B>, S, T> c_0991312) {
        return (Getter<S, T, A, B>)c_0991312;
    }

    A get(S object);

    @Override
    default <P> C_7644056<C_0991312<P, A, B>, C_0991312<P, S, T>> eval(C_5938125<? extends GetterP.Mu, P> c_5938125) {
        GetterP<P, ?> getterP = GetterP.unbox(c_5938125);
        return c_0991312 -> (C_0991312<P, S, T>)getterP.lmap(getterP.secondPhantom(c_0991312), this::get);
    }

    final class Instance<A2, B2> implements GetterP<Getter.Mu<A2, B2>, GetterP.Mu> {
        @Override
        public <A, B, C, D> C_7644056<C_0991312<Getter.Mu<A2, B2>, A, B>, C_0991312<Getter.Mu<A2, B2>, C, D>> dimap(
            Function<C, A> function, Function<B, D> function2
        ) {
            return c_0991312 -> Optics.getter(function.andThen(Getter.unbox(c_0991312)::get));
        }

        @Override
        public <A, B, C, D> C_7644056<Supplier<C_0991312<Getter.Mu<A2, B2>, A, B>>, C_0991312<Getter.Mu<A2, B2>, C, D>> cimap(
            Function<C, A> function, Function<D, B> function2
        ) {
            return supplier -> Optics.getter(function.andThen(Getter.unbox(supplier.get())::get));
        }
    }

    final class Mu<A, B> {
    }
}

