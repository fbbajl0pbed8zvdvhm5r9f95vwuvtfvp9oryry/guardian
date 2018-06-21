package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;

public class C_9327245 extends C_2367458 {
    public C_9327245(int i, C_2367458 c_2367458) {
        super(i, c_2367458);
    }

    @Override
    public void m_7004238(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, Map<String, Supplier<C_4932706>> map2) {
        super.m_7004238(c_2367458, map, map2);
        c_2367458.m_7997887(false, C_3580359.f_3790358, () -> C_3580359.m_7181426(C_3580359.m_0433448()));
        c_2367458.m_7997887(
            false,
            C_3580359.f_4002796,
            () -> C_3580359.m_9948429(
                "RootVehicle",
                C_3580359.m_6105835("Entity", C_3580359.f_5351318.m_5264018(c_2367458)),
                "Inventory",
                C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458)),
                "EnderItems",
                C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458)),
                C_3580359.m_3030383(
                    "ShoulderEntityLeft",
                    C_3580359.f_5351318.m_5264018(c_2367458),
                    "ShoulderEntityRight",
                    C_3580359.f_5351318.m_5264018(c_2367458),
                    "recipeBook",
                    C_3580359.m_5084778(
                        "recipes",
                        C_3580359.m_7051433(C_3580359.f_3790358.m_5264018(c_2367458)),
                        "toBeDisplayed",
                        C_3580359.m_7051433(C_3580359.f_3790358.m_5264018(c_2367458))
                    )
                )
            )
        );
        c_2367458.m_7997887(false, C_3580359.f_4901355, () -> C_3580359.m_5990017(C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458))));
    }
}

