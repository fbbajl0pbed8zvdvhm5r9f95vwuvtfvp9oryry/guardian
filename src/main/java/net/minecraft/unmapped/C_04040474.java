package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;

public class C_04040474 extends C_16776919 {
    public C_04040474() {
        super("V107");
    }

    @Override
    protected void m_38279574() {
        C_60660911.m_35494675(this, m_29059516(this), C_69176614.m_04362351(this));
    }

    protected static Map<String, Supplier<C_00455740>> m_29059516(C_16776919 c_16776919) {
        Map<String, Supplier<C_00455740>> map = C_35606293.m_23887048(c_16776919);
        map.remove("Minecart");
        return map;
    }
}

