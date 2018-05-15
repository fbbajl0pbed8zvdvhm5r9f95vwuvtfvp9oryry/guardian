package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_3933389 extends NamespacedSchema {
    public C_3933389(int i, C_2367458 c_2367458) {
        super(i, c_2367458);
    }

    protected static void m_4960614(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, String string) {
        c_2367458.m_4735297(map, string, () -> C_0555610.m_2827522(c_2367458));
    }

    @Override
    protected Map<String, Supplier<C_4932706>> m_0961383(C_2367458 c_2367458) {
        Map<String, Supplier<C_4932706>> map = super.m_0961383(c_2367458);
        m_4960614(c_2367458, map, "minecraft:turtle");
        m_4960614(c_2367458, map, "minecraft:cod_mob");
        m_4960614(c_2367458, map, "minecraft:tropical_fish");
        m_4960614(c_2367458, map, "minecraft:salmon_mob");
        m_4960614(c_2367458, map, "minecraft:puffer_fish");
        m_4960614(c_2367458, map, "minecraft:phantom");
        m_4960614(c_2367458, map, "minecraft:dolphin");
        m_4960614(c_2367458, map, "minecraft:drowned");
        c_2367458.m_1827204(map, "minecraft:trident", string -> C_3580359.m_6105835("inBlockState", C_3580359.f_5092771.m_5264018(c_2367458)));
        return map;
    }
}

