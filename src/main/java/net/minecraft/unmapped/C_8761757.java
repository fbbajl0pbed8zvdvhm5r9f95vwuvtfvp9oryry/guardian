package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;

public class C_8761757 extends C_2367458 {
    public C_8761757() {
        super("V702");
    }

    protected static void m_5288082(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, String string) {
        c_2367458.m_4735297(map, string, () -> C_0555610.m_2827522(c_2367458));
    }

    @Override
    protected void m_9493160() {
        C_7684347.m_7887164(this, m_5841305(this), C_1585647.m_6609900(this));
    }

    protected static Map<String, Supplier<C_4932706>> m_5841305(C_2367458 c_2367458) {
        Map<String, Supplier<C_4932706>> map = C_1015599.m_0346360(c_2367458);
        m_5288082(c_2367458, map, "ZombieVillager");
        m_5288082(c_2367458, map, "Husk");
        return map;
    }
}

