package net.minecraft.util.datafix.optics.profunctors;

import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_4637193;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_7644056;

interface Bicontravariant<P, Mu extends Bicontravariant.Mu> extends C_4637193<P, Mu> {
    static <P, Proof extends Bicontravariant.Mu> Bicontravariant<P, Proof> unbox(C_5938125<Proof, P> c_5938125) {
        return (Bicontravariant<P, Proof>)c_5938125;
    }

    <A, B, C, D> C_7644056<Supplier<C_0991312<P, A, B>>, C_0991312<P, C, D>> cimap(Function<C, A> function, Function<D, B> function2);

    default <A, B, C, D> C_0991312<P, C, D> cimap(Supplier<C_0991312<P, A, B>> supplier, Function<C, A> function, Function<D, B> function2) {
        return this.cimap(function, function2).apply(supplier);
    }

    interface Mu {
    }
}

