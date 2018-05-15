package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;

public class C_9364822 extends C_2367458 {
    public C_9364822(int i, C_2367458 c_2367458) {
        super(i, c_2367458);
    }

    protected static void m_0343148(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, String string) {
        c_2367458.m_4735297(map, string, () -> C_0555610.m_2827522(c_2367458));
    }

    @Override
    protected Map<String, Supplier<C_4932706>> m_0961383(C_2367458 c_2367458) {
        Map<String, Supplier<C_4932706>> map = super.m_0961383(c_2367458);
        m_0343148(c_2367458, map, "Guardian");
        return map;
    }
}

