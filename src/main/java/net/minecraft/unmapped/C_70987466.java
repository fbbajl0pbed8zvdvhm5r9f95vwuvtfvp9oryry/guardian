package net.minecraft.unmapped;

import java.util.function.Function;
import java.util.function.Supplier;

interface C_70987466<P, Mu> extends C_69684735<P, Mu> {
    <A, B, C, D> C_84040674<Supplier<C_33132821<P, A, B>>, C_33132821<P, C, D>> m_88163121(Function<C, A> function, Function<D, B> function2);

    default <A, B, C, D> C_33132821<P, C, D> m_66525387(Supplier<C_33132821<P, A, B>> supplier, Function<C, A> function, Function<D, B> function2) {
        return this.m_88163121(function, function2).apply(supplier);
    }
}

