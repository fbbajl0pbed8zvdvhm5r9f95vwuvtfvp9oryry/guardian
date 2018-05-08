package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_3173200 extends NamespacedSchema {
    public C_3173200() {
        super("V1125");
    }

    @Override
    protected void m_9493160() {
        C_9327245.m_3713781(this, C_3683466.m_3514547(this), m_0869962(this));
    }

    protected static Map<String, Supplier<C_4932706>> m_0869962(C_2367458 c_2367458) {
        Map<String, Supplier<C_4932706>> map = C_1688157.m_5563887(c_2367458);
        c_2367458.m_6828827(map, "minecraft:bed");
        return map;
    }
}

