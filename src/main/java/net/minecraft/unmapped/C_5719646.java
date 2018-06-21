package net.minecraft.unmapped;

import java.util.function.Function;
import net.minecraft.util.datafix.optics.Optics;

abstract class C_5719646<A, B> extends C_7869828<C_0991312<Object, A, B>> {
    abstract B m_7879868(C_8785082<?> c_8785082, A object);

    @Override
    public Function<C_8785082<?>, C_0991312<Object, A, B>> m_7392724() {
        return c_8785082 -> Optics.m_9536761(object -> this.m_7879868(c_8785082, object));
    }
}

