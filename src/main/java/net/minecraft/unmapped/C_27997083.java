package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_27997083 extends NamespacedSchema {
    public C_27997083(int i, C_16776919 c_16776919) {
        super(i, c_16776919);
    }

    @Override
    public void m_08817192(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, Map<String, Supplier<C_00455740>> map2) {
        super.m_08817192(c_16776919, map, map2);
        c_16776919.m_36778807(
            false,
            C_17592268.f_90491188,
            () -> C_17592268.m_95104174(
                "Level",
                C_17592268.m_28286194(
                    "Entities",
                    C_17592268.m_99867739(C_17592268.f_56349174.m_97104800(c_16776919)),
                    "TileEntities",
                    C_17592268.m_99867739(C_17592268.f_52617100.m_97104800(c_16776919)),
                    "TileTicks",
                    C_17592268.m_99867739(C_17592268.m_95104174("i", C_17592268.f_92231324.m_97104800(c_16776919))),
                    "Sections",
                    C_17592268.m_99867739(C_17592268.m_52596825("Palette", C_17592268.m_99867739(C_17592268.f_38658452.m_97104800(c_16776919)))),
                    "Structures",
                    C_17592268.m_52596825("Starts", C_17592268.m_46942576(C_17592268.f_68183984.m_97104800(c_16776919)))
                )
            )
        );
    }

    @Override
    protected Map<String, Supplier<C_00455740>> m_41376092(C_16776919 c_16776919) {
        Map<String, Supplier<C_00455740>> map = super.m_41376092(c_16776919);
        map.put("DUMMY", C_17592268::m_49224253);
        return map;
    }
}

