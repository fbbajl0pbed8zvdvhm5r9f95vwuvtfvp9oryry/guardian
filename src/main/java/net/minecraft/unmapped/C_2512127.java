package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_2512127 extends NamespacedSchema {
    public C_2512127() {
        super("V1451.2");
    }

    @Override
    protected void m_9493160() {
        C_3486144.m_7664441(this, C_3683466.m_3514547(this), m_5720004(this));
    }

    protected static Map<String, Supplier<C_4932706>> m_5720004(C_2367458 c_2367458) {
        Map<String, Supplier<C_4932706>> map = C_9154427.m_8314562(c_2367458);
        c_2367458.m_1827204(map, "minecraft:piston", string -> C_3580359.m_6105835("blockState", C_3580359.f_5092771.m_5264018(c_2367458)));
        return map;
    }
}

