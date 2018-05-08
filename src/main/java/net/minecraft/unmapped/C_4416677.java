package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_4416677 extends NamespacedSchema {
    public C_4416677() {
        super("V1483");
    }

    @Override
    protected void m_9493160() {
        C_5836214.m_0444922(this, m_8325364(this), C_7659113.m_2188527(this));
    }

    protected static Map<String, Supplier<C_4932706>> m_8325364(C_2367458 c_2367458) {
        Map<String, Supplier<C_4932706>> map = C_3933389.m_3809580(c_2367458);
        map.put("minecraft:pufferfish", map.remove("minecraft:puffer_fish"));
        return map;
    }
}

