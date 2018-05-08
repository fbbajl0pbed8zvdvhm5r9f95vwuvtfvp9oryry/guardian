package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_15042954 extends NamespacedSchema {
    public C_15042954() {
        super("V1481");
    }

    @Override
    protected void m_38279574() {
        C_27997083.m_66203678(this, C_04409523.m_02339857(this), m_20991894(this));
    }

    protected static Map<String, Supplier<C_00455740>> m_20991894(C_16776919 c_16776919) {
        Map<String, Supplier<C_00455740>> map = C_05446286.m_45237837(c_16776919);
        c_16776919.m_79700567(map, "minecraft:conduit");
        return map;
    }
}

