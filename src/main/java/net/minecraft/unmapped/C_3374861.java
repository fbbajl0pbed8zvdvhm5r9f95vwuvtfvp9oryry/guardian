package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_3374861 extends NamespacedSchema {
    public C_3374861(int i, C_2367458 c_2367458) {
        super(i, c_2367458);
    }

    @Override
    public void m_7004238(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, Map<String, Supplier<C_4932706>> map2) {
        super.m_7004238(c_2367458, map, map2);
        c_2367458.m_7997887(false, C_3580359.f_8006064, () -> C_3580359.m_7181426(C_3580359.m_0433448()));
    }
}

