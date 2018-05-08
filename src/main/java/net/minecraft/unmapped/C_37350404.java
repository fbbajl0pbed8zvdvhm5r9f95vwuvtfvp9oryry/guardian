package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_37350404 extends NamespacedSchema {
    public C_37350404() {
        super("V1451.5");
    }

    @Override
    protected void m_38279574() {
        C_72373308.m_52490027(this, C_23055273.m_64538209(this), m_09844113(this));
    }

    protected static Map<String, Supplier<C_00455740>> m_09844113(C_16776919 c_16776919) {
        Map<String, Supplier<C_00455740>> map = C_27908529.m_16456547(c_16776919);
        map.remove("minecraft:flower_pot");
        map.remove("minecraft:noteblock");
        return map;
    }
}

