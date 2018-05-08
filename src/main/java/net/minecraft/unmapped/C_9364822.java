package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;

public class C_9364822 extends C_2367458 {
    public C_9364822() {
        super("V700");
    }

    protected static void m_0343148(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, String string) {
        c_2367458.m_4735297(map, string, () -> C_0555610.m_2827522(c_2367458));
    }

    @Override
    protected void m_9493160() {
        C_7684347.m_7887164(this, m_6039601(this), C_1585647.m_6609900(this));
    }

    protected static Map<String, Supplier<C_4932706>> m_6039601(C_2367458 c_2367458) {
        Map<String, Supplier<C_4932706>> map = C_5803947.m_0922263(c_2367458);
        m_0343148(c_2367458, map, "Guardian");
        return map;
    }
}

