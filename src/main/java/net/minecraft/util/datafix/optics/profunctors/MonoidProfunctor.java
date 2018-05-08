package net.minecraft.util.datafix.optics.profunctors;

import java.util.function.Supplier;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.util.datafix.optics.Procompose;

public interface MonoidProfunctor<P, Mu extends MonoidProfunctor.Mu> extends Profunctor<P, Mu> {
    <A, B> C_0991312<P, A, B> zero(C_0991312<Object, A, B> c_0991312);

    <A, B> C_0991312<P, A, B> plus(C_0991312<Procompose.Mu<P, P>, A, B> c_0991312);

    default <A, B, C> C_0991312<P, A, C> compose(C_0991312<P, B, C> c_0991312, Supplier<C_0991312<P, A, B>> supplier) {
        return this.plus(new Procompose<>(supplier, c_0991312));
    }

    interface Mu extends Profunctor.Mu {
    }
}

