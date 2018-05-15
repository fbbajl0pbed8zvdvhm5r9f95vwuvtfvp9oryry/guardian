package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_3245010 extends NamespacedSchema {
    public C_3245010(int i, C_2367458 c_2367458) {
        super(i, c_2367458);
    }

    @Override
    protected Map<String, Supplier<C_4932706>> m_0961383(C_2367458 c_2367458) {
        Map<String, Supplier<C_4932706>> map = super.m_0961383(c_2367458);
        map.put("minecraft:cod", map.remove("minecraft:cod_mob"));
        map.put("minecraft:salmon", map.remove("minecraft:salmon_mob"));
        return map;
    }
}

