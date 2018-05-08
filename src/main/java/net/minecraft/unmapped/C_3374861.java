package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_3374861 extends NamespacedSchema {
    public C_3374861() {
        super("V1451.4");
    }

    @Override
    protected void m_9493160() {
        m_0314050(this, C_2984396.m_4189576(this), C_2512127.m_5720004(this));
    }

    public static void m_0314050(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, Map<String, Supplier<C_4932706>> map2) {
        C_3486144.m_7664441(c_2367458, map, map2);
        c_2367458.m_7997887(false, "block_name", () -> C_3580359.m_7181426(C_3580359.m_0433448()));
    }
}

