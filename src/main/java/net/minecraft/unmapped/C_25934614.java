package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;

public class C_25934614 extends C_16776919 {
    public C_25934614() {
        super("V143");
    }

    @Override
    protected void m_38279574() {
        C_04470497.m_28321566(this, m_79101205(this), C_69176614.m_04362351(this));
    }

    protected static Map<String, Supplier<C_00455740>> m_79101205(C_16776919 c_16776919) {
        Map<String, Supplier<C_00455740>> map = C_04040474.m_29059516(c_16776919);
        map.remove("TippedArrow");
        return map;
    }
}

