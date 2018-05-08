package net.minecraft.util.datafix.optics.profunctors;

import java.util.function.Supplier;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_5938125;

public interface Monoidal<P, Mu extends Monoidal.Mu> extends Profunctor<P, Mu> {
    static <P, Proof extends Monoidal.Mu> Monoidal<P, Proof> unbox(C_5938125<Proof, P> c_5938125) {
        return (Monoidal<P, Proof>)c_5938125;
    }

    <A, B, C, D> C_0991312<P, C_3327223<A, C>, C_3327223<B, D>> par(C_0991312<P, A, B> c_0991312, Supplier<C_0991312<P, C, D>> supplier);

    C_0991312<P, Void, Void> empty();

    interface Mu extends Profunctor.Mu {
    }
}

