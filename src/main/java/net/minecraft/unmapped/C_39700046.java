package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_39700046 extends NamespacedSchema {
    public C_39700046(int i, C_16776919 c_16776919) {
        super(i, c_16776919);
    }

    @Override
    protected Map<String, Supplier<C_00455740>> m_96755247(C_16776919 c_16776919) {
        Map<String, Supplier<C_00455740>> map = super.m_96755247(c_16776919);
        map.put("minecraft:pufferfish", map.remove("minecraft:puffer_fish"));
        return map;
    }
}

