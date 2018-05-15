package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_2428791 extends NamespacedSchema {
    public C_2428791(int i, C_2367458 c_2367458) {
        super(i, c_2367458);
    }

    @Override
    public void m_7004238(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, Map<String, Supplier<C_4932706>> map2) {
        super.m_7004238(c_2367458, map, map2);
        c_2367458.m_7997887(
            false,
            C_3580359.f_7140573,
            () -> C_3580359.m_6105835(
                "data",
                C_3580359.m_6105835(
                    "Features",
                    C_3580359.m_5990017(
                        C_3580359.m_6105835(
                            "Children",
                            C_3580359.m_7051433(
                                C_3580359.m_1135012(
                                    "CA",
                                    C_3580359.f_5092771.m_5264018(c_2367458),
                                    "CB",
                                    C_3580359.f_5092771.m_5264018(c_2367458),
                                    "CC",
                                    C_3580359.f_5092771.m_5264018(c_2367458),
                                    "CD",
                                    C_3580359.f_5092771.m_5264018(c_2367458)
                                )
                            )
                        )
                    )
                )
            )
        );
    }
}

