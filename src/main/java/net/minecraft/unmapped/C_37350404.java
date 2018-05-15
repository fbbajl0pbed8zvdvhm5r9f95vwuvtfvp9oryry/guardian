package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_37350404 extends NamespacedSchema {
    public C_37350404(int i, C_16776919 c_16776919) {
        super(i, c_16776919);
    }

    @Override
    protected Map<String, Supplier<C_00455740>> m_41376092(C_16776919 c_16776919) {
        Map<String, Supplier<C_00455740>> map = super.m_41376092(c_16776919);
        map.remove("minecraft:flower_pot");
        map.remove("minecraft:noteblock");
        return map;
    }
}

