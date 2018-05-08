package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;

public class C_1015599 extends C_2367458 {
    public C_1015599() {
        super("V701");
    }

    protected static void m_3637324(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, String string) {
        c_2367458.m_4735297(map, string, () -> C_0555610.m_2827522(c_2367458));
    }

    @Override
    protected void m_9493160() {
        C_7684347.m_7887164(this, m_0346360(this), C_1585647.m_6609900(this));
    }

    protected static Map<String, Supplier<C_4932706>> m_0346360(C_2367458 c_2367458) {
        Map<String, Supplier<C_4932706>> map = C_9364822.m_6039601(c_2367458);
        m_3637324(c_2367458, map, "WitherSkeleton");
        m_3637324(c_2367458, map, "Stray");
        return map;
    }
}

