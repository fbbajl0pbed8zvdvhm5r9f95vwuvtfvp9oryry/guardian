package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;

public class C_25934614 extends C_16776919 {
    public C_25934614(int i, C_16776919 c_16776919) {
        super(i, c_16776919);
    }

    @Override
    protected Map<String, Supplier<C_00455740>> m_96755247(C_16776919 c_16776919) {
        Map<String, Supplier<C_00455740>> map = super.m_96755247(c_16776919);
        map.remove("TippedArrow");
        return map;
    }
}

