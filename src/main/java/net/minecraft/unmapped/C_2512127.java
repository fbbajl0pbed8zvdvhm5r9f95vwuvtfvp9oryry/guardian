package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_2512127 extends NamespacedSchema {
    public C_2512127(int i, C_2367458 c_2367458) {
        super(i, c_2367458);
    }

    @Override
    protected Map<String, Supplier<C_4932706>> m_2292066(C_2367458 c_2367458) {
        Map<String, Supplier<C_4932706>> map = super.m_2292066(c_2367458);
        c_2367458.m_1827204(map, "minecraft:piston", string -> C_3580359.m_6105835("blockState", C_3580359.f_5092771.m_5264018(c_2367458)));
        return map;
    }
}

