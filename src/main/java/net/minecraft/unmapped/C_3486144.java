package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_3486144 extends NamespacedSchema {
    public C_3486144() {
        super("V1451.1");
    }

    @Override
    protected void m_9493160() {
        m_7664441(this, C_3683466.m_3514547(this), C_9154427.m_8314562(this));
    }

    public static void m_7664441(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, Map<String, Supplier<C_4932706>> map2) {
        C_2771995.m_3009997(c_2367458, map, map2);
        c_2367458.m_7997887(
            false,
            "chunk",
            () -> C_3580359.m_3806015(
                "Level",
                C_3580359.m_1135012(
                    "Entities",
                    C_3580359.m_7051433(C_3580359.f_5351318.m_5264018(c_2367458)),
                    "TileEntities",
                    C_3580359.m_7051433(C_3580359.f_2715054.m_5264018(c_2367458)),
                    "TileTicks",
                    C_3580359.m_7051433(C_3580359.m_3806015("i", C_3580359.f_8006064.m_5264018(c_2367458))),
                    "Sections",
                    C_3580359.m_7051433(C_3580359.m_6105835("Palette", C_3580359.m_7051433(C_3580359.f_5092771.m_5264018(c_2367458))))
                )
            )
        );
    }
}

