package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;

public class C_7684347 extends C_2367458 {
    public C_7684347() {
        super("V135");
    }

    @Override
    protected void m_9493160() {
        m_7887164(this, C_3271582.m_6299952(this), C_1585647.m_6609900(this));
    }

    public static void m_7887164(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, Map<String, Supplier<C_4932706>> map2) {
        C_8037344.m_1550075(c_2367458, map, map2);
        c_2367458.m_7997887(
            false,
            "player",
            () -> C_3580359.m_3030383(
                "RootVehicle",
                C_3580359.m_6105835("Entity", C_3580359.f_5351318.m_5264018(c_2367458)),
                "Inventory",
                C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458)),
                "EnderItems",
                C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458))
            )
        );
        c_2367458.m_7997887(
            true,
            "entity",
            () -> C_3580359.m_6069340("Passengers", C_3580359.m_7051433(C_3580359.f_5351318.m_5264018(c_2367458)), C_3580359.f_1648932.m_5264018(c_2367458))
        );
    }
}

