package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_5836214 extends NamespacedSchema {
    public C_5836214(int i, C_2367458 c_2367458) {
        super(i, c_2367458);
    }

    @Override
    public void m_7004238(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, Map<String, Supplier<C_4932706>> map2) {
        super.m_7004238(c_2367458, map, map2);
        c_2367458.m_7997887(
            false,
            C_3580359.f_6861002,
            () -> C_3580359.m_3806015(
                "Level",
                C_3580359.m_7005062(
                    "Entities",
                    C_3580359.m_7051433(C_3580359.f_5351318.m_5264018(c_2367458)),
                    "TileEntities",
                    C_3580359.m_7051433(C_3580359.f_2715054.m_5264018(c_2367458)),
                    "TileTicks",
                    C_3580359.m_7051433(C_3580359.m_3806015("i", C_3580359.f_8006064.m_5264018(c_2367458))),
                    "Sections",
                    C_3580359.m_7051433(C_3580359.m_6105835("Palette", C_3580359.m_7051433(C_3580359.f_5092771.m_5264018(c_2367458)))),
                    "Structures",
                    C_3580359.m_6105835("Starts", C_3580359.m_5990017(C_3580359.f_0114598.m_5264018(c_2367458)))
                )
            )
        );
    }

    @Override
    protected Map<String, Supplier<C_4932706>> m_2292066(C_2367458 c_2367458) {
        Map<String, Supplier<C_4932706>> map = super.m_2292066(c_2367458);
        map.put("DUMMY", C_3580359::m_7046980);
        return map;
    }
}

