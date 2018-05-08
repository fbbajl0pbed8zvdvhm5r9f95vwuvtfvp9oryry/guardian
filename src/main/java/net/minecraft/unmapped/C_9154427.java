package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_9154427 extends NamespacedSchema {
    public C_9154427() {
        super("V1451");
    }

    @Override
    protected void m_9493160() {
        C_2771995.m_3009997(this, C_3683466.m_3514547(this), m_8314562(this));
    }

    protected static Map<String, Supplier<C_4932706>> m_8314562(C_2367458 c_2367458) {
        Map<String, Supplier<C_4932706>> map = C_3173200.m_0869962(c_2367458);
        c_2367458.m_4735297(map, "minecraft:trapped_chest", () -> C_3580359.m_6105835("Items", C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458))));
        return map;
    }
}

