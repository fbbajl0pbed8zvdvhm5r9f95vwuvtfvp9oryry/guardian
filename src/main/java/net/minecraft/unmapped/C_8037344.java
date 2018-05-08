package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;

public class C_8037344 extends C_2367458 {
    public C_8037344() {
        super("V106");
    }

    @Override
    protected void m_9493160() {
        m_1550075(this, C_0555610.m_4992576(this), C_1585647.m_6609900(this));
    }

    public static void m_1550075(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, Map<String, Supplier<C_4932706>> map2) {
        C_6679075.m_9231383(c_2367458, map, map2);
        c_2367458.m_7997887(
            true,
            "untagged_spawner",
            () -> C_3580359.m_5084778(
                "SpawnPotentials",
                C_3580359.m_7051433(C_3580359.m_3806015("Entity", C_3580359.f_5351318.m_5264018(c_2367458))),
                "SpawnData",
                C_3580359.f_5351318.m_5264018(c_2367458)
            )
        );
    }
}

