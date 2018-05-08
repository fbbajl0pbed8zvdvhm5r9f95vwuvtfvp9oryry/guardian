package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_67935498 extends NamespacedSchema {
    public C_67935498() {
        super("V1125");
    }

    @Override
    protected void m_38279574() {
        C_99180863.m_96274627(this, C_13445011.m_92318873(this), m_14509232(this));
    }

    protected static Map<String, Supplier<C_00455740>> m_14509232(C_16776919 c_16776919) {
        Map<String, Supplier<C_00455740>> map = C_07048070.m_04182396(c_16776919);
        c_16776919.m_79700567(map, "minecraft:bed");
        return map;
    }
}

