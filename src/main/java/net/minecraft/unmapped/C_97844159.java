package net.minecraft.unmapped;

import java.util.function.IntFunction;

public interface C_97844159 {
    C_50967849<?> m_44626138(int i);

    static <A, B> C_73660072<A, B> m_46992819(IntFunction<C_90959896<A, B>> intFunction) {
        return intFunction::apply;
    }
}

