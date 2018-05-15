package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;

public class C_13499916 extends C_16776919 {
    public C_13499916(int i, C_16776919 c_16776919) {
        super(i, c_16776919);
    }

    protected static void m_24619321(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, String string) {
        c_16776919.m_49239632(map, string, () -> C_35606293.m_92805970(c_16776919));
    }

    @Override
    protected Map<String, Supplier<C_00455740>> m_96755247(C_16776919 c_16776919) {
        Map<String, Supplier<C_00455740>> map = super.m_96755247(c_16776919);
        m_24619321(c_16776919, map, "WitherSkeleton");
        m_24619321(c_16776919, map, "Stray");
        return map;
    }
}

