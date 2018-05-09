package net.minecraft.unmapped;

import java.util.function.Function;
import java.util.function.Supplier;

interface C_2470221<P, Mu> extends C_4637193<P, Mu> {
    <A, B, C, D> C_7644056<Supplier<C_0991312<P, A, B>>, C_0991312<P, C, D>> m_5040626(Function<C, A> function, Function<D, B> function2);

    default <A, B, C, D> C_0991312<P, C, D> m_1415171(Supplier<C_0991312<P, A, B>> supplier, Function<C, A> function, Function<D, B> function2) {
        return this.m_5040626(function, function2).apply(supplier);
    }
}

