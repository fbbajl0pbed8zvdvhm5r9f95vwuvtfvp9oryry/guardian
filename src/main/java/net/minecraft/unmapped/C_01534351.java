package net.minecraft.unmapped;

import java.util.function.Function;
import net.minecraft.util.datafix.optics.Optics;

abstract class C_01534351<A, B> extends C_40598989<C_33132821<Object, A, B>> {
    abstract B m_86291040(C_30519644<?> c_30519644, A object);

    @Override
    public Function<C_30519644<?>, C_33132821<Object, A, B>> m_09478259() {
        return c_30519644 -> Optics.m_57778263(object -> this.m_86291040(c_30519644, object));
    }
}

