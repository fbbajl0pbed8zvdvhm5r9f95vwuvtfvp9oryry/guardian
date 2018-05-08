package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_7659113 extends NamespacedSchema {
    public C_7659113() {
        super("V1481");
    }

    @Override
    protected void m_9493160() {
        C_5836214.m_0444922(this, C_3933389.m_3809580(this), m_2188527(this));
    }

    protected static Map<String, Supplier<C_4932706>> m_2188527(C_2367458 c_2367458) {
        Map<String, Supplier<C_4932706>> map = C_9930848.m_8402274(c_2367458);
        c_2367458.m_6828827(map, "minecraft:conduit");
        return map;
    }
}

