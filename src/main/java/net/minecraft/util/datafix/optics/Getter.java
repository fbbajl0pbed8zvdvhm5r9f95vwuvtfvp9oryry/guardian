package net.minecraft.util.datafix.optics;

import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_79245188;
import net.minecraft.unmapped.C_84040674;
import net.minecraft.util.datafix.optics.profunctors.GetterP;

interface Getter<S, T, A, B> extends C_33132821<Getter.Mu<A, B>, S, T>, Optic<GetterP.Mu, S, T, A, B> {
    static <S, T, A, B> Getter<S, T, A, B> m_15748772(C_33132821<Getter.Mu<A, B>, S, T> c_33132821) {
        return (Getter<S, T, A, B>)c_33132821;
    }

    A m_52943757(S object);

    @Override
    default <P> C_84040674<C_33132821<P, A, B>, C_33132821<P, S, T>> m_00377701(C_79245188<? extends GetterP.Mu, P> c_79245188) {
        GetterP<P, ?> getterP = GetterP.m_43957599(c_79245188);
        return c_33132821 -> (C_33132821<P, S, T>)getterP.m_11236537(getterP.m_14943591(c_33132821), this::m_52943757);
    }

    final class Instance<A2, B2> implements GetterP<Getter.Mu<A2, B2>, GetterP.Mu> {
        @Override
        public <A, B, C, D> C_84040674<C_33132821<Getter.Mu<A2, B2>, A, B>, C_33132821<Getter.Mu<A2, B2>, C, D>> m_55557483(
            Function<C, A> function, Function<B, D> function2
        ) {
            return c_33132821 -> Optics.m_84803602(function.andThen(Getter.m_15748772(c_33132821)::m_52943757));
        }

        @Override
        public <A, B, C, D> C_84040674<Supplier<C_33132821<Getter.Mu<A2, B2>, A, B>>, C_33132821<Getter.Mu<A2, B2>, C, D>> m_17679396(
            Function<C, A> function, Function<D, B> function2
        ) {
            return supplier -> Optics.m_84803602(function.andThen(Getter.m_15748772(supplier.get())::m_52943757));
        }
    }

    final class Mu<A, B> {
    }
}

