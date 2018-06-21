package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_3173200 extends NamespacedSchema {
    public C_3173200(int i, C_2367458 c_2367458) {
        super(i, c_2367458);
    }

    @Override
    protected Map<String, Supplier<C_4932706>> m_2292066(C_2367458 c_2367458) {
        Map<String, Supplier<C_4932706>> map = super.m_2292066(c_2367458);
        c_2367458.m_6828827(map, "minecraft:bed");
        return map;
    }

    @Override
    protected void m_7004238(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, Map<String, Supplier<C_4932706>> map2) {
        super.m_7004238(c_2367458, map, map2);
        c_2367458.m_7997887(false, C_3580359.f_6547190, C_3580359::m_7046980);
    }
}

