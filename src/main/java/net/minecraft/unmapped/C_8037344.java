package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;

public class C_8037344 extends C_2367458 {
    public C_8037344(int i, C_2367458 c_2367458) {
        super(i, c_2367458);
    }

    @Override
    public void m_7004238(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, Map<String, Supplier<C_4932706>> map2) {
        super.m_7004238(c_2367458, map, map2);
        c_2367458.m_7997887(
            true,
            C_3580359.f_4822976,
            () -> C_3580359.m_5084778(
                "SpawnPotentials",
                C_3580359.m_7051433(C_3580359.m_3806015("Entity", C_3580359.f_5351318.m_5264018(c_2367458))),
                "SpawnData",
                C_3580359.f_5351318.m_5264018(c_2367458)
            )
        );
    }
}

