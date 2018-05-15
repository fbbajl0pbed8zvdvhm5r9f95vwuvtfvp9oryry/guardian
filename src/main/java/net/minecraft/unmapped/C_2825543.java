package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_2825543 extends NamespacedSchema {
    public C_2825543(int i, C_2367458 c_2367458) {
        super(i, c_2367458);
    }

    @Override
    protected Map<String, Supplier<C_4932706>> m_2292066(C_2367458 c_2367458) {
        Map<String, Supplier<C_4932706>> map = super.m_2292066(c_2367458);
        map.remove("minecraft:flower_pot");
        map.remove("minecraft:noteblock");
        return map;
    }
}

