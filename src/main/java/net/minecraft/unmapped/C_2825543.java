package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_2825543 extends NamespacedSchema {
    public C_2825543() {
        super("V1451.5");
    }

    @Override
    protected void m_9493160() {
        C_3374861.m_0314050(this, C_2984396.m_4189576(this), m_1965034(this));
    }

    protected static Map<String, Supplier<C_4932706>> m_1965034(C_2367458 c_2367458) {
        Map<String, Supplier<C_4932706>> map = C_2512127.m_5720004(c_2367458);
        map.remove("minecraft:flower_pot");
        map.remove("minecraft:noteblock");
        return map;
    }
}

