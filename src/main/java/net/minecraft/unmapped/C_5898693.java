package net.minecraft.unmapped;

import java.util.function.IntFunction;

public interface C_5898693 {
    C_9475358<?> apply(int i);

    static <A, B> C_4820199<A, B> familyOptic(IntFunction<C_5812354<A, B>> intFunction) {
        return intFunction::apply;
    }
}

