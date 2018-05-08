package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;

public class C_14633379 extends C_16776919 {
    public C_14633379() {
        super("V700");
    }

    protected static void m_66342684(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, String string) {
        c_16776919.m_49239632(map, string, () -> C_35606293.m_92805970(c_16776919));
    }

    @Override
    protected void m_38279574() {
        C_04470497.m_28321566(this, m_74218441(this), C_69176614.m_04362351(this));
    }

    protected static Map<String, Supplier<C_00455740>> m_74218441(C_16776919 c_16776919) {
        Map<String, Supplier<C_00455740>> map = C_25934614.m_79101205(c_16776919);
        m_66342684(c_16776919, map, "Guardian");
        return map;
    }
}

