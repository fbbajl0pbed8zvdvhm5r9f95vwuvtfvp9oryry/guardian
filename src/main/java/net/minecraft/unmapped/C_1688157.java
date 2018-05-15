package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_1688157 extends NamespacedSchema {
    public C_1688157(int i, C_2367458 c_2367458) {
        super(i, c_2367458);
    }

    protected static void m_9013208(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, String string) {
        c_2367458.m_4735297(map, string, () -> C_3580359.m_6105835("Items", C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458))));
    }

    @Override
    protected Map<String, Supplier<C_4932706>> m_2292066(C_2367458 c_2367458) {
        Map<String, Supplier<C_4932706>> map = super.m_2292066(c_2367458);
        m_9013208(c_2367458, map, "minecraft:shulker_box");
        return map;
    }
}

