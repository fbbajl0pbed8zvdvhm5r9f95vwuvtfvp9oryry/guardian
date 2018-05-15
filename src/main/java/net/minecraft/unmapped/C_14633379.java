package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;

public class C_14633379 extends C_16776919 {
    public C_14633379(int i, C_16776919 c_16776919) {
        super(i, c_16776919);
    }

    protected static void m_66342684(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, String string) {
        c_16776919.m_49239632(map, string, () -> C_35606293.m_92805970(c_16776919));
    }

    @Override
    protected Map<String, Supplier<C_00455740>> m_96755247(C_16776919 c_16776919) {
        Map<String, Supplier<C_00455740>> map = super.m_96755247(c_16776919);
        m_66342684(c_16776919, map, "Guardian");
        return map;
    }
}

