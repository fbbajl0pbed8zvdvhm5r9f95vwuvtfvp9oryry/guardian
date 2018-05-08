package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;

public class C_9327245 extends C_2367458 {
    public C_9327245() {
        super("V1022");
    }

    @Override
    protected void m_9493160() {
        m_3713781(this, C_3683466.m_3514547(this), C_1688157.m_5563887(this));
    }

    public static void m_3713781(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, Map<String, Supplier<C_4932706>> map2) {
        C_3683466.m_8364098(c_2367458, map, map2);
        c_2367458.m_7997887(
            false,
            "player",
            () -> C_3580359.m_7005062(
                "RootVehicle",
                C_3580359.m_6105835("Entity", C_3580359.f_5351318.m_5264018(c_2367458)),
                "Inventory",
                C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458)),
                "EnderItems",
                C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458)),
                "ShoulderEntityLeft",
                C_3580359.f_5351318.m_5264018(c_2367458),
                "ShoulderEntityRight",
                C_3580359.f_5351318.m_5264018(c_2367458)
            )
        );
    }
}

