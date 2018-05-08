package net.minecraft.util.datafix.optics.profunctors;

import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_69684735;
import net.minecraft.unmapped.C_79245188;
import net.minecraft.unmapped.C_84040674;

interface Bicontravariant<P, Mu extends Bicontravariant.Mu> extends C_69684735<P, Mu> {
    static <P, Proof extends Bicontravariant.Mu> Bicontravariant<P, Proof> m_67074793(C_79245188<Proof, P> c_79245188) {
        return (Bicontravariant<P, Proof>)c_79245188;
    }

    <A, B, C, D> C_84040674<Supplier<C_33132821<P, A, B>>, C_33132821<P, C, D>> m_17679396(Function<C, A> function, Function<D, B> function2);

    default <A, B, C, D> C_33132821<P, C, D> m_39915557(Supplier<C_33132821<P, A, B>> supplier, Function<C, A> function, Function<D, B> function2) {
        return this.m_17679396(function, function2).apply(supplier);
    }

    interface Mu {
    }
}

